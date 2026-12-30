package com.careeriq.ai.resume.service;

import com.careeriq.ai.generated.model.Resume;
import com.careeriq.ai.resume.entity.ResumeEntity;
import com.careeriq.ai.resume.repository.ResumeRepository;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.ZoneId;

@Service
public class ResumeService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final String PDF_TYPE = "application/pdf";

    private static final String DOCX_TYPE =
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

    private final ResumeRepository resumeRepository;

    public ResumeService(ResumeRepository resumeRepository) {
        this.resumeRepository = resumeRepository;
    }

    /**
     * Upload resume and return generated OpenAPI DTO.
     */
    public Resume uploadResumeDto(MultipartFile file) {

        ResumeEntity entity = uploadResume(file);

        Resume dto = new Resume();

        dto.setId(entity.getId());
        dto.setFileName(entity.getFileName());
        dto.setContentType(entity.getContentType());

        dto.setUploadedAt(
                entity.getUploadedAt()
                        .atZone(ZoneId.of("Asia/Kolkata"))
                        .toOffsetDateTime()
        );

        return dto;
    }

    /**
     * Validate, extract text, and save resume in MySQL.
     */
    public ResumeEntity uploadResume(MultipartFile file) {

        validateFile(file);

        try {

            byte[] fileBytes = file.getBytes();

            String extractedText;

            if (PDF_TYPE.equals(file.getContentType())) {

                extractedText = extractPdfText(fileBytes);

            } else if (DOCX_TYPE.equals(file.getContentType())) {

                extractedText = extractDocxText(fileBytes);

            } else {
                throw new ResponseStatusException(
                        HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                        "Only PDF and DOCX files are supported"
                );
            }

            if (extractedText == null
                    || extractedText.isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Unable to extract text from resume"
                );
            }

            ResumeEntity entity = new ResumeEntity();

            entity.setFileName(file.getOriginalFilename());
            entity.setContentType(file.getContentType());
            entity.setExtractedText(extractedText);

            return resumeRepository.save(entity);

        } catch (IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Failed to process resume file",
                    e
            );
        }
    }

    /**
     * Validate uploaded resume.
     */
    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Resume file cannot be empty"
            );
        }

        if (file.getSize() > MAX_FILE_SIZE) {

            throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "Resume size cannot exceed 5 MB"
            );
        }

        String contentType = file.getContentType();

        if (!PDF_TYPE.equals(contentType)
                && !DOCX_TYPE.equals(contentType)) {

            throw new ResponseStatusException(
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Only PDF and DOCX resumes are supported"
            );
        }
    }

    /**
     * Extract text from PDF.
     */
    private String extractPdfText(byte[] fileBytes)
            throws IOException {

        try (var document = Loader.loadPDF(fileBytes)) {

            PDFTextStripper stripper = new PDFTextStripper();

            return stripper.getText(document);
        }
    }

    /**
     * Extract text from DOCX.
     */
    private String extractDocxText(byte[] fileBytes)
            throws IOException {

        try (XWPFDocument document =
                     new XWPFDocument(
                             new ByteArrayInputStream(fileBytes))) {

            StringBuilder text = new StringBuilder();

            document.getParagraphs().forEach(paragraph ->
                    text.append(paragraph.getText())
                            .append("\n")
            );

            document.getTables().forEach(table ->
                    table.getRows().forEach(row ->
                            row.getTableCells().forEach(cell ->
                                    text.append(cell.getText())
                                            .append("\n")
                            )
                    )
            );

            return text.toString();
        }
    }

    /**
     * Retrieve resume by ID for Spring AI operations.
     */
    public ResumeEntity getResume(Long resumeId) {

        return resumeRepository.findById(resumeId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Resume not found with ID: " + resumeId
                        )
                );
    }
}