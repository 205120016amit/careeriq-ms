package com.careeriq.ai.job.service;

import com.careeriq.ai.job.entity.JobEntity;
import com.careeriq.ai.job.repository.JobRepository;

import org.apache.poi.common.usermodel.HyperlinkType;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class JobExcelService {

    private final JobRepository jobRepository;

    public JobExcelService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public byte[] exportJobs() {

        List<JobEntity> jobs = jobRepository.findAll();

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output =
                     new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Jobs");

            String[] headers = {
                    "ID",
                    "Job Title",
                    "Company",
                    "Location",
                    "Source",
                    "Apply Link"
            };

            Row header = sheet.createRow(0);

            for (int i = 0; i < headers.length; i++) {
                header.createCell(i)
                        .setCellValue(headers[i]);
            }

            CreationHelper helper =
                    workbook.getCreationHelper();

            CellStyle hyperlinkStyle =
                    workbook.createCellStyle();

            Font font = workbook.createFont();
            font.setColor(IndexedColors.BLUE.getIndex());
            font.setUnderline(Font.U_SINGLE);

            hyperlinkStyle.setFont(font);

            int rowIndex = 1;

            for (JobEntity job : jobs) {

                Row row = sheet.createRow(rowIndex++);

                row.createCell(0)
                        .setCellValue(job.getId());

                row.createCell(1)
                        .setCellValue(safe(job.getTitle()));

                row.createCell(2)
                        .setCellValue(safe(job.getCompany()));

                row.createCell(3)
                        .setCellValue(safe(job.getLocation()));

                row.createCell(4)
                        .setCellValue(safe(job.getSource()));

                Cell linkCell = row.createCell(5);

                linkCell.setCellValue("Apply");

                if (job.getApplyUrl() != null
                        && job.getApplyUrl().startsWith("https://")) {

                    Hyperlink link =
                            helper.createHyperlink(
                                    HyperlinkType.URL);

                    link.setAddress(job.getApplyUrl());

                    linkCell.setHyperlink(link);
                    linkCell.setCellStyle(hyperlinkStyle);
                }
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.setColumnWidth(i, 6500);
            }

            workbook.write(output);

            return output.toByteArray();

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to generate Excel", e);
        }
    }

    private String safe(String value) {

        if (value == null) {
            return "";
        }

        if (!value.isEmpty()
                && "=+-@\t\r".indexOf(value.charAt(0)) >= 0) {
            return "'" + value;
        }

        return value;
    }
}