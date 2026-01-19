package com.dataprocessing.controller;

import com.dataprocessing.dto.GenerationRequest;
import com.dataprocessing.dto.GenerationResponse;
import com.dataprocessing.dto.ProcessingResponse;
import com.dataprocessing.dto.UploadResponse;
import com.dataprocessing.service.DataGenerationService;
import com.dataprocessing.service.DataProcessingService;
import com.dataprocessing.service.DataUploadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class DataController {
    
    private final DataGenerationService dataGenerationService;
    private final DataProcessingService dataProcessingService;
    private final DataUploadService dataUploadService;
    
    @PostMapping("/generate")
    public ResponseEntity<GenerationResponse> generateData(
            @Valid @RequestBody GenerationRequest request) {
        try {
            log.info("Received request to generate {} records", request.getNumberOfRecords());
            GenerationResponse response = dataGenerationService.generateData(request.getNumberOfRecords());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error in generate endpoint", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new GenerationResponse("Error: " + e.getMessage(), null, 0));
        }
    }
    
    @PostMapping("/process")
    public ResponseEntity<ProcessingResponse> processExcelToCsv(
            @RequestParam("file") MultipartFile file) {
        try {
            log.info("Received Excel file for processing: {}", file.getOriginalFilename());
            
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ProcessingResponse("File is empty", null, 0));
            }
            
            if (!file.getOriginalFilename().endsWith(".xlsx") && 
                !file.getOriginalFilename().endsWith(".xls")) {
                return ResponseEntity.badRequest()
                        .body(new ProcessingResponse("Invalid file format. Please upload an Excel file.", null, 0));
            }
            
            ProcessingResponse response = dataProcessingService.processExcelToCsv(file);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error in process endpoint", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ProcessingResponse("Error: " + e.getMessage(), null, 0));
        }
    }
    
    @PostMapping("/upload")
    public ResponseEntity<UploadResponse> uploadCsvToDatabase(
            @RequestParam("file") MultipartFile file) {
        try {
            log.info("Received CSV file for upload: {}", file.getOriginalFilename());
            
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new UploadResponse("File is empty", 0));
            }
            
            if (!file.getOriginalFilename().endsWith(".csv")) {
                return ResponseEntity.badRequest()
                        .body(new UploadResponse("Invalid file format. Please upload a CSV file.", 0));
            }
            
            UploadResponse response = dataUploadService.uploadCsvToDatabase(file);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error in upload endpoint", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new UploadResponse("Error: " + e.getMessage(), 0));
        }
    }
}