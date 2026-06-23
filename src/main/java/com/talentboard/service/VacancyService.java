package com.talentboard.service;

/**
 * Servicio que contiene la lógica de negocio para VacancyService.
 * Valida datos, consulta repositorios y transforma entidades en respuestas.
 */


import com.talentboard.dto.vacancy.VacancyRequest;
import com.talentboard.dto.vacancy.VacancyResponse;
import com.talentboard.entity.User;
import com.talentboard.entity.Vacancy;
import com.talentboard.enums.VacancyStatus;
import com.talentboard.exception.BusinessException;
import com.talentboard.exception.ResourceNotFoundException;
import com.talentboard.repository.UserRepository;
import com.talentboard.repository.VacancyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VacancyService {

    private final VacancyRepository vacancyRepository;
    private final UserRepository userRepository;

    /**
     * Método que create.
     */
    public VacancyResponse create(VacancyRequest request, Long recruiterId) {
        User recruiter = userRepository.findById(recruiterId)
            .orElseThrow(() -> new ResourceNotFoundException("Recruiter not found"));

        Vacancy vacancy = Vacancy.builder()
            .recruiter(recruiter)
            .title(request.title())
            .description(request.description())
            .area(request.area())
            .workMode(request.workMode())
            .salaryMin(request.salaryMin())
            .salaryMax(request.salaryMax())
            .publishedAt(LocalDate.now())
            .status(VacancyStatus.OPEN)
            .build();

        return toResponse(vacancyRepository.save(vacancy));
    }

    /**
     * Método que findById.
     */
    public VacancyResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    /**
     * Método que findAll.
     */
    public List<VacancyResponse> findAll() {
        return vacancyRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    /**
     * Método que update.
     */
    public VacancyResponse update(Long id, VacancyRequest request, Long recruiterId) {
        Vacancy vacancy = getOrThrow(id);

        if (!vacancy.getRecruiter().getId().equals(recruiterId)) {
            throw new BusinessException("You are not the owner of this vacancy");
        }

        vacancy.setTitle(request.title());
        vacancy.setDescription(request.description());
        vacancy.setArea(request.area());
        vacancy.setWorkMode(request.workMode());
        vacancy.setSalaryMin(request.salaryMin());
        vacancy.setSalaryMax(request.salaryMax());

        return toResponse(vacancyRepository.save(vacancy));
    }

    /**
     * Método que changeStatus.
     */
    public VacancyResponse changeStatus(Long id, VacancyStatus newStatus, Long recruiterId) {
        Vacancy vacancy = getOrThrow(id);

        if (!vacancy.getRecruiter().getId().equals(recruiterId)) {
            throw new BusinessException("You are not the owner of this vacancy");
        }

        vacancy.setStatus(newStatus);
        return toResponse(vacancyRepository.save(vacancy));
    }

    /**
     * Método que getOrThrow.
     */
    private Vacancy getOrThrow(Long id) {
        return vacancyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Vacancy not found with id: " + id));
    }

    /**
     * Método que toResponse.
     */
    private VacancyResponse toResponse(Vacancy v) {
        return new VacancyResponse(
            v.getId(),
            v.getTitle(),
            v.getDescription(),
            v.getArea(),
            v.getWorkMode(),
            v.getSalaryMin(),
            v.getSalaryMax(),
            v.getPublishedAt(),
            v.getStatus(),
            v.getRecruiter().getFullName()
        );
    }
}
