package com.talentboard.service;

/**
 * Servicio que contiene la lógica de negocio para ApplicationService.
 * Valida datos, consulta repositorios y transforma entidades en respuestas.
 */

import com.talentboard.dto.application.ApplicationRequest;
import com.talentboard.dto.application.ApplicationResponse;
import com.talentboard.entity.Application;
import com.talentboard.entity.User;
import com.talentboard.entity.Vacancy;
import com.talentboard.enums.ApplicationStatus;
import com.talentboard.enums.VacancyStatus;
import com.talentboard.exception.BusinessException;
import com.talentboard.exception.ResourceNotFoundException;
import com.talentboard.repository.ApplicationRepository;
import com.talentboard.repository.UserRepository;
import com.talentboard.repository.VacancyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
@Service
@RequiredArgsConstructor
public class ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final VacancyRepository vacancyRepository;
    private final UserRepository userRepository;

    /**
     * Método que apply.
     */
    public ApplicationResponse apply(ApplicationRequest request, Long candidateId) {
        User candidate = userRepository.findById(candidateId)
            .orElseThrow(() -> new ResourceNotFoundException("Candidate not found"));
        Vacancy vacancy = vacancyRepository.findById(request.vacancyId())
            .orElseThrow(() -> new ResourceNotFoundException("Vacancy not found"));

        if (vacancy.getStatus() != VacancyStatus.OPEN) {
            throw new BusinessException("Vacancy is not open for applications");
        }
        if (applicationRepository.existsByCandidateIdAndVacancyId(candidateId, request.vacancyId())) {
            throw new BusinessException("You have already applied to this vacancy");
        }

        Application application = Application.builder()
            .candidate(candidate)
            .vacancy(vacancy)
            .appliedAt(LocalDate.now())
            .status(ApplicationStatus.PENDING)
            .build();

        return toResponse(applicationRepository.save(application));
    }

    /**
     * Método que findByCandidate.
     */
    public List<ApplicationResponse> findByCandidate(Long candidateId) {
        return applicationRepository.findByCandidateId(candidateId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    /**
     * Método que findByVacancy.
     */
    public List<ApplicationResponse> findByVacancy(Long vacancyId) {
        return applicationRepository.findByVacancyId(vacancyId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    /**
     * Método que updateStatus.
     */
    public ApplicationResponse updateStatus(Long id, ApplicationStatus status) {
        Application application = applicationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        application.setStatus(status);
        return toResponse(applicationRepository.save(application));
    }

    /**
     * Método que toResponse.
     */
    private ApplicationResponse toResponse(Application a) {
        return new ApplicationResponse(
            a.getId(),
            a.getVacancy().getId(),
            a.getVacancy().getTitle(),
            a.getCandidate().getFullName(),
            a.getAppliedAt(),
            a.getStatus(),
            a.getObservations()
        );
    }
}
