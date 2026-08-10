package com.talentboard.repository;

/**
 * Repositorio JPA para la entidad VacancyRepository.
 * Define operaciones de acceso a datos en la base de datos.
 */

import com.talentboard.entity.Vacancy;
import com.talentboard.enums.VacancyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface VacancyRepository extends JpaRepository<Vacancy, Long> {
    List<Vacancy> findByStatus(VacancyStatus status);
    List<Vacancy> findByRecruiterId(Long recruiterId);
}
