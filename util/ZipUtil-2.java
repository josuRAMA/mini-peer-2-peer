package util;

import java.io.*;
import java.nio.file.*;
import java.util.zip.*;

public class ZipUtil {
    public static void zip(Path sourceDirPath, Path zipPath) throws IOException {
        // 1. Calculer la taille totale du dossier (en octets) pour la progression
        long totalSize = Files.walk(sourceDirPath)
                .filter(p -> !Files.isDirectory(p))
                .mapToLong(p -> p.toFile().length())
                .sum();
    
        long[] bytesProcessed = {0}; // Tableau pour pouvoir modifier la valeur dans le forEach
        int barWidth = 30;
    
        try (ZipOutputStream zs = new ZipOutputStream(Files.newOutputStream(zipPath))) {
            Files.walk(sourceDirPath)
                    .filter(path -> !Files.isDirectory(path))
                    .forEach(path -> {
                        String entryName = sourceDirPath.relativize(path).toString();
                        ZipEntry zipEntry = new ZipEntry(entryName);
                        try {
                            zs.putNextEntry(zipEntry);
                            
                            // Lecture manuelle pour mettre à jour la barre pendant la copie
                            try (InputStream is = Files.newInputStream(path)) {
                                byte[] buffer = new byte[8192];
                                int n;
                                while ((n = is.read(buffer)) > 0) {
                                    zs.write(buffer, 0, n);
                                    bytesProcessed[0] += n;
    
                                    // --- AFFICHAGE DE LA BARRE ---
                                    double progress = (double) bytesProcessed[0] / totalSize;
                                    int completed = (int) (progress * barWidth);
                                    
                                    StringBuilder bar = new StringBuilder("\r 🗜️ Compression : [");
                                    for (int i = 0; i < barWidth; i++) {
                                        if (i < completed) bar.append("=");
                                        else if (i == completed) bar.append(">");
                                        else bar.append(" ");
                                    }
                                    
                                    System.out.print(bar.toString() + String.format("] %.1f%%", progress * 100));
                                }
                            }
                            zs.closeEntry();
                        } catch (IOException e) {
                            System.err.println("\n❌ Erreur sur " + entryName + " : " + e.getMessage());
                        }
                    });
            System.out.println("\n✅ Compression terminée !");
        }
    }
    public static void unzip(Path zipFilePath, Path destDir) throws IOException {
        // 1. On compte d'abord le nombre total d'entrées pour la barre de progression
        int totalFiles = 0;
        try (ZipFile zipFile = new ZipFile(zipFilePath.toFile())) {
            totalFiles = zipFile.size();
        }

        // 2. Début de l'extraction
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipFilePath))) {
            ZipEntry entry;
            int extractedCount = 0;
            int barWidth = 30;

            while ((entry = zis.getNextEntry()) != null) {
                Path newPath = destDir.resolve(entry.getName()).normalize();

                if (entry.isDirectory()) {
                    Files.createDirectories(newPath);
                } else {
                    if (newPath.getParent() != null)
                        Files.createDirectories(newPath.getParent());
                    Files.copy(zis, newPath, StandardCopyOption.REPLACE_EXISTING);
                }

                extractedCount++;

                // --- AFFICHAGE DE LA BARRE DE DÉCOMPRESSION ---
                double progress = (double) extractedCount / totalFiles;
                int completed = (int) (progress * barWidth);

                StringBuilder bar = new StringBuilder("\r 📂 Extraction : [");
                for (int i = 0; i < barWidth; i++) {
                    if (i < completed)
                        bar.append("=");
                    else if (i == completed)
                        bar.append(">");
                    else
                        bar.append(" ");
                }

                System.out.print(bar.toString() + String.format("] %d/%d fichiers", extractedCount, totalFiles));

                zis.closeEntry();
            }
            System.out.println("\n✨ Décompression terminée !");
        }
    }

}