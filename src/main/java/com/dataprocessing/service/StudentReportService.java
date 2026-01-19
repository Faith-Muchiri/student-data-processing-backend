package com.dataprocessing.service;

import com.dataprocessing.entity.Student;
import com.dataprocessing.repository.StudentRepository;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import com.opencsv.CSVWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentReportService {
    
    private final StudentRepository studentRepository;
    private final ExcelService excelService;
    
    public Page<Student> getStudents(Long studentId, String className, Pageable pageable) {
        log.info("Fetching students with filters - studentId: {}, className: {}, page: {}", 
                 studentId, className, pageable.getPageNumber());
        
        return studentRepository.findByFilters(studentId, className, pageable);
    }
    
    public byte[] exportToExcel(Long studentId, String className) {
        try {
            log.info("Exporting students to Excel with filters - studentId: {}, className: {}", 
                     studentId, className);
            
            List<Student> students = studentRepository.findAllByFilters(studentId, className);
            
            Workbook workbook = excelService.createExcelWorkbook(students);
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            log.info("Successfully exported {} students to Excel", students.size());
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            log.error("Error exporting to Excel", e);
            throw new RuntimeException("Failed to export to Excel: " + e.getMessage());
        }
    }
    
    public byte[] exportToCsv(Long studentId, String className) {
        try {
            log.info("Exporting students to CSV with filters - studentId: {}, className: {}", 
                     studentId, className);
            
            List<Student> students = studentRepository.findAllByFilters(studentId, className);
            
            StringWriter stringWriter = new StringWriter();
            CSVWriter csvWriter = new CSVWriter(stringWriter);
            
            // Write header
            String[] header = {"studentId", "firstName", "lastName", "DOB", "class", "score"};
            csvWriter.writeNext(header);
            
            // Write data
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            for (Student student : students) {
                String[] data = {
                    student.getStudentId().toString(),
                    student.getFirstName(),
                    student.getLastName(),
                    student.getDob().format(formatter),
                    student.getClassName(),
                    student.getScore().toString()
                };
                csvWriter.writeNext(data);
            }
            
            csvWriter.close();
            
            log.info("Successfully exported {} students to CSV", students.size());
            return stringWriter.toString().getBytes();
            
        } catch (Exception e) {
            log.error("Error exporting to CSV", e);
            throw new RuntimeException("Failed to export to CSV: " + e.getMessage());
        }
    }
    
    public byte[] exportToPdf(Long studentId, String className) {
        try {
            log.info("Exporting students to PDF with filters - studentId: {}, className: {}", 
                     studentId, className);
            
            List<Student> students = studentRepository.findAllByFilters(studentId, className);
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);
            
            // Add title
            document.add(new Paragraph("Student Report")
                    .setFontSize(20)
                    .setBold());
            
            document.add(new Paragraph(" ")); // Spacer
            
            // Create table
            Table table = new Table(UnitValue.createPercentArray(new float[]{1, 2, 2, 2, 1, 1}));
            table.setWidth(UnitValue.createPercentValue(100));
            
            // Add headers
            table.addHeaderCell("Student ID");
            table.addHeaderCell("First Name");
            table.addHeaderCell("Last Name");
            table.addHeaderCell("Date of Birth");
            table.addHeaderCell("Class");
            table.addHeaderCell("Score");
            
            // Add data
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            for (Student student : students) {
                table.addCell(student.getStudentId().toString());
                table.addCell(student.getFirstName());
                table.addCell(student.getLastName());
                table.addCell(student.getDob().format(formatter));
                table.addCell(student.getClassName());
                table.addCell(student.getScore().toString());
            }
            
            document.add(table);
            document.close();
            
            log.info("Successfully exported {} students to PDF", students.size());
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            log.error("Error exporting to PDF", e);
            throw new RuntimeException("Failed to export to PDF: " + e.getMessage());
        }
    }
}