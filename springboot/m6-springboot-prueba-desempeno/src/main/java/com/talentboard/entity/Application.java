package com.talentboard.entity;

/**
 * Entidad JPA que representa la tabla Application en la base de datos.
 * Define campos, relaciones y mapeo de columnas.
 */


import com.talentboard.enums.ApplicationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "applications",
       uniqueConstraints = @UniqueConstraint(columnNames = {"candidate_id", "vacancy_id"}))
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Application {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "candidate_id", nullable = false)
    private User candidate;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "vacancy_id", nullable = false)
    private Vacancy vacancy;
    @Column(name = "applied_at") private LocalDate appliedAt;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.NAMED_ENUM) @Column(nullable = false) private ApplicationStatus status;
    @Column(columnDefinition = "TEXT") private String observations;
    @CreatedDate @Column(name = "created_at", updatable = false) private LocalDateTime createdAt;
    @LastModifiedDate @Column(name = "updated_at") private LocalDateTime updatedAt;
    @OneToMany(mappedBy = "application") private List<Interview> interviews;
}
