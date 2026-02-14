package network;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple client that can upload a file to a server or download a file from a server.
 */
public class FileClient {

    public static boolean upload(String host, int port, Path file) throws Exception {
        try (Socket s = new Socket(host, port);
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
             DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream()))) {

            out.writeUTF("UPLOAD");
            out.flush();

            String filename = file.getFileName().toString();
            long size = Files.size(file);
            String checksum = sha256Hex(file);

            out.writeUTF(filename);
            out.writeLong(size);
            out.writeUTF(checksum);
            out.flush();

            String ready = in.readUTF();
            if (!"READY".equalsIgnoreCase(ready)) {
                System.err.println("Server not ready: " + ready);
                return false;
            }

            try (InputStream fis = new BufferedInputStream(Files.newInputStream(file))) {
                copyStream(fis, out);
            }
            out.flush();

            String result = in.readUTF();
            return "OK".equalsIgnoreCase(result);
        }
    }

    public static boolean download(String host, int port, String filename, Path destDir) throws Exception {
        try (Socket s = new Socket(host, port);
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
             DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream()))) {

            out.writeUTF("DOWNLOAD");
            out.flush();

            out.writeUTF(filename);
            out.flush();

            String resp = in.readUTF();
            if ("NOTFOUND".equalsIgnoreCase(resp)) {
                System.err.println("File not found on server");
                return false;
            } else if (!"FOUND".equalsIgnoreCase(resp)) {
                System.err.println("Unexpected reply: " + resp);
                return false;
            }

            long size = in.readLong();
            String expectedChecksum = in.readUTF();

            out.writeUTF("READY");
            out.flush();

            Path dest = destDir.resolve(filename).normalize();
            try (OutputStream fos = new BufferedOutputStream(Files.newOutputStream(dest))) {
                copyStream(in, fos, size);
            }

            out.writeUTF("OK");
            out.flush();

            String actualChecksum = sha256Hex(dest);
            return expectedChecksum.equals(actualChecksum);
        }
    }

    public static List<FileInfo> listFiles(String host, int port) throws Exception {
        List<FileInfo> files = new ArrayList<>();
        try (Socket s = new Socket(host, port);
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
             DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream()))) {

            out.writeUTF("LIST");
            out.flush();

            int count = in.readInt();
            for (int i = 0; i < count; i++) {
                String filename = in.readUTF();
                long size = in.readLong();
                files.add(new FileInfo(filename, size));
            }
        }
        return files;
    }

    public static List<FileInfo> searchFiles(String host, int port, String searchPattern) throws Exception {
        List<FileInfo> files = new ArrayList<>();
        try (Socket s = new Socket(host, port);
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
             DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream()))) {

            out.writeUTF("SEARCH");
            out.flush();

            out.writeUTF(searchPattern);
            out.flush();

            int count = in.readInt();
            for (int i = 0; i < count; i++) {
                String filename = in.readUTF();
                long size = in.readLong();
                files.add(new FileInfo(filename, size));
            }
        }
        return files;
    }

    public static class FileInfo {
        public final String name;
        public final long size;

        public FileInfo(String name, long size) {
            this.name = name;
            this.size = size;
        }

        public String getSizeFormatted() {
            if (size < 1024) return size + " B";
            if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
            if (size < 1024 * 1024 * 1024) return String.format("%.2f MB", size / (1024.0 * 1024));
            return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
        }

        @Override
        public String toString() {
            return name + " (" + getSizeFormatted() + ")";
        }
    }

    private static void copyStream(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[64 * 1024];
        int r;
        while ((r = in.read(buf)) != -1) out.write(buf, 0, r);
    }

    private static void copyStream(InputStream in, OutputStream out, long expected) throws IOException {
        byte[] buf = new byte[64 * 1024];
        long read = 0;
        int r;
        while (read < expected && (r = in.read(buf, 0, (int)Math.min(buf.length, expected - read))) != -1) {
            out.write(buf, 0, r);
            read += r;
        }
    }

    private static String sha256Hex(Path path) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (InputStream is = Files.newInputStream(path)) {
            byte[] buf = new byte[64 * 1024];
            int r;
            while ((r = is.read(buf)) != -1) md.update(buf, 0, r);
        }
        byte[] digest = md.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}