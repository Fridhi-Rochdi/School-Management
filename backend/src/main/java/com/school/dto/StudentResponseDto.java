package com.school.dto;

import com.school.entity.Level;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * DTO for student response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Student information response")
public class StudentResponseDto {

    @Schema(description = "Student ID", example = "1")
    private Long id;

    @Schema(description = "Student username", example = "john.doe")
    private String username;

    @Schema(description = "Academic level", example = "HIGH_SCHOOL_10")
    private Level level;

    @Schema(description = "First name", example = "John")
    private String firstName;

    @Schema(description = "Last name", example = "Doe")
    private String lastName;

    @Schema(description = "Email address", example = "john.doe@example.com")
    private String email;

    @Schema(description = "Phone number", example = "+1234567890")
    private String phone;

    @Schema(description = "Address", example = "123 Main Street")
    private String address;

    @Schema(description = "Creation timestamp")
    private Date createdAt;

    @Schema(description = "Last update timestamp")
    private Date updatedAt;
}
