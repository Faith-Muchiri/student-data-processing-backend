package com.dataprocessing.controller;

import com.dataprocessing.entity.Student;
import com.dataprocessing.service.StudentReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class StudentReportController {
    
    private final StudentReportService studentReportService;
    
    @GetMapping
    public ResponseEntity<Page<Student>> getStudents(
            @RequestParam(required = false) Long studentId,
            @RequestParam(name = "class", required = false) String className,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            log.info("Fetching students - studentId: {}, className: {}, page: {}, size: {}", 
                     studentId, className, page, size);
            
            Pageable pageable = PageRequest.of(page, size, Sort.by("studentId").ascending());
            Page<Student> students = studentReportService.getStudents(studentId, className, pageable);
            
            return ResponseEntity.ok(students);
            
        } catch (Exception e) {
            log.error("Error fetching students", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportToExcel(
            @RequestParam(required = false) Long studentId,
            @RequestParam(name = "class", required = false) String className) {
        try {
            log.info("Exporting students to Excel - studentId: {}, className: {}", studentId, className);
            
            byte[] excelData = studentReportService.exportToExcel(studentId, className);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "student-report.xlsx");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelData);
            
        } catch (Exception e) {
            log.error("Error exporting to Excel", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportToCsv(
            @RequestParam(required = false) Long studentId,
            @RequestParam(name = "class", required = false) String className) {
        try {
            log.info("Exporting students to CSV - studentId: {}, className: {}", studentId, className);
            
            byte[] csvData = studentReportService.exportToCsv(studentId, className);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("text/csv"));
            headers.setContentDispositionFormData("attachment", "student-report.csv");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(csvData);
            
        } catch (Exception e) {
            log.error("Error exporting to CSV", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportToPdf(
            @RequestParam(required = false) Long studentId,
            @RequestParam(name = "class", required = false) String className) {
        try {
            log.info("Exporting students to PDF - studentId: {}, className: {}", studentId, className);
            
            byte[] pdfData = studentReportService.exportToPdf(studentId, className);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "student-report.pdf");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfData);
            
        } catch (Exception e) {
            log.error("Error exporting to PDF", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}