package com.openclassrooms.starterjwt.mapper;

import com.openclassrooms.starterjwt.dto.SessionDto;
import com.openclassrooms.starterjwt.models.Session;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.services.TeacherService;
import com.openclassrooms.starterjwt.services.UserService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import java.util.stream.Collectors;

/** Convertit les séances entre leur représentation persistante et les données de l’API. */
@Component
@Mapper(componentModel = "spring", uses = {UserService.class}, imports = {Arrays.class, Collectors.class, Session.class, User.class, Collections.class, Optional.class})
public abstract class SessionMapper implements EntityMapper<SessionDto, Session> {

    /** Service qui résout l’identifiant de l’enseignant lors de la conversion vers l’entité. */
    @Autowired
    TeacherService teacherService;
    /** Service qui résout les identifiants des participants lors de la conversion vers l’entité. */
    @Autowired
    UserService userService;

    /**
     * Convertit les données de l’API en séance. Un enseignant absent ou introuvable donne une
     * référence {@code null}. Une liste de participants absente devient vide et un identifiant
     * d’utilisateur introuvable donne une entrée {@code null}.
     *
     * @param sessionDto données de la séance, ou {@code null}
     * @return séance convertie, ou {@code null} si les données sont absentes
     */
    @Mappings({
            @Mapping(source = "description", target = "description"),
            @Mapping(target = "teacher", expression = "java(sessionDto.getTeacher_id() != null ? this.teacherService.findById(sessionDto.getTeacher_id()) : null)"),
            @Mapping(target = "users", expression = "java(Optional.ofNullable(sessionDto.getUsers()).orElseGet(Collections::emptyList).stream().map(user_id -> { User user = this.userService.findById(user_id); if (user != null) { return user; } return null; }).collect(Collectors.toList()))"),
    })
    public abstract Session toEntity(SessionDto sessionDto);


    /**
     * Convertit une séance en données d’API en remplaçant l’enseignant et les participants par
     * leurs identifiants. Une liste de participants absente devient vide.
     *
     * @param session séance à convertir, ou {@code null}
     * @return données de la séance, ou {@code null} si la séance est absente
     */
    @Mappings({
            @Mapping(source = "description", target = "description"),
            @Mapping(source = "session.teacher.id", target = "teacher_id"),
            @Mapping(target = "users", expression = "java(Optional.ofNullable(session.getUsers()).orElseGet(Collections::emptyList).stream().map(u -> u.getId()).collect(Collectors.toList()))"),
    })
    public abstract SessionDto toDto(Session session);
}
