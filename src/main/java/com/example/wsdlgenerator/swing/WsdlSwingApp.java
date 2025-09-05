package com.example.wsdlgenerator.swing;

import org.apache.cxf.tools.wsdlto.WSDLToJava;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class WsdlSwingApp extends JFrame {

    private DefaultTableModel tableModel;
    private JTable fileTable;
    private List<File> selectedFiles;
    private JTextArea logArea;
    private JButton generateButton;

    public WsdlSwingApp() {
        selectedFiles = new ArrayList<>();
        setTitle("WSDL to Java Generator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Panel superior con botones
        JPanel topPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Agregar WSDL");
        JButton removeButton = new JButton("Quitar");
        generateButton = new JButton("Generar Clases");
        JButton exitButton = new JButton("Salir");
        generateButton.setEnabled(false);

        addButton.addActionListener(this::addFiles);
        removeButton.addActionListener(this::removeFile);
        generateButton.addActionListener(this::generateClasses);
        exitButton.addActionListener(e -> System.exit(0));

        topPanel.add(addButton);
        topPanel.add(removeButton);
        topPanel.add(generateButton);
        topPanel.add(exitButton);

        // Tabla de archivos
        String[] columns = {"Núm.", "Archivo", "Ruta"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        fileTable = new JTable(tableModel);
        fileTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        fileTable.getColumnModel().getColumn(1).setPreferredWidth(250);
        fileTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        fileTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        fileTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScroll = new JScrollPane(fileTable);
        tableScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        tableScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        // Área de log
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setPreferredSize(new Dimension(0, 250));

        // Panel central con divisor
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, logScroll);
        splitPane.setDividerLocation(200);
        splitPane.setResizeWeight(0.4);

        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }

    private void addFiles(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Archivos WSDL", "wsdl", "xml"));
        fileChooser.setMultiSelectionEnabled(true);
        
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File[] files = fileChooser.getSelectedFiles();
            for (File file : files) {
                if (!selectedFiles.contains(file)) {
                    selectedFiles.add(file);
                    String fileName = file.getName();
                    if (fileName.length() > 30) {
                        fileName = fileName.substring(0, 27) + "...";
                    }
                    tableModel.addRow(new Object[]{
                        selectedFiles.size(),
                        fileName,
                        file.getParent()
                    });
                }
            }
            generateButton.setEnabled(!selectedFiles.isEmpty());
        }
    }

    private void removeFile(ActionEvent e) {
        int selectedRow = fileTable.getSelectedRow();
        if (selectedRow >= 0) {
            selectedFiles.remove(selectedRow);
            tableModel.removeRow(selectedRow);
            
            // Actualizar números
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                tableModel.setValueAt(i + 1, i, 0);
            }
            
            generateButton.setEnabled(!selectedFiles.isEmpty());
        }
    }

    private void generateClasses(ActionEvent e) {
        if (selectedFiles.isEmpty()) return;

        generateButton.setEnabled(false);
        logArea.setText("");
        
        new Thread(() -> {
            try {
                SwingUtilities.invokeLater(() -> logArea.append("=== Generando clases ===\n"));

                Path tempDir = Files.createTempDirectory("wsdl-gen");
                Path outputDir = tempDir.resolve("output");
                Files.createDirectories(outputDir);

                for (int i = 0; i < selectedFiles.size(); i++) {
                    File wsdlFile = selectedFiles.get(i);
                    String fileName = wsdlFile.getName();
                    if (fileName.length() > 30) {
                        fileName = fileName.substring(0, 27) + "...";
                    }

                    final String displayName = fileName;
                    final int current = i + 1;
                    final int total = selectedFiles.size();
                    
                    SwingUtilities.invokeLater(() -> 
                        logArea.append("[" + current + "/" + total + "] Procesando: " + displayName + "\n"));

                    String[] args = {
                        "-d", outputDir.toString(),
                        "-p", "com.generated." + wsdlFile.getName().replaceAll("\\.(wsdl|xml)$", "").toLowerCase().replaceAll("[^a-zA-Z0-9]", ""),
                        wsdlFile.getAbsolutePath()
                    };

                    SwingUtilities.invokeLater(() -> 
                        logArea.append("  → Ejecutando wsdl2java...\n"));
                    
                    WSDLToJava.main(args);
                    
                    SwingUtilities.invokeLater(() -> 
                        logArea.append("  ✓ Completado: " + displayName + "\n\n"));
                }

                SwingUtilities.invokeLater(() -> 
                    logArea.append("=== ✓ PROCESO COMPLETADO ===\n"));
                
                SwingUtilities.invokeLater(() -> 
                    logArea.append("Total archivos procesados: " + selectedFiles.size() + "\n"));

                // Crear ZIP en Descargas
                String userHome = System.getProperty("user.home");
                Path downloadsDir = Paths.get(userHome, "Downloads");
                
                SwingUtilities.invokeLater(() -> 
                    logArea.append("\nCreando archivo ZIP...\n"));
                
                String zipName = "wsdl-to-java-classes.zip";
                
                Path zipFile = downloadsDir.resolve(zipName);
                createZip(outputDir, zipFile);
                
                SwingUtilities.invokeLater(() -> 
                    logArea.append("✓ Archivo guardado: " + zipFile.getFileName() + "\n"));

                deleteDirectory(tempDir);

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> 
                    logArea.append("Error: " + ex.getMessage() + "\n"));
            } finally {
                SwingUtilities.invokeLater(() -> generateButton.setEnabled(true));
            }
        }).start();
    }

    private void createZip(Path sourceDir, Path zipFile) throws IOException {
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new WsdlSwingApp().setVisible(true);
        });
    }
}