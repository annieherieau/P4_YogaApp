package com.openclassrooms.starterjwt.mapper;

import com.openclassrooms.starterjwt.dto.TeacherDto;
import com.openclassrooms.starterjwt.models.Teacher;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

/**
 * Définit les conversions MapStruct entre enseignants et objets de transfert
 * correspondants.
 */
@Component
@Mapper(componentModel = "spring")
public interface TeacherMapper extends EntityMapper<TeacherDto, Teacher> {
}
