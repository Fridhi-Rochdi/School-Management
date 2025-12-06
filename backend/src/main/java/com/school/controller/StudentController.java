package com.school.controller;

import com.school.dto.StudentCreateDto;
import com.school.dto.StudentResponseDto;
import com.school.dto.StudentUpdateDto;
import com.school.entity.Level;
import com.school.service.CsvService;
import com.school.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Student controller
 * Handles all student-related endpoints
 */
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Tag(name = "Students", description = "Student management APIs - requires JWT authentication")
@SecurityRequirement(name = "bearerAuth")
public class StudentController {

    private final StudentService studentService;
    private final CsvService csvService;

    /**
     * Get all students with pagination
     */
    @GetMapping
    @Operation(
            summary = "Get all students",
            description = "Retrieve paginated list of all students with optional search and filtering"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Students retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized - missing or invalid JWT token",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            )
    })
    public ResponseEntity<Page<StudentResponseDto>> getAllStudents(
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size,
            
            @Parameter(description = "Sort field", example = "username")
            @RequestParam(defaultValue = "id") String sortBy,
            
            @Parameter(description = "Sort direction (asc/desc)", example = "asc")
            @RequestParam(defaultValue = "asc") String sortDir,
            
            @Parameter(description = "Search by username or ID")
            @RequestParam(required = false) String search,
            
            @Parameter(description = "Filter by level")
            @RequestParam(required = false) Level level
    ) {
        Sort sort = sortDir.equalsIgnoreCase("desc") 
                ? Sort.by(sortBy).descending() 
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StudentResponseDto> students;
        
        if (search != null && !search.isEmpty() && level != null) {
            students = studentService.searchAndFilterStudents(search, level, pageable);
        } else if (search != null && !search.isEmpty()) {
            students = studentService.searchStudents(search, pageable);
        } else if (level != null) {
            students = studentService.filterStudentsByLevel(level, pageable);
        } else {
            students = studentService.getAllStudents(pageable);
        }

        return ResponseEntity.ok(students);
    }

    /**
     * Get student by ID
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Get student by ID",
            description = "Retrieve a single student by their ID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Student found",
                    content = @Content(schema = @Schema(implementation = StudentResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized - missing or invalid JWT token",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            )
    })
    public ResponseEntity<StudentResponseDto> getStudentById(
            @Parameter(description = "Student ID", example = "1")
            @PathVariable Long id
    ) {
        StudentResponseDto student = studentService.getStudentById(id);
        return ResponseEntity.ok(student);
    }

    /**
     * Create new student
     */
    @PostMapping
    @Operation(
            summary = "Create new student",
            description = "Add a new student to the system"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Student created successfully",
                    content = @Content(schema = @Schema(implementation = StudentResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request - validation errors",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized - missing or invalid JWT token",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Username already exists",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            )
    })
    public ResponseEntity<StudentResponseDto> createStudent(
            @Valid @RequestBody StudentCreateDto dto
    ) {
        StudentResponseDto student = studentService.createStudent(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(student);
    }

    /**
     * Update existing student
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Update student",
            description = "Update an existing student's information"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Student updated successfully",
                    content = @Content(schema = @Schema(implementation = StudentResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request - validation errors",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized - missing or invalid JWT token",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Username already exists",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            )
    })
    public ResponseEntity<StudentResponseDto> updateStudent(
            @Parameter(description = "Student ID", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody StudentUpdateDto dto
    ) {
        StudentResponseDto student = studentService.updateStudent(id, dto);
        return ResponseEntity.ok(student);
    }

    /**
     * Delete student
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete student",
            description = "Remove a student from the system"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Student deleted successfully"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized - missing or invalid JWT token",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Student not found",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            )
    })
    public ResponseEntity<Map<String, String>> deleteStudent(
            @Parameter(description = "Student ID", example = "1")
            @PathVariable Long id
    ) {
        studentService.deleteStudent(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Student deleted successfully");
        return ResponseEntity.ok(response);
    }

    /**
     * Export students to CSV
     */
    @GetMapping("/export/csv")
    @Operation(
            summary = "Export students to CSV",
            description = "Download all students data as CSV file"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "CSV file generated successfully"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized - missing or invalid JWT token",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            )
    })
    public ResponseEntity<InputStreamResource> exportToCsv() {
        ByteArrayInputStream data = csvService.exportStudentsToCsv();
        
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=students.csv");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(new InputStreamResource(data));
    }

    /**
     * Import students from CSV
     */
    @PostMapping("/import/csv")
    @Operation(
            summary = "Import students from CSV",
            description = "Upload a CSV file to bulk import students"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "CSV file processed successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid file or format",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized - missing or invalid JWT token",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(schema = @Schema(implementation = com.school.dto.ErrorResponseDto.class))
            )
    })
    public ResponseEntity<Map<String, Object>> importFromCsv(
            @Parameter(description = "CSV file to import")
            @RequestParam("file") MultipartFile file
    ) {
        CsvService.ImportResult result = csvService.importStudentsFromCsv(file);
        
        Map<String, Object> response = new HashMap<>();
        response.put("successCount", result.getSuccessCount());
        response.put("failedCount", result.getFailedCount());
        response.put("errors", result.getErrors());
        response.put("message", "Import completed: " + result.getSuccessCount() + " success, " + result.getFailedCount() + " failed");

        return ResponseEntity.ok(response);
    }
}
