package com.talentboard.entity;

/**
 * Entidad JPA que representa la tabla Vacancy en la base de datos.
 * Define campos, relaciones y mapeo de columnas.
 */


import com.talentboard.enums.VacancyStatus;
import com.talentboard.enums.WorkMode;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "vacancies")
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Vacancy {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "recruiter_id", nullable = false)
    private User recruiter;
    @Column(nullable = false) private String title;
    @Column(nullable = false, columnDefinition = "TEXT") private String description;
    @Column(nullable = false) private String area;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.NAMED_ENUM) @Column(name = "work_mode", nullable = false) private WorkMode workMode;
    @Column(name = "salary_min", precision = 12, scale = 2) private BigDecimal salaryMin;
    @Column(name = "salary_max", precision = 12, scale = 2) private BigDecimal salaryMax;
    @Column(name = "published_at") private LocalDate publishedAt;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.NAMED_ENUM) @Column(nullable = false) private VacancyStatus status;
    @CreatedDate @Column(name = "created_at", updatable = false) private LocalDateTime createdAt;
    @LastModifiedDate @Column(name = "updated_at") private LocalDateTime updatedAt;
    @OneToMany(mappedBy = "vacancy") private List<Application> applications;
}
