package com.school.repository;

import com.school.entity.Student;
import com.school.entity.Level;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Student entity
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    /**
     * Find student by username
     */
    Optional<Student> findByUsername(String username);

    /**
     * Check if username exists
     */
    boolean existsByUsername(String username);

    /**
     * Find students by level with pagination
     */
    Page<Student> findByLevel(Level level, Pageable pageable);

    /**
     * Search students by username or ID with pagination
     */
    @Query("SELECT s FROM Student s WHERE " +
           "LOWER(s.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "CAST(s.id AS string) LIKE CONCAT('%', :search, '%')")
    Page<Student> searchStudents(@Param("search") String search, Pageable pageable);

    /**
     * Search students by username or ID and filter by level
     */
    @Query("SELECT s FROM Student s WHERE " +
           "(LOWER(s.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "CAST(s.id AS string) LIKE CONCAT('%', :search, '%')) AND " +
           "s.level = :level")
    Page<Student> searchStudentsByLevel(
            @Param("search") String search,
            @Param("level") Level level,
            Pageable pageable
    );
}
