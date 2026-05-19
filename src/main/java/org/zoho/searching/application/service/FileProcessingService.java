package org.zoho.searching.application.service;

import java.io.InputStream;

/**
 * Service for processing files and extracting their content.
 * Handles multiple file formats: PDF, images (with OCR), text, and ZIP archives.
 *
 * Responsibilities:
 * - Auto-detect file type and extract content
 * - Perform OCR on images using Tesseract
 * - Extract text from PDFs
 * - Handle nested files in ZIP archives
 * - Support plain text files
 * - Integrate Tika for robust format detection
 */
public interface FileProcessingService {

    /**
     * Extracts text content from any supported file format.
     * Uses Tika for auto-detection and format-specific extraction.
     * Supports OCR for images.
     *
     * @param inputStream File input stream
     * @return Extracted text content
     */
    String extractContent(InputStream inputStream);

    /**
     * Extracts text from PDF files.
     *
     * @param inputStream PDF input stream
     * @return Text content from PDF
     */
    String extractPdfContent(InputStream inputStream);

    /**
     * Extracts text from text files.
     *
     * @param inputStream Text file input stream
     * @return File content as string
     */
    String extractTextContent(InputStream inputStream);

    /**
     * Performs OCR on image files to extract text.
     * Supports: JPG, JPEG, PNG, BMP, TIFF
     *
     * @param inputStream Image input stream
     * @return Extracted text from image
     */
    String extractImageContent(InputStream inputStream);

    /**
     * Extracts and processes all files within a ZIP archive.
     * Recursively processes nested archives.
     *
     * @param inputStream ZIP file input stream
     * @return Concatenated content from all files in archive
     */
    String extractZipContent(InputStream inputStream);
}

