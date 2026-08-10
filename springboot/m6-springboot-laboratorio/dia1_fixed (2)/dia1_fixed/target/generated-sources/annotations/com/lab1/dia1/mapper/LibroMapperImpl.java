package com.lab1.dia1.mapper;

import com.lab1.dia1.dto.LibroCreateDTO;
import com.lab1.dia1.dto.LibroResponseDTO;
import com.lab1.dia1.dto.LibroUpdateDTO;
import com.lab1.dia1.model.Editorial;
import com.lab1.dia1.model.Libro;
import java.time.LocalDate;
import java.util.Set;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-01T08:38:53-0500",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.11 (Ubuntu)"
)
@Component
public class LibroMapperImpl implements LibroMapper {

    @Override
    public LibroResponseDTO toResponseDTO(Libro libro) {
        if ( libro == null ) {
            return null;
        }

        String nombreEditorial = null;
        Set<String> generos = null;
        Long id = null;
        String titulo = null;
        String autor = null;
        String isbn = null;
        LocalDate fechaPublicacion = null;
        Double precio = null;

        nombreEditorial = libroEditorialNombre( libro );
        generos = mapGenerosToNombres( libro.getGeneros() );
        id = libro.getId();
        titulo = libro.getTitulo();
        autor = libro.getAutor();
        isbn = libro.getIsbn();
        fechaPublicacion = libro.getFechaPublicacion();
        precio = libro.getPrecio();

        LibroResponseDTO libroResponseDTO = new LibroResponseDTO( id, titulo, autor, isbn, fechaPublicacion, precio, nombreEditorial, generos );

        return libroResponseDTO;
    }

    @Override
    public Libro toEntity(LibroCreateDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Libro libro = new Libro();

        libro.setTitulo( dto.titulo() );
        libro.setAutor( dto.autor() );
        libro.setIsbn( dto.isbn() );
        libro.setFechaPublicacion( dto.fechaPublicacion() );
        libro.setPrecio( dto.precio() );

        libro.setDisponible( true );

        return libro;
    }

    @Override
    public void updateEntityFromDto(LibroUpdateDTO dto, Libro libro) {
        if ( dto == null ) {
            return;
        }

        if ( dto.titulo() != null ) {
            libro.setTitulo( dto.titulo() );
        }
        if ( dto.autor() != null ) {
            libro.setAutor( dto.autor() );
        }
        if ( dto.isbn() != null ) {
            libro.setIsbn( dto.isbn() );
        }
        if ( dto.fechaPublicacion() != null ) {
            libro.setFechaPublicacion( dto.fechaPublicacion() );
        }
        if ( dto.precio() != null ) {
            libro.setPrecio( dto.precio() );
        }
    }

    private String libroEditorialNombre(Libro libro) {
        if ( libro == null ) {
            return null;
        }
        Editorial editorial = libro.getEditorial();
        if ( editorial == null ) {
            return null;
        }
        String nombre = editorial.getNombre();
        if ( nombre == null ) {
            return null;
        }
        return nombre;
    }
}
