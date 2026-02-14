package network;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import util.ZipUtil; // Importation de ton utilitaire

public class FileServer {
    private final int port;
    private final Path storageDir;
    private final ExecutorService pool = Executors.newFixedThreadPool(4);
    private ServerSocket serverSocket;

    public FileServer(int port, Path storageDir) {
        this.port = port;
        this.storageDir = storageDir;
    }

    public int getPort() {
        if (serverSocket != null && serverSocket.isBound()) {
            return serverSocket.getLocalPort();
        }
        return port;
    }

    public void start() throws IOException {
        Files.createDirectories(storageDir);
        this.serverSocket = new ServerSocket(port);
        System.out.println("FileServer listening on " + getPort() + ", storage: " + storageDir.toAbsolutePath());

        try {
            while (!serverSocket.isClosed()) {
                Socket s = serverSocket.accept();
                pool.submit(() -> handleClient(s));
            }
        } catch (IOException e) {
            if (!serverSocket.isClosed())
                throw e;
        }
    }

    private void handleClient(Socket s) {
        String peer = s.getRemoteSocketAddress().toString();
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream()));
                DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()))) {

            String cmd = in.readUTF();
            if ("UPLOAD".equalsIgnoreCase(cmd)) {
                handleUpload(in, out, peer);
            } else if ("DOWNLOAD".equalsIgnoreCase(cmd)) {
                handleDownload(in, out, peer);
            } else if ("LIST".equalsIgnoreCase(cmd)) {
                handleList(out, peer);
            } else if ("SEARCH".equalsIgnoreCase(cmd)) {
                handleSearch(in, out, peer);
            } else {
                out.writeUTF("ERROR");
                out.flush();
            }
        } catch (Exception e) {
            System.err.println("Client " + peer + " error: " + e.getMessage());
        } finally {
            try {
                s.close();
            } catch (IOException ignored) {
            }
        }
    }

    private void handleUpload(DataInputStream in, DataOutputStream out, String peer) throws Exception {
        String filename = in.readUTF();
        long size = in.readLong();
        String expectedChecksum = in.readUTF();

        Path dest = storageDir.resolve(filename).normalize();
        if (!dest.startsWith(storageDir)) {
            out.writeUTF("ERROR");
            out.flush();
            return;
        }

        out.writeUTF("READY");
        out.flush();

        System.out.println("📥 Réception de : " + filename + " depuis " + peer);
        try (OutputStream fos = new BufferedOutputStream(Files.newOutputStream(dest))) {
            copyStreamWithProgress(in, fos, size, peer);
        }

        String actualChecksum = sha256Hex(dest);
        if (actualChecksum.equals(expectedChecksum)) {
            out.writeUTF("OK");
            out.flush();
            System.out.println("✅ " + filename + " reçu sans erreur.");

            // --- LOGIQUE AUTO-UNZIP CORRIGÉE ---
            if (filename.toLowerCase().endsWith(".zip")) {
                // 1. On détermine le nom du dossier (ex: "bin.zip" -> "bin")
                String folderName = filename.substring(0, filename.lastIndexOf('.'));

                // 2. On crée le chemin du dossier cible : storage/bin/
                Path targetFolder = storageDir.resolve(folderName);

                System.out.println("📦 Dossier détecté. Extraction vers : " + folderName + "/");

                try {
                    // On s'assure que le dossier de destination existe
                    Files.createDirectories(targetFolder);

                    // ON EXTRAIT DANS LE SOUS-DOSSIER ET NON À LA RACINE
                    ZipUtil.unzip(dest, targetFolder);

                    // On supprime l'archive .zip après réussite
                    Files.delete(dest);
                    System.out.println("✨ Extraction terminée avec succès.");
                } catch (Exception e) {
                    System.err.println("❌ Erreur lors de l'extraction : " + e.getMessage());
                }
            }
        } else {
            out.writeUTF("ERROR");
            out.flush();
            System.err.println("❌ Erreur Checksum pour " + filename);
        }
    }
    private void handleDownload(DataInputStream in, DataOutputStream out, String peer) throws Exception {
        String filename = in.readUTF();
        Path src = storageDir.resolve(filename).normalize();
        if (!src.startsWith(storageDir) || !Files.exists(src)) {
            out.writeUTF("NOTFOUND");
            out.flush();
            return;
        }
        long size = Files.size(src);
        String checksum = sha256Hex(src);

        out.writeUTF("FOUND");
        out.writeLong(size);
        out.writeUTF(checksum);
        out.flush();

        String clientReady = in.readUTF();
        if (!"READY".equalsIgnoreCase(clientReady))
            return;

        try (InputStream fis = new BufferedInputStream(Files.newInputStream(src))) {
            copyStreamWithProgress(fis, out, size, peer);
        }
        out.flush();

        String ack = in.readUTF();
        if (!"OK".equalsIgnoreCase(ack)) {
            System.err.println("Client did not ACK properly after download: " + ack);
        }
    }

    private void handleList(DataOutputStream out, String peer) throws Exception {
        System.out.println("📋 Listing files for: " + peer);
        
        File[] files = storageDir.toFile().listFiles();
        if (files == null) files = new File[0];
        
        out.writeInt(files.length);
        
        for (File file : files) {
            if (file.isFile()) {
                out.writeUTF(file.getName());
                out.writeLong(file.length());
            }
        }
        out.flush();
    }

    private void handleSearch(DataInputStream in, DataOutputStream out, String peer) throws Exception {
        String searchPattern = in.readUTF();
        System.out.println("🔍 Search request from " + peer + " for: " + searchPattern);
        
        File[] files = storageDir.toFile().listFiles();
        if (files == null) files = new File[0];
        
        List<File> matches = new ArrayList<>();
        String lowerPattern = searchPattern.toLowerCase();
        
        for (File file : files) {
            if (file.isFile() && file.getName().toLowerCase().contains(lowerPattern)) {
                matches.add(file);
            }
        }
        
        out.writeInt(matches.size());
        for (File file : matches) {
            out.writeUTF(file.getName());
            out.writeLong(file.length());
        }
        out.flush();
    }

    private void copyStreamWithProgress(InputStream in, OutputStream out, long totalBytes, String peer)
            throws IOException {
        byte[] buf = new byte[8193];
        long totalRead = 0;
        int r;
        int progressBarWidth = 40; // Nombre de caractères pour la barre

        while (totalRead < totalBytes && (r = in.read(buf, 0, (int) Math.min(buf.length, totalBytes - totalRead))) != -1) {
            out.write(buf, 0, r);
            totalRead += r;

            // 1. Calcul du pourcentage
            double progress = (double) totalRead / totalBytes;
            int completedBars = (int) (progress * progressBarWidth);
            
            // 2. Construction visuelle de la barre [====>    ]
            StringBuilder bar = new StringBuilder("\r [");
            for (int i = 0; i < progressBarWidth; i++) {
                if (i < completedBars) bar.append("=");
                else if (i == completedBars) bar.append(">");
                else bar.append(" ");
            }

            // 3. Affichage du texte (Pourcentage + Tailles en Ko)
            String status = String.format("] %.1f%% (%d/%d KB)", 
                            progress * 100, totalRead / 1024, totalBytes / 1024);
            
            // On utilise \r pour écraser la ligne précédente sans sauter à la ligne
            System.out.print(bar.toString() + status);
        }
        // Très important : on saute une ligne une fois que le transfert est à 100%
        System.out.println(); 
    }
    private String sha256Hex(Path path) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (InputStream is = Files.newInputStream(path)) {
            byte[] buf = new byte[64 * 1024];
            int r;
            while ((r = is.read(buf)) != -1)
                md.update(buf, 0, r);
        }
        byte[] digest = md.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b : digest)
            sb.append(String.format("%02x", b));
        return sb.toString();
    }
    

    public void stop() {
        try {
            if (serverSocket != null)
                serverSocket.close();
        } catch (IOException ignored) {
        }
        pool.shutdownNow();
    }
    
}