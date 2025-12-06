package com.school.dto;

import com.school.entity.Level;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating a new student
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to create a new student")
public class StudentCreateDto {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 100, message = "Username must be between 3 and 100 characters")
    @Schema(description = "Unique username for the student", example = "john.doe")
    private String username;

    @NotNull(message = "Level is required")
    @Schema(description = "Academic level of the student", example = "HIGH_SCHOOL_10")
    private Level level;

    @Size(max = 100, message = "First name must not exceed 100 characters")
    @Schema(description = "Student's first name", example = "John")
    private String firstName;

    @Size(max = 100, message = "Last name must not exceed 100 characters")
    @Schema(description = "Student's last name", example = "Doe")
    private String lastName;

    @Email(message = "Email must be valid")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    @Schema(description = "Student's email address", example = "john.doe@example.com")
    private String email;

    @Size(max = 20, message = "Phone must not exceed 20 characters")
    @Schema(description = "Student's phone number", example = "+1234567890")
    private String phone;

    @Size(max = 500, message = "Address must not exceed 500 characters")
    @Schema(description = "Student's address", example = "123 Main Street, City")
    private String address;
}
