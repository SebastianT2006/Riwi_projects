package com.lab1.dia1.repository;

import com.lab1.dia1.model.Libro;
import com.lab1.dia1.dto.LibroResumenDTO;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.EntityGraph;
import java.util.Optional;


@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {
    List<Libro> findByTituloContaining(String titulo);
    List<Libro> findByAutorContaining(String autor);
     Slice<Libro> findBy(Pageable pageable);

    @Query("""
            SELECT new com.lab1.dia1.dto.LibroResumenDTO(
                l.id,
                l.titulo,
                l.fechaPublicacion,
                l.precio,
                l.editorial.nombre,
                l.editorial.pais
            )
            FROM Libro l
            JOIN l.editorial 
            ORDER BY l.fechaPublicacion DESC
            """)
            Slice<LibroResumenDTO> findAllLibroResumen(Pageable pageable);

            @EntityGraph(attributePaths = {"editorial", "generos"})
            Optional<Libro> findById(Long id);
            
             @EntityGraph(attributePaths = {"editorial", "generos"})
    @Query("SELECT l FROM Libro l ORDER BY l.fechaPublicacion DESC")
    List<Libro> findAllWithRelations();

    
}