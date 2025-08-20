package it.vistafamiglia.vistafamilgia.student.mapper;

import it.vistafamiglia.vistafamilgia.student.dto.StudentProfileDto;
import it.vistafamiglia.vistafamilgia.student.entity.StudentProfile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StudentProfileMapper {
    @Mapping(target = "minor", expression = "java(entity.isMinor())")
    StudentProfileDto toDto(StudentProfile entity);
}

