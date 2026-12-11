package com.openclassrooms.starterjwt.repository;

import com.openclassrooms.starterjwt.models.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Fournit les opérations de persistance JPA pour les enseignants identifiés par un {@link Long}.
 */
@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
}
