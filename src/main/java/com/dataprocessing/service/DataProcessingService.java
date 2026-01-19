package com.dataprocessing.service;

import com.dataprocessing.dto.ProcessingResponse;
import com.opencsv.CSVWriter;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class DataProcessingService {
    
    @Value("${file.storage.path}")
    private String storagePath;
    
    public ProcessingResponse processExcelToCsv(MultipartFile file) {
        try {
            log.info("Starting Excel to CSV processing for file: {}", file.getOriginalFilename());
            
            // Read Excel file
            Workbook workbook = new XSSFWorkbook(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
            
            // Generate CSV file name
            String originalFileName = file.getOriginalFilename();
            String csvFileName = originalFileName.replace(".xlsx", ".csv").replace(".xls", ".csv");
            String csvFilePath = storagePath + File.separator + csvFileName;
            
            // Process and write to CSV
            int recordsProcessed = 0;
            try (CSVWriter csvWriter = new CSVWriter(new FileWriter(csvFilePath))) {
                
                // Write header
                Row headerRow = sheet.getRow(0);
                String[] headers = new String[headerRow.getLastCellNum()];
                for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                    headers[i] = headerRow.getCell(i).getStringCellValue();
                }
                csvWriter.writeNext(headers);
                
                // Process data rows
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row != null) {
                        String[] data = new String[6];
                        
                        // studentId
                        data[0] = String.valueOf((long) row.getCell(0).getNumericCellValue());
                        
                        // firstName
                        data[1] = row.getCell(1).getStringCellValue();
                        
                        // lastName
                        data[2] = row.getCell(2).getStringCellValue();
                        
                        // DOB
                        Cell dobCell = row.getCell(3);
                        if (dobCell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(dobCell)) {
                            LocalDate dob = dobCell.getLocalDateTimeCellValue().toLocalDate();
                            data[3] = dob.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                        } else {
                            data[3] = dobCell.getStringCellValue();
                        }
                        
                        // class
                        data[4] = row.getCell(4).getStringCellValue();
                        
                        // score (Excel score + 10)
                        int originalScore = (int) row.getCell(5).getNumericCellValue();
                        int updatedScore = originalScore + 10;
                        data[5] = String.valueOf(updatedScore);
                        
                        csvWriter.writeNext(data);
                        recordsProcessed++;
                        
                        // Log progress
                        if (recordsProcessed % 100000 == 0) {
                            log.info("Processed {} records", recordsProcessed);
                        }
                    }
                }
            }
            
            workbook.close();
            
            log.info("Successfully processed {} records to CSV file: {}", recordsProcessed, csvFileName);
            return new ProcessingResponse(
                "Excel file processed successfully",
                csvFileName,
                recordsProcessed
            );
            
        } catch (Exception e) {
            log.error("Error processing Excel to CSV", e);
            throw new RuntimeException("Failed to process Excel file: " + e.getMessage());
        }
    }
}