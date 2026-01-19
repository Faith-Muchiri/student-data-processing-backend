package com.dataprocessing.service;

import com.dataprocessing.dto.GenerationResponse;
import com.dataprocessing.entity.Student;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataGenerationService {
    
    private final ExcelService excelService;
    
    @Value("${file.storage.path}")
    private String storagePath;
    
    private static final String[] CLASSES = {"Class1", "Class2", "Class3", "Class4", "Class5"};
    private static final Random random = new Random();
    
    public GenerationResponse generateData(Integer numberOfRecords) {
        try {
            log.info("Starting data generation for {} records", numberOfRecords);
            
            // Create directory if it doesn't exist
            File directory = new File(storagePath);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            
            // Generate file name with timestamp
            String timestamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            String fileName = "students_" + numberOfRecords + "_" + timestamp + ".xlsx";
            String filePath = storagePath + File.separator + fileName;
            
            // Generate student data
            List<Student> students = new ArrayList<>();
            for (int i = 1; i <= numberOfRecords; i++) {
                Student student = generateRandomStudent((long) i);
                students.add(student);
                
                // Log progress for large datasets
                if (i % 100000 == 0) {
                    log.info("Generated {} records", i);
                }
            }
            
            // Create Excel file
            log.info("Writing data to Excel file: {}", fileName);
            excelService.createExcelFile(filePath, students);
            
            log.info("Successfully generated {} records in file: {}", numberOfRecords, fileName);
            return new GenerationResponse(
                "Data generated successfully",
                fileName,
                numberOfRecords
            );
            
        } catch (Exception e) {
            log.error("Error generating data", e);
            throw new RuntimeException("Failed to generate data: " + e.getMessage());
        }
    }
    
    private Student generateRandomStudent(Long studentId) {
        String firstName = generateRandomString(3, 8);
        String lastName = generateRandomString(3, 8);
        LocalDate dob = generateRandomDateOfBirth();
        String className = CLASSES[random.nextInt(CLASSES.length)];
        Integer score = generateRandomScore();
        
        return new Student(studentId, firstName, lastName, dob, className, score);
    }
    
    private String generateRandomString(int minLength, int maxLength) {
        int length = minLength + random.nextInt(maxLength - minLength + 1);
        StringBuilder sb = new StringBuilder();
        
        for (int i = 0; i < length; i++) {
            char c = (char) ('a' + random.nextInt(26));
            if (i == 0) {
                c = Character.toUpperCase(c);
            }
            sb.append(c);
        }
        
        return sb.toString();
    }
    
    private LocalDate generateRandomDateOfBirth() {
        // Generate date between 1-1-2000 and 31-12-2010
        LocalDate start = LocalDate.of(2000, 1, 1);
        LocalDate end = LocalDate.of(2010, 12, 31);
        
        long daysBetween = end.toEpochDay() - start.toEpochDay();
        long randomDay = random.nextLong(daysBetween + 1);
        
        return start.plusDays(randomDay);
    }
    
    private Integer generateRandomScore() {
        // Generate score between 55 and 75
        return 55 + random.nextInt(21);
    }
}
