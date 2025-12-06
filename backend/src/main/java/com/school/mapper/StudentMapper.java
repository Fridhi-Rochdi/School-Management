package com.school.mapper;

import com.school.dto.StudentCreateDto;
import com.school.dto.StudentResponseDto;
import com.school.dto.StudentUpdateDto;
import com.school.entity.Student;
import org.mapstruct.*;

/**
 * MapStruct mapper for Student entity
 */
@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface StudentMapper {

    /**
     * Convert entity to response DTO
     */
    StudentResponseDto toResponseDto(Student student);

    /**
     * Convert create DTO to entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Student toEntity(StudentCreateDto dto);

    /**
     * Update entity from update DTO
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(StudentUpdateDto dto, @MappingTarget Student student);
}
