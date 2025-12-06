package com.school.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.school.dto.StudentCreateDto;
import com.school.dto.StudentResponseDto;
import com.school.dto.StudentUpdateDto;
import com.school.entity.Level;
import com.school.service.CsvService;
import com.school.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for StudentController
 */
@WebMvcTest(StudentController.class)
@AutoConfigureMockMvc
@DisplayName("Student Controller Integration Tests")
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StudentService studentService;

    @MockBean
    private CsvService csvService;

    private StudentResponseDto responseDto;
    private StudentCreateDto createDto;
    private StudentUpdateDto updateDto;

    @BeforeEach
    void setUp() {
        responseDto = StudentResponseDto.builder()
                .id(1L)
                .username("john.doe")
                .level(Level.HIGH_SCHOOL_10)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("+1234567890")
                .address("123 Main St")
                .build();

        createDto = StudentCreateDto.builder()
                .username("john.doe")
                .level(Level.HIGH_SCHOOL_10)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("+1234567890")
                .address("123 Main St")
                .build();

        updateDto = StudentUpdateDto.builder()
                .username("john.doe.updated")
                .level(Level.HIGH_SCHOOL_11)
                .firstName("John")
                .lastName("Doe")
                .email("john.updated@example.com")
                .phone("+1234567890")
                .address("456 New St")
                .build();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should get all students with pagination")
    void testGetAllStudents() throws Exception {
        // Arrange
        Page<StudentResponseDto> page = new PageImpl<>(Arrays.asList(responseDto));
        when(studentService.getAllStudents(any())).thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/students")
                        .param("page", "0")
                        .param("size", "10")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].username").value("john.doe"));

        verify(studentService, times(1)).getAllStudents(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should get student by ID")
    void testGetStudentById() throws Exception {
        // Arrange
        when(studentService.getStudentById(1L)).thenReturn(responseDto);

        // Act & Assert
        mockMvc.perform(get("/api/students/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("john.doe"));

        verify(studentService, times(1)).getStudentById(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should create new student")
    void testCreateStudent() throws Exception {
        // Arrange
        when(studentService.createStudent(any(StudentCreateDto.class))).thenReturn(responseDto);

        // Act & Assert
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto))
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("john.doe"));

        verify(studentService, times(1)).createStudent(any(StudentCreateDto.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should update existing student")
    void testUpdateStudent() throws Exception {
        // Arrange
        when(studentService.updateStudent(anyLong(), any(StudentUpdateDto.class))).thenReturn(responseDto);

        // Act & Assert
        mockMvc.perform(put("/api/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(studentService, times(1)).updateStudent(anyLong(), any(StudentUpdateDto.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should delete student")
    void testDeleteStudent() throws Exception {
        // Arrange
        doNothing().when(studentService).deleteStudent(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/students/1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Student deleted successfully"));

        verify(studentService, times(1)).deleteStudent(1L);
    }

    @Test
    @DisplayName("Should return 401 when not authenticated")
    void testUnauthorizedAccess() throws Exception {
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should return validation error for invalid input")
    void testValidationError() throws Exception {
        // Arrange
        StudentCreateDto invalidDto = StudentCreateDto.builder()
                .username("ab") // Too short
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto))
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }
}
