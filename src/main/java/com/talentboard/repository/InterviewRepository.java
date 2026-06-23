package com.talentboard.repository;

/**
 * Repositorio JPA para la entidad InterviewRepository.
 * Define operaciones de acceso a datos en la base de datos.
 */

import com.talentboard.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByApplicationId(Long applicationId);
    List<Interview> findByInterviewerId(Long interviewerId);
}
