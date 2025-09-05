package com.example.wsdlgenerator.cli;

import org.apache.cxf.tools.wsdlto.WSDLToJava;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class WsdlCliApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<File> wsdlFiles = new ArrayList<>();
        
        System.out.println("=== WSDL to Java Generator ===");
        System.out.println("Ingresa rutas de archivos WSDL (Enter vacío para terminar):");
        
        while (true) {
            System.out.print("Archivo " + (wsdlFiles.size() + 1) + ": ");
            String wsdlPath = scanner.nextLine().trim();
            
            if (wsdlPath.isEmpty()) {
                break;
            }
            
            File wsdlFile = new File(wsdlPath);
            if (!wsdlFile.exists()) {
                System.err.println("Error: El archivo no existe: " + wsdlPath);
                continue;
            }
            
            wsdlFiles.add(wsdlFile);
            String fileName = wsdlFile.getName();
            if (fileName.length() > 30) {
                fileName = fileName.substring(0, 27) + "...";
            }
            System.out.println("✓ Agregado: " + fileName);
        }
        
        if (wsdlFiles.isEmpty()) {
            System.out.println("No se seleccionaron archivos.");
            return;
        }
        
        System.out.println("\n=== Archivos seleccionados ===");
        for (int i = 0; i < wsdlFiles.size(); i++) {
            String fileName = wsdlFiles.get(i).getName();
            if (fileName.length() > 30) {
                fileName = fileName.substring(0, 27) + "...";
            }
            System.out.println((i + 1) + ". " + fileName);
        }
        
        try {
            generateClasses(wsdlFiles);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    private static void generateClasses(List<File> wsdlFiles) throws Exception {
        System.out.println("\n=== Generando clases ===");
        
        Path tempDir = Files.createTempDirectory("wsdl-gen");
        Path outputDir = tempDir.resolve("output");
        Files.createDirectories(outputDir);
        
        for (int i = 0; i < wsdlFiles.size(); i++) {
            File wsdlFile = wsdlFiles.get(i);
            String fileName = wsdlFile.getName();
            if (fileName.length() > 30) {
                fileName = fileName.substring(0, 27) + "...";
            }
            
            System.out.println((i + 1) + "/" + wsdlFiles.size() + " Procesando: " + fileName);
            
            String[] args = {
                "-d", outputDir.toString(),
                wsdlFile.getAbsolutePath()
            };
            
            WSDLToJava.main(args);
            System.out.println("✓ Completado: " + fileName);
        }
        
        System.out.println("\n✓ Todas las clases generadas exitosamente");
        
        // Crear ZIP en Descargas
        String userHome = System.getProperty("user.home");
        Path downloadsDir = Paths.get(userHome, "Downloads");
        Path zipFile = downloadsDir.resolve("generated-classes.zip");
        createZip(outputDir, zipFile);
        System.out.println("Archivo guardado en Descargas: " + zipFile.getFileName());
        
        // Limpiar archivos temporales
        deleteDirectory(tempDir);
    }
    
    private static void createZip(Path sourceDir, Path zipFile) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipFile))) {
            Files.walk(sourceDir)
                .filter(path -> !Files.isDirectory(path))
                .forEach(path -> {
                    try {
                        String relativePath = sourceDir.relativize(path).toString();
                        ZipEntry entry = new ZipEntry(relativePath);
                        zos.putNextEntry(entry);
                        Files.copy(path, zos);
                        zos.closeEntry();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
        }
    }
    
    private static void deleteDirectory(Path dir) throws IOException {
        if (Files.exists(dir)) {
            Files.walk(dir)
                .sorted((a, b) -> b.compareTo(a))
                .forEach(path -> {
                    try {
                        Files.delete(path);
                    } catch (IOException e) {
                        // Ignore
                    }
                });
        }
    }
}