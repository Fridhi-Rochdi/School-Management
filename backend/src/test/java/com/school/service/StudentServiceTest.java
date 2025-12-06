package com.school.service;

import com.school.dto.StudentCreateDto;
import com.school.dto.StudentResponseDto;
import com.school.dto.StudentUpdateDto;
import com.school.entity.Level;
import com.school.entity.Student;
import com.school.exception.ConflictException;
import com.school.exception.NotFoundException;
import com.school.mapper.StudentMapper;
import com.school.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for StudentService
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Student Service Tests")
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private StudentMapper studentMapper;

    @InjectMocks
    private StudentService studentService;

    private Student student;
    private StudentCreateDto createDto;
    private StudentUpdateDto updateDto;
    private StudentResponseDto responseDto;

    @BeforeEach
    void setUp() {
        student = Student.builder()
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
    }

    @Test
    @DisplayName("Should get all students with pagination")
    void testGetAllStudents_Success() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<Student> students = Arrays.asList(student);
        Page<Student> studentPage = new PageImpl<>(students, pageable, students.size());

        when(studentRepository.findAll(pageable)).thenReturn(studentPage);
        when(studentMapper.toResponseDto(any(Student.class))).thenReturn(responseDto);

        // Act
        Page<StudentResponseDto> result = studentService.getAllStudents(pageable);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);

        verify(studentRepository, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("Should get student by ID successfully")
    void testGetStudentById_Success() {
        // Arrange
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentMapper.toResponseDto(student)).thenReturn(responseDto);

        // Act
        StudentResponseDto result = studentService.getStudentById(1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("john.doe");

        verify(studentRepository, times(1)).findById(1L);
        verify(studentMapper, times(1)).toResponseDto(student);
    }

    @Test
    @DisplayName("Should throw NotFoundException when student not found by ID")
    void testGetStudentById_NotFound() {
        // Arrange
        when(studentRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> studentService.getStudentById(999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Student not found with ID: 999");

        verify(studentRepository, times(1)).findById(999L);
        verify(studentMapper, never()).toResponseDto(any());
    }

    @Test
    @DisplayName("Should create student successfully")
    void testCreateStudent_Success() {
        // Arrange
        when(studentRepository.existsByUsername(createDto.getUsername())).thenReturn(false);
        when(studentMapper.toEntity(createDto)).thenReturn(student);
        when(studentRepository.save(student)).thenReturn(student);
        when(studentMapper.toResponseDto(student)).thenReturn(responseDto);

        // Act
        StudentResponseDto result = studentService.createStudent(createDto);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("john.doe");

        verify(studentRepository, times(1)).existsByUsername(createDto.getUsername());
        verify(studentMapper, times(1)).toEntity(createDto);
        verify(studentRepository, times(1)).save(student);
    }

    @Test
    @DisplayName("Should throw ConflictException when creating student with existing username")
    void testCreateStudent_UsernameExists() {
        // Arrange
        when(studentRepository.existsByUsername(createDto.getUsername())).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> studentService.createStudent(createDto))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Student with username 'john.doe' already exists");

        verify(studentRepository, times(1)).existsByUsername(createDto.getUsername());
        verify(studentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should update student successfully")
    void testUpdateStudent_Success() {
        // Arrange
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.existsByUsername(updateDto.getUsername())).thenReturn(false);
        when(studentRepository.save(student)).thenReturn(student);
        when(studentMapper.toResponseDto(student)).thenReturn(responseDto);

        // Act
        StudentResponseDto result = studentService.updateStudent(1L, updateDto);

        // Assert
        assertThat(result).isNotNull();

        verify(studentRepository, times(1)).findById(1L);
        verify(studentMapper, times(1)).updateEntityFromDto(updateDto, student);
        verify(studentRepository, times(1)).save(student);
    }

    @Test
    @DisplayName("Should throw NotFoundException when updating non-existent student")
    void testUpdateStudent_NotFound() {
        // Arrange
        when(studentRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> studentService.updateStudent(999L, updateDto))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Student not found with ID: 999");

        verify(studentRepository, times(1)).findById(999L);
        verify(studentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ConflictException when updating to existing username")
    void testUpdateStudent_UsernameConflict() {
        // Arrange
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.existsByUsername(updateDto.getUsername())).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> studentService.updateStudent(1L, updateDto))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists");

        verify(studentRepository, times(1)).findById(1L);
        verify(studentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should delete student successfully")
    void testDeleteStudent_Success() {
        // Arrange
        when(studentRepository.existsById(1L)).thenReturn(true);
        doNothing().when(studentRepository).deleteById(1L);

        // Act
        studentService.deleteStudent(1L);

        // Assert
        verify(studentRepository, times(1)).existsById(1L);
        verify(studentRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw NotFoundException when deleting non-existent student")
    void testDeleteStudent_NotFound() {
        // Arrange
        when(studentRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> studentService.deleteStudent(999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Student not found with ID: 999");

        verify(studentRepository, times(1)).existsById(999L);
        verify(studentRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Should search students by username or ID")
    void testSearchStudents_Success() {
        // Arrange
        String search = "john";
        Pageable pageable = PageRequest.of(0, 10);
        List<Student> students = Arrays.asList(student);
        Page<Student> studentPage = new PageImpl<>(students, pageable, students.size());

        when(studentRepository.searchStudents(search, pageable)).thenReturn(studentPage);
        when(studentMapper.toResponseDto(any(Student.class))).thenReturn(responseDto);

        // Act
        Page<StudentResponseDto> result = studentService.searchStudents(search, pageable);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);

        verify(studentRepository, times(1)).searchStudents(search, pageable);
    }

    @Test
    @DisplayName("Should filter students by level")
    void testFilterStudentsByLevel_Success() {
        // Arrange
        Level level = Level.HIGH_SCHOOL_10;
        Pageable pageable = PageRequest.of(0, 10);
        List<Student> students = Arrays.asList(student);
        Page<Student> studentPage = new PageImpl<>(students, pageable, students.size());

        when(studentRepository.findByLevel(level, pageable)).thenReturn(studentPage);
        when(studentMapper.toResponseDto(any(Student.class))).thenReturn(responseDto);

        // Act
        Page<StudentResponseDto> result = studentService.filterStudentsByLevel(level, pageable);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);

        verify(studentRepository, times(1)).findByLevel(level, pageable);
    }

    @Test
    @DisplayName("Should check if username exists")
    void testUsernameExists() {
        // Arrange
        when(studentRepository.existsByUsername("john.doe")).thenReturn(true);
        when(studentRepository.existsByUsername("unknown")).thenReturn(false);

        // Act & Assert
        assertThat(studentService.usernameExists("john.doe")).isTrue();
        assertThat(studentService.usernameExists("unknown")).isFalse();

        verify(studentRepository, times(2)).existsByUsername(anyString());
    }

    @Test
    @DisplayName("Should get all students for export")
    void testGetAllStudentsForExport() {
        // Arrange
        List<Student> students = Arrays.asList(student);
        when(studentRepository.findAll()).thenReturn(students);
        when(studentMapper.toResponseDto(any(Student.class))).thenReturn(responseDto);

        // Act
        List<StudentResponseDto> result = studentService.getAllStudentsForExport();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);

        verify(studentRepository, times(1)).findAll();
    }
}
