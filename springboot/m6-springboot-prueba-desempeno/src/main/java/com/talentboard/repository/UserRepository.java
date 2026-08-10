package com.talentboard.repository;

/**
 * Repositorio JPA para la entidad UserRepository.
 * Define operaciones de acceso a datos en la base de datos.
 */

import com.talentboard.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
