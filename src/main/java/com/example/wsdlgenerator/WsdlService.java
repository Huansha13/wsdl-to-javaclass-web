package com.example.wsdlgenerator;

import org.apache.cxf.tools.wsdlto.WSDLToJava;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class WsdlService {

    public byte[] generateJavaClasses(MultipartFile wsdlFile) throws Exception {
        Path tempDir = Files.createTempDirectory("wsdl-gen");
        Path wsdlPath = tempDir.resolve("input.wsdl");
        Path outputDir = tempDir.resolve("output");
        
        try {
            // Guardar WSDL
            Files.copy(wsdlFile.getInputStream(), wsdlPath);
            Files.createDirectories(outputDir);
            
            // Generar clases
            String[] args = {
                "-d", outputDir.toString(),
                wsdlPath.toString()
            };
            
            WSDLToJava.main(args);
            
            // Crear ZIP
            return createZip(outputDir);
            
        } finally {
            deleteDirectory(tempDir);
        }
    }
    
    private byte[] createZip(Path sourceDir) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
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
        return baos.toByteArray();
    }
    
    private void deleteDirectory(Path dir) throws IOException {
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