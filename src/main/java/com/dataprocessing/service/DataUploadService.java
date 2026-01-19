package com.dataprocessing.service;

import com.dataprocessing.dto.UploadResponse;
import com.dataprocessing.entity.Student;
import com.dataprocessing.repository.StudentRepository;
import com.opencsv.CSVReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataUploadService {
    
    private final StudentRepository studentRepository;
    
    @Transactional
    public UploadResponse uploadCsvToDatabase(MultipartFile file) {
        try {
            log.info("Starting CSV upload to database for file: {}", file.getOriginalFilename());
            
            List<Student> students = new ArrayList<>();
            int recordsSaved = 0;
            
            try (CSVReader csvReader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
                // Skip header
                csvReader.readNext();
                
                String[] line;
                while ((line = csvReader.readNext()) != null) {
                    Student student = new Student();
                    
                    // studentId
                    student.setStudentId(Long.parseLong(line[0]));
                    
                    // firstName
                    student.setFirstName(line[1]);
                    
                    // lastName
                    student.setLastName(line[2]);
                    
                    // DOB
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    student.setDob(LocalDate.parse(line[3], formatter));
                    
                    // className
                    student.setClassName(line[4]);
                    
                    // score (CSV score + 5)
                    int csvScore = Integer.parseInt(line[5]);
                    int finalScore = csvScore + 5;
                    student.setScore(finalScore);
                    
                    students.add(student);
                    
                    // Batch save every 1000 records for better performance
                    if (students.size() >= 1000) {
                        studentRepository.saveAll(students);
                        recordsSaved += students.size();
                        students.clear();
                        
                        // Log progress
                        if (recordsSaved % 100000 == 0) {
                            log.info("Saved {} records to database", recordsSaved);
                        }
                    }
                }
                
                // Save remaining records
                if (!students.isEmpty()) {
                    studentRepository.saveAll(students);
                    recordsSaved += students.size();
                }
            }
            
            log.info("Successfully uploaded {} records to database", recordsSaved);
            return new UploadResponse(
                "CSV file uploaded successfully",
                recordsSaved
            );
            
        } catch (Exception e) {
            log.error("Error uploading CSV to database", e);
            throw new RuntimeException("Failed to upload CSV file: " + e.getMessage());
        }
    }
}