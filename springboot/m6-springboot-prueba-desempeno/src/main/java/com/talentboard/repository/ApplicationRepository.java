package com.talentboard.repository;

/**
 * Repositorio JPA para la entidad ApplicationRepository.
 * Define operaciones de acceso a datos en la base de datos.
 */

import com.talentboard.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByCandidateIdAndVacancyId(Long candidateId, Long vacancyId);
    List<Application> findByCandidateId(Long candidateId);
    List<Application> findByVacancyId(Long vacancyId);
}
