package com.openclassrooms.starterjwt.repository;

import com.openclassrooms.starterjwt.models.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Fournit les opérations de persistance JPA pour les séances identifiées par un {@link Long}. */
@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {
}
