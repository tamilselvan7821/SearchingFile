package org.zoho.searching.application.service.impl;

import org.zoho.searching.application.service.FileProcessingService;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.ocr.TesseractOCRConfig;
import org.apache.tika.sax.BodyContentHandler;

import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Implementation of FileProcessingService.
 * Handles extraction and processing of various file formats.
 *
 * Supported formats:
 * - Plain text files (TXT)
 * - PDF documents
 * - Images (JPG, JPEG, PNG, BMP, TIFF) with OCR
 * - ZIP archives (with recursive processing)
 */
public class FileProcessingServiceImpl implements FileProcessingService {

    @Override
    public String extractContent(InputStream inputStream) {
        try {
            // Use Tika for auto-detection and extraction
            // Tika will automatically detect format and call appropriate parser
            // with OCR support via Tesseract
            AutoDetectParser parser = new AutoDetectParser();
            BodyContentHandler handler = new BodyContentHandler(-1);
            Metadata metadata = new Metadata();
            ParseContext context = new ParseContext();

            // Configure Tesseract for OCR
            TesseractOCRConfig tesseractConfig = new TesseractOCRConfig();
            context.set(TesseractOCRConfig.class, tesseractConfig);
            context.set(org.apache.tika.parser.Parser.class, parser);

            // Parse document (Tika handles format detection)
            parser.parse(inputStream, handler, metadata, context);
            return handler.toString();
        } catch (Exception e) {
            return "Error processing file: " + e.getMessage();
        }
    }

    @Override
    public String extractPdfContent(InputStream inputStream) {
        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            return text;
        } catch (Exception e) {
            return "Error extracting PDF content: " + e.getMessage();
        }
    }

    @Override
    public String extractTextContent(InputStream inputStream) {
        try {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "Error extracting text content: " + e.getMessage();
        }
    }

    @Override
    public String extractImageContent(InputStream inputStream) {
        try {
            BufferedImage image = javax.imageio.ImageIO.read(inputStream);
            ITesseract tesseract = new Tesseract();
            tesseract.setDatapath("/usr/share/tesseract-ocr/4.00/tessdata");
            tesseract.setLanguage("eng");
            tesseract.setTessVariable("user_defined_dpi", "300");
            return tesseract.doOCR(image);
        } catch (Exception e) {
            return "OCR Error: " + e.getMessage();
        }
    }

    @Override
    public String extractZipContent(InputStream inputStream) {
        StringBuilder content = new StringBuilder();
        try (ZipInputStream zipStream = new ZipInputStream(inputStream)) {
            ZipEntry entry;
            while ((entry = zipStream.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }

                String entryName = entry.getName().toLowerCase();
                byte[] data = zipStream.readAllBytes();
                InputStream entryStream = new ByteArrayInputStream(data);

                String entryContent = "";
                if (entryName.endsWith(".pdf")) {
                    entryContent = extractPdfContent(entryStream);
                } else if (entryName.endsWith(".jpg") || entryName.endsWith(".jpeg")
                        || entryName.endsWith(".png") || entryName.endsWith(".bmp")
                        || entryName.endsWith(".tiff")) {
                    entryContent = extractImageContent(entryStream);
                } else if (entryName.endsWith(".zip")) {
                    entryContent = extractZipContent(entryStream);
                } else {
                    entryContent = extractTextContent(entryStream);
                }

                if (!entryContent.isEmpty()) {
                    content.append("\n--- Content from: ").append(entryName).append(" ---\n");
                    content.append(entryContent);
                }
            }
        } catch (Exception e) {
            return "Error extracting ZIP content: " + e.getMessage();
        }
        return content.toString();
    }
}

