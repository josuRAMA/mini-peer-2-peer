package p2p.main;

import network.*;
import util.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        String deviceName = args.length > 0 ? args[0] : java.net.InetAddress.getLocalHost().getHostName();
        Path storageDir = Paths.get(args.length > 1 ? args[1] : "storage");
        int tcpPort = args.length > 2 ? Integer.parseInt(args[2]) : 9000;
        int udpPort = args.length > 3 ? Integer.parseInt(args[3]) : 8888;

        // Initialisation du dossier de stockage
        if (!Files.exists(storageDir)) Files.createDirectories(storageDir);

        new Thread(new DiscoveryBroadcaster(deviceName, tcpPort, udpPort, 3000)).start();
        DiscoveryListener listener = new DiscoveryListener(udpPort);
        new Thread(listener).start();

        FileServer server = new FileServer(tcpPort, storageDir);
        new Thread(() -> {
            try { server.start(); } catch (Exception e) {}
        }).start();

        System.out.println("\n🚀 Mini-Xender démarré sur [" + deviceName + "]");
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- MENU ---");
            System.out.println("1. Voir les appareils (PEERS)");
            System.out.println("2. Envoyer un fichier ou DOSSIER (UPLOAD)");
            System.out.println("3. Recevoir un fichier (DOWNLOAD)");
            System.out.println("4. Quitter");
            System.out.print("Choix > ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    afficherPeers(listener);
                    break;

                case "2":
                    gererUpload(listener, sc);
                    break;

                case "3":
                    gererDownload(listener, sc, storageDir);
                    break;

                case "4":
                    System.exit(0);
                    break;
            }
        }
    }

    private static void gererUpload(DiscoveryListener listener, Scanner sc) throws Exception {
        System.out.print("Nom de l'appareil cible : ");
        String target = sc.nextLine().trim();
        DiscoveryListener.PeerInfo info = trouverPeerParNom(listener.getPeersSnapshot(), target);

        if (info == null) {
            System.out.println("❌ Appareil non trouvé.");
            return;
        }

        System.out.print("Chemin du fichier ou dossier : ");
        Path source = Paths.get(sc.nextLine().trim());

        if (!Files.exists(source)) {
            System.out.println("❌ Le chemin n'existe pas.");
            return;
        }

        try {
            if (Files.isDirectory(source)) {
                System.out.println("📦 Dossier détecté. Compression en cours...");
                // Création d'un zip temporaire
                Path zipFile = Paths.get(source.getFileName().toString() + ".zip");
                ZipUtil.zip(source, zipFile);
                
                System.out.println("📤 Envoi du dossier compressé...");
                boolean ok = FileClient.upload(info.ip, info.port, zipFile);
                
                Files.deleteIfExists(zipFile); // Nettoyage après envoi
                System.out.println(ok ? "✅ Dossier envoyé avec succès !" : "❌ Échec de l'envoi.");
            } else {
                boolean ok = FileClient.upload(info.ip, info.port, source);
                System.out.println(ok ? "✅ Fichier envoyé !" : "❌ Échec.");
            }
        } catch (IOException e) {
            System.err.println("❌ Erreur : " + e.getMessage());
        }
    }

    private static void gererDownload(DiscoveryListener listener, Scanner sc, Path storageDir) {
        System.out.print("Nom de l'appareil source : ");
        String target = sc.nextLine().trim();
        DiscoveryListener.PeerInfo info = trouverPeerParNom(listener.getPeersSnapshot(), target);

        if (info != null) {
            System.out.print("Nom du fichier à récupérer : ");
            String filename = sc.nextLine().trim();
            try {
                boolean ok = FileClient.download(info.ip, info.port, filename, storageDir);
                System.out.println(ok ? "✅ Reçu !" : "❌ Erreur de téléchargement.");
            } catch (Exception e) {
                System.err.println("❌ Erreur : " + e.getMessage());
            }
        } else {
            System.out.println("❌ Appareil inconnu.");
        }
    }

    private static DiscoveryListener.PeerInfo trouverPeerParNom(Map<String, DiscoveryListener.PeerInfo> peers, String name) {
        for (DiscoveryListener.PeerInfo p : peers.values()) {
            if (p.name.equalsIgnoreCase(name)) return p;
        }
        return null;
    }

    private static void afficherPeers(DiscoveryListener listener) {
        Map<String, DiscoveryListener.PeerInfo> peers = listener.getPeersSnapshot();
        if (peers.isEmpty()) {
            System.out.println("Recherche en cours...");
        } else {
            System.out.println("\nAppareils en ligne :");
            peers.values().forEach(p -> System.out.println(" - " + p.name + " (" + p.ip + ":" + p.port + ")"));
        }
    }
}