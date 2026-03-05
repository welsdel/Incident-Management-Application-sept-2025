package com.example.projetjava.repository;

import com.example.projetjava.model.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository Spring Data JPA.
 * Hérite de JpaRepository → CRUD + Pagination automatiques.
 */
@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {}
