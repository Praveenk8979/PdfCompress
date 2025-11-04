package com.compress.controller;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.JPEGFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@Controller
public class PdfCompress {

    @Value("${app.backup.base-dir}")
    private String backupBaseDir;

    @GetMapping("/compress")
    public String goHome() {
        return "home";  // JSP: /WEB-INF/views/home.jsp
    }

    @PostMapping("/compress")
    public ResponseEntity<Map<String, Object>> compress(@RequestParam("source") String source) {
        Map<String, Object> response = new HashMap<>();
        long compressCount = 0;

        File rootFolder = new File(source);
        if (!rootFolder.exists() || !rootFolder.isDirectory()) {
            response.put("success", false);
            response.put("message", "Source directory not found or is not a directory");
            return ResponseEntity.status(400).body(response);
        }

        try {
            List<File> pdfFiles = findAllPdfs(rootFolder.toPath());
            if (pdfFiles.isEmpty()) {
                response.put("success", false);
                response.put("message", "No PDF files found in the given folder");
                return ResponseEntity.status(400).body(response);
            }

            for (File pdfFile : pdfFiles) {
                try {
                    // 1. Original PDF ko backup folder me copy karo (subfolder structure maintain)
                    Path relativePath = rootFolder.toPath().relativize(pdfFile.toPath());
                    File backupFile = new File(backupBaseDir, relativePath.toString());
                    backupFile.getParentFile().mkdirs();
                    Files.copy(pdfFile.toPath(), backupFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                    // 2. Compress PDF (temporary file create hoga)
                    File compressedTempFile = compressPdf(pdfFile);

                    // 3. Original file ko compressed file se replace karo
                    Files.move(
                            compressedTempFile.toPath(),
                            pdfFile.toPath(),
                            StandardCopyOption.REPLACE_EXISTING
                    );

                    compressCount++;
                    System.out.println("[" + compressCount + "] Backup + Compressed: " + pdfFile.getName());

                } catch (Exception e) {
                    System.err.println("Compression failed for " + pdfFile.getName() + ": " + e.getMessage());
                }
            }

        } catch (IOException e) {
            response.put("success", false);
            response.put("message", "Error scanning folder: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }

        System.out.println("✅ Total Compressed PDFs: " + compressCount);

        response.put("success", true);
        response.put("message", "Compression completed. Total files compressed: " + compressCount);
        return ResponseEntity.ok(response);
    }

    // Helper: Find all PDFs
    private List<File> findAllPdfs(Path sourceFolder) throws IOException {
        List<File> pdfFiles = new ArrayList<>();
        Files.walk(sourceFolder)
                .filter(Files::isRegularFile)
                .filter(path -> path.getFileName().toString().toLowerCase().endsWith(".pdf"))
                .map(Path::toFile)
                .forEach(pdfFiles::add);
        return pdfFiles;
    }

    // Helper: Compress PDF and return temporary file
    private File compressPdf(File inputFile) throws IOException {
        try (PDDocument document = PDDocument.load(inputFile)) {
            PDDocument outputDoc = new PDDocument();

            for (int i = 0; i < document.getNumberOfPages(); i++) {
                BufferedImage bim = new org.apache.pdfbox.rendering.PDFRenderer(document)
                        .renderImageWithDPI(i, 100); // DPI kam, size kam karega

                PDImageXObject pdImage = JPEGFactory.createFromImage(outputDoc, bim, 0.5f); // 50% quality

                PDPage page = new PDPage(new PDRectangle(bim.getWidth(), bim.getHeight()));
                outputDoc.addPage(page);

                try (PDPageContentStream contentStream = new PDPageContentStream(outputDoc, page)) {
                    contentStream.drawImage(pdImage, 0, 0, bim.getWidth(), bim.getHeight());
                }
            }

            // Temp file banate hain jo baad me overwrite hoga
            File compressedFile = new File(inputFile.getParent(),
                    inputFile.getName().replace(".pdf", "_temp.pdf"));
            outputDoc.save(compressedFile);
            outputDoc.close();
            return compressedFile;
        }
    }
}
