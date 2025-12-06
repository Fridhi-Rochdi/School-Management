package com.school.service;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvException;
import com.school.dto.StudentResponseDto;
import com.school.entity.Level;
import com.school.entity.Student;
import com.school.exception.BadRequestException;
import com.school.exception.InternalServerException;
import com.school.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * CSV Import/Export service for students
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CsvService {

    private final StudentRepository studentRepository;
    private final StudentService studentService;

    private static final String[] CSV_HEADERS = {
            "ID", "Username", "Level", "First Name", "Last Name", "Email", "Phone", "Address"
    };

    /**
     * Export students to CSV
     */
    public ByteArrayInputStream exportStudentsToCsv() {
        log.info("Exporting students to CSV");

        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
             CSVWriter csvWriter = new CSVWriter(writer)) {

            // Write header
            csvWriter.writeNext(CSV_HEADERS);

            // Get all students
            List<StudentResponseDto> students = studentService.getAllStudentsForExport();

            // Write data
            for (StudentResponseDto student : students) {
                String[] data = {
                        student.getId() != null ? student.getId().toString() : "",
                        student.getUsername() != null ? student.getUsername() : "",
                        student.getLevel() != null ? student.getLevel().name() : "",
                        student.getFirstName() != null ? student.getFirstName() : "",
                        student.getLastName() != null ? student.getLastName() : "",
                        student.getEmail() != null ? student.getEmail() : "",
                        student.getPhone() != null ? student.getPhone() : "",
                        student.getAddress() != null ? student.getAddress() : ""
                };
                csvWriter.writeNext(data);
            }

            csvWriter.flush();
            log.info("Successfully exported {} students to CSV", students.size());
            return new ByteArrayInputStream(out.toByteArray());

        } catch (IOException e) {
            log.error("Error exporting students to CSV", e);
            throw new InternalServerException("Error exporting students to CSV: " + e.getMessage());
        }
    }

    /**
     * Import students from CSV
     */
    @Transactional
    public ImportResult importStudentsFromCsv(MultipartFile file) {
        log.info("Importing students from CSV file: {}", file.getOriginalFilename());

        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        if (!file.getOriginalFilename().endsWith(".csv")) {
            throw new BadRequestException("File must be a CSV file");
        }

        ImportResult result = new ImportResult();
        List<String> errors = new ArrayList<>();

        try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
             CSVReader csvReader = new CSVReader(reader)) {

            List<String[]> records = csvReader.readAll();

            if (records.isEmpty()) {
                throw new BadRequestException("CSV file is empty");
            }

            // Skip header row
            boolean isFirstRow = true;

            for (int i = 0; i < records.size(); i++) {
                String[] record = records.get(i);

                // Skip header
                if (isFirstRow) {
                    isFirstRow = false;
                    continue;
                }

                try {
                    // Validate row has enough columns
                    if (record.length < 3) {
                        errors.add("Row " + (i + 1) + ": Insufficient columns");
                        result.incrementFailed();
                        continue;
                    }

                    String username = record[1].trim();
                    String levelStr = record[2].trim();

                    // Validate required fields
                    if (username.isEmpty()) {
                        errors.add("Row " + (i + 1) + ": Username is required");
                        result.incrementFailed();
                        continue;
                    }

                    if (levelStr.isEmpty()) {
                        errors.add("Row " + (i + 1) + ": Level is required");
                        result.incrementFailed();
                        continue;
                    }

                    // Check if student already exists
                    if (studentRepository.existsByUsername(username)) {
                        errors.add("Row " + (i + 1) + ": Username '" + username + "' already exists");
                        result.incrementFailed();
                        continue;
                    }

                    // Parse level
                    Level level;
                    try {
                        level = Level.valueOf(levelStr.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        errors.add("Row " + (i + 1) + ": Invalid level '" + levelStr + "'");
                        result.incrementFailed();
                        continue;
                    }

                    // Create student
                    Student student = Student.builder()
                            .username(username)
                            .level(level)
                            .firstName(record.length > 3 ? record[3].trim() : null)
                            .lastName(record.length > 4 ? record[4].trim() : null)
                            .email(record.length > 5 ? record[5].trim() : null)
                            .phone(record.length > 6 ? record[6].trim() : null)
                            .address(record.length > 7 ? record[7].trim() : null)
                            .build();

                    studentRepository.save(student);
                    result.incrementSuccess();

                } catch (Exception e) {
                    log.error("Error processing row {}", i + 1, e);
                    errors.add("Row " + (i + 1) + ": " + e.getMessage());
                    result.incrementFailed();
                }
            }

            result.setErrors(errors);
            log.info("Import completed. Success: {}, Failed: {}", result.getSuccessCount(), result.getFailedCount());

            return result;

        } catch (IOException | CsvException e) {
            log.error("Error reading CSV file", e);
            throw new BadRequestException("Error reading CSV file: " + e.getMessage());
        }
    }

    /**
     * Import result class
     */
    public static class ImportResult {
        private int successCount = 0;
        private int failedCount = 0;
        private List<String> errors = new ArrayList<>();

        public void incrementSuccess() {
            successCount++;
        }

        public void incrementFailed() {
            failedCount++;
        }

        public int getSuccessCount() {
            return successCount;
        }

        public int getFailedCount() {
            return failedCount;
        }

        public List<String> getErrors() {
            return errors;
        }

        public void setErrors(List<String> errors) {
            this.errors = errors;
        }
    }
}
