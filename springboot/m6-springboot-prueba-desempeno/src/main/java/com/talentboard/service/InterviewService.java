package com.talentboard.service;

/**
 * Servicio que contiene la lógica de negocio para InterviewService.
 * Valida datos, consulta repositorios y transforma entidades en respuestas.
 */

import com.talentboard.dto.interview.InterviewRequest;
import com.talentboard.dto.interview.InterviewResponse;
import com.talentboard.entity.Application;
import com.talentboard.entity.Interview;
import com.talentboard.entity.User;
import com.talentboard.enums.ApplicationStatus;
import com.talentboard.enums.InterviewResult;
import com.talentboard.exception.BusinessException;
import com.talentboard.exception.ResourceNotFoundException;
import com.talentboard.repository.ApplicationRepository;
import com.talentboard.repository.InterviewRepository;
import com.talentboard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
@Service
@RequiredArgsConstructor
public class InterviewService {
    private final InterviewRepository interviewRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    @Transactional
    /**
     * Método que schedule.
     */
    public InterviewResponse schedule(InterviewRequest request) {
        Application application = applicationRepository.findById(request.applicationId())
            .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        User interviewer = userRepository.findById(request.interviewerId())
            .orElseThrow(() -> new ResourceNotFoundException("Interviewer not found"));

        if (request.scheduledDate().isBefore(LocalDate.now())) {
            throw new BusinessException("Interview date cannot be in the past");
        }

        Interview interview = Interview.builder()
            .application(application)
            .interviewer(interviewer)
            .scheduledDate(request.scheduledDate())
            .scheduledTime(request.scheduledTime())
            .interviewType(request.interviewType())
            .result(InterviewResult.PENDING)
            .observations(request.observations())
            .build();

        application.setStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
        applicationRepository.save(application);

        return toResponse(interviewRepository.save(interview));
    }

    /**
     * Método que findByApplication.
     */
    public List<InterviewResponse> findByApplication(Long applicationId) {
        return interviewRepository.findByApplicationId(applicationId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    /**
     * Método que findAll.
     */
    public List<InterviewResponse> findAll() {
        return interviewRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    /**
     * Método que updateResult.
     */
    public InterviewResponse updateResult(Long id, InterviewResult result, String observations) {
        Interview interview = interviewRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Interview not found"));

        interview.setResult(result);
        if (observations != null) {
            interview.setObservations(observations);
        }

        Application application = interview.getApplication();
        if (result == InterviewResult.PASSED) {
            application.setStatus(ApplicationStatus.INTERVIEWED);
        } else if (result == InterviewResult.FAILED) {
            application.setStatus(ApplicationStatus.REJECTED);
        }
        applicationRepository.save(application);

        return toResponse(interviewRepository.save(interview));
    }

    /**
     * Método que toResponse.
     */
    private InterviewResponse toResponse(Interview i) {
        return new InterviewResponse(
            i.getId(),
            i.getApplication().getId(),
            i.getApplication().getCandidate().getFullName(),
            i.getInterviewer().getFullName(),
            i.getScheduledDate(),
            i.getScheduledTime(),
            i.getInterviewType(),
            i.getResult(),
            i.getObservations()
        );
    }
}
