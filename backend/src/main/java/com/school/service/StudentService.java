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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Student service
 * Handles all student-related business logic
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;

    /**
     * Get all students with pagination
     */
    @Transactional(readOnly = true)
    public Page<StudentResponseDto> getAllStudents(Pageable pageable) {
        log.debug("Fetching all students with pagination: {}", pageable);
        return studentRepository.findAll(pageable)
                .map(studentMapper::toResponseDto);
    }

    /**
     * Get student by ID
     */
    @Transactional(readOnly = true)
    public StudentResponseDto getStudentById(Long id) {
        log.debug("Fetching student by ID: {}", id);
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found with ID: " + id));
        return studentMapper.toResponseDto(student);
    }

    /**
     * Create new student
     */
    @Transactional
    public StudentResponseDto createStudent(StudentCreateDto dto) {
        log.info("Creating new student with username: {}", dto.getUsername());

        // Check if username already exists
        if (studentRepository.existsByUsername(dto.getUsername())) {
            log.warn("Username already exists: {}", dto.getUsername());
            throw new ConflictException("Student with username '" + dto.getUsername() + "' already exists");
        }

        Student student = studentMapper.toEntity(dto);
        Student savedStudent = studentRepository.save(student);
        
        log.info("Student created successfully with ID: {}", savedStudent.getId());
        return studentMapper.toResponseDto(savedStudent);
    }

    /**
     * Update existing student
     */
    @Transactional
    public StudentResponseDto updateStudent(Long id, StudentUpdateDto dto) {
        log.info("Updating student with ID: {}", id);

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found with ID: " + id));

        // Check if username is being changed and if it already exists
        if (!student.getUsername().equals(dto.getUsername()) &&
                studentRepository.existsByUsername(dto.getUsername())) {
            log.warn("Username already exists: {}", dto.getUsername());
            throw new ConflictException("Student with username '" + dto.getUsername() + "' already exists");
        }

        studentMapper.updateEntityFromDto(dto, student);
        Student updatedStudent = studentRepository.save(student);
        
        log.info("Student updated successfully with ID: {}", updatedStudent.getId());
        return studentMapper.toResponseDto(updatedStudent);
    }

    /**
     * Delete student by ID
     */
    @Transactional
    public void deleteStudent(Long id) {
        log.info("Deleting student with ID: {}", id);

        if (!studentRepository.existsById(id)) {
            throw new NotFoundException("Student not found with ID: " + id);
        }

        studentRepository.deleteById(id);
        log.info("Student deleted successfully with ID: {}", id);
    }

    /**
     * Search students by username or ID
     */
    @Transactional(readOnly = true)
    public Page<StudentResponseDto> searchStudents(String search, Pageable pageable) {
        log.debug("Searching students with query: {}", search);
        return studentRepository.searchStudents(search, pageable)
                .map(studentMapper::toResponseDto);
    }

    /**
     * Filter students by level
     */
    @Transactional(readOnly = true)
    public Page<StudentResponseDto> filterStudentsByLevel(Level level, Pageable pageable) {
        log.debug("Filtering students by level: {}", level);
        return studentRepository.findByLevel(level, pageable)
                .map(studentMapper::toResponseDto);
    }

    /**
     * Search students by username/ID and filter by level
     */
    @Transactional(readOnly = true)
    public Page<StudentResponseDto> searchAndFilterStudents(String search, Level level, Pageable pageable) {
        log.debug("Searching students with query: {} and level: {}", search, level);
        return studentRepository.searchStudentsByLevel(search, level, pageable)
                .map(studentMapper::toResponseDto);
    }

    /**
     * Get all students (without pagination) for export
     */
    @Transactional(readOnly = true)
    public List<StudentResponseDto> getAllStudentsForExport() {
        log.debug("Fetching all students for export");
        return studentRepository.findAll().stream()
                .map(studentMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Check if username exists
     */
    @Transactional(readOnly = true)
    public boolean usernameExists(String username) {
        return studentRepository.existsByUsername(username);
    }
}
