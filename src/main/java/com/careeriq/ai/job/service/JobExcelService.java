package com.careeriq.ai.job.service;

import com.careeriq.ai.job.entity.JobEntity;
import com.careeriq.ai.job.repository.JobRepository;

import org.apache.poi.common.usermodel.HyperlinkType;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class JobExcelService {

    private final JobRepository repository;

    public JobExcelService(JobRepository repository) {
        this.repository = repository;
    }

    public byte[] exportJobs() {

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output =
                     new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Jobs");

            String[] headers = {
                    "ID", "Job Title", "Company",
                    "Location", "Source", "Apply Link"
            };

            Row header = sheet.createRow(0);

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            CellStyle linkStyle = workbook.createCellStyle();
            Font linkFont = workbook.createFont();

            linkFont.setColor(IndexedColors.BLUE.getIndex());
            linkFont.setUnderline(Font.U_SINGLE);
            linkStyle.setFont(linkFont);

            CreationHelper helper =
                    workbook.getCreationHelper();

            int index = 1;

            for (JobEntity job : repository.findAll()) {

                Row row = sheet.createRow(index++);

                row.createCell(0).setCellValue(job.getId());
                row.createCell(1).setCellValue(safe(job.getTitle()));
                row.createCell(2).setCellValue(safe(job.getCompany()));
                row.createCell(3).setCellValue(safe(job.getLocation()));
                row.createCell(4).setCellValue(safe(job.getSource()));

                Cell linkCell = row.createCell(5);
                linkCell.setCellValue("Apply");

                if (job.getApplyUrl() != null
                        && job.getApplyUrl().startsWith("https://")) {

                    Hyperlink hyperlink =
                            helper.createHyperlink(HyperlinkType.URL);

                    hyperlink.setAddress(job.getApplyUrl());

                    linkCell.setHyperlink(hyperlink);
                    linkCell.setCellStyle(linkStyle);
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
        if (value == null) return "";

        if (!value.isEmpty()
                && "=+-@\t\r".indexOf(value.charAt(0)) >= 0) {
            return "'" + value;
        }

        return value;
    }
}