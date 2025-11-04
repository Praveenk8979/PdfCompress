package com.merger.controller;

/*  @Author Govind Sharma
    Created on 16/10/24
*/
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PdfMergerController {

	@GetMapping("")
	public String home() {
		return "home";
	}

	@PostMapping("/merge")
	public ResponseEntity<Map<String, Object>> merge(@RequestParam("source") String source,
			@RequestParam("destination") String destination) throws IOException {
		Map<String, Object> response = new HashMap<>();
		long count = 0;

		File rootFolder = new File(source);
		if (!rootFolder.exists() || !rootFolder.isDirectory()) {
			response.put("success", false);
			response.put("message", "Source directory not found or is not a directory");
			return ResponseEntity.status(400).body(response);
		}

		List<File> lFiles = findAllLPdfs(rootFolder.toPath());

		if (lFiles.size() > 0) {
			for (File lFile : lFiles) {
				String namel = lFile.getName();
				System.out.println("Processing: " + namel);
				String originalName = namel.substring(0, namel.lastIndexOf('L'));

				// Find the corresponding R.pdf in the rootFolder or any subdirectory
				File file2 = findMatchingRFile(rootFolder, originalName);
				if (file2 != null) {
					System.out.println("Found matching file: " + file2.getAbsolutePath());
					try (PDDocument doc1 = PDDocument.load(lFile); PDDocument doc2 = PDDocument.load(file2)) {

						PDFMergerUtility merger = new PDFMergerUtility();
						merger.addSource(lFile);
						merger.addSource(file2);
						String relativePath = rootFolder.toPath().relativize(lFile.toPath().getParent()).toString();  // Get the relative path
			            File destinationFolder = new File(destination + File.separator + relativePath); // Create corresponding folder inside destination
			            if (!destinationFolder.exists()) {
			                destinationFolder.mkdirs(); // Create subdirectories if they don't exist
			            }

			            // Save the merged file inside the destination folder, maintaining the relative path
			            String mergedFilePath = destinationFolder + File.separator + originalName + ".pdf";
			            merger.setDestinationFileName(mergedFilePath);
			            merger.mergeDocuments(null); // Pass null for default options
			            doc1.close();
			            doc2.close();
			            count++;
					} catch (IOException e) {
						// Skip corrupted PDF files and log error message
						System.err.println("Skipping files due to error: " + e.getMessage());
						continue; // Move on to the next file
					}
					lFile.delete();
					file2.delete();
				} else {
					System.out.println("No matching R.pdf file found for: " + namel);
				}
			}
		}
        System.out.println("Total Merged Count "+count);
		response.put("success", true);
		response.put("message", "Merge and Save successful. Total merged files: " + count);
		return ResponseEntity.ok(response);
	}

//	private List<File> findAllLPdfs(File folder) {
//		List<File> lFiles = new ArrayList<>();
//		File[] files = folder.listFiles();
//
//		if (files != null) {
//			for (File file : files) {
//				if (file.isDirectory()) {
//					// Recursively search in subdirectories
//					lFiles.addAll(findAllLPdfs(file));
//				} else if (file.getName().toUpperCase().endsWith("L.PDF")) {
//					lFiles.add(file);
//				}
//			}
//		}
//		return lFiles;
//	}

	private File findMatchingRFile(File directory, String originalName) {
		File[] rFiles = directory.listFiles((dir, name) -> name.equalsIgnoreCase(originalName + "R.pdf")
				|| name.equalsIgnoreCase(originalName.trim() + "R.pdf")
				|| name.equalsIgnoreCase(originalName + " R.pdf"));

		if (rFiles != null && rFiles.length > 0) {
			return rFiles[0];
		}

		// Search subdirectories recursively
		File[] subDirectories = directory.listFiles(File::isDirectory);
		if (subDirectories != null) {
			for (File subDirectory : subDirectories) {
				File result = findMatchingRFile(subDirectory, originalName);
				if (result != null) {
					return result;
				}
			}
		}
		return null;
	}

	List<File> findAllLPdfs(Path sourceFolder) throws IOException {
		List<File> pdfFiles = new ArrayList<>();
		Files.walk(sourceFolder).filter(Files::isRegularFile).filter(path -> path.toString().endsWith("L.pdf"))
				.map(Path::toFile).forEach(pdfFiles::add);
		return pdfFiles;
	}
}