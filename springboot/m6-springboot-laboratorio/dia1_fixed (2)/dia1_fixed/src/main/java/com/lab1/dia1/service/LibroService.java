package com.lab1.dia1.service;

import com.lab1.dia1.dto.LibroCreateDTO;
import com.lab1.dia1.dto.LibroResponseDTO;
import com.lab1.dia1.dto.LibroUpdateDTO;
import com.lab1.dia1.mapper.LibroMapper;
import com.lab1.dia1.model.Editorial;
import com.lab1.dia1.model.Genero;
import com.lab1.dia1.model.Libro;
import com.lab1.dia1.repository.EditorialRepository;
import com.lab1.dia1.repository.GeneroRepository;
import com.lab1.dia1.repository.LibroRepository;

import java.util.HashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class LibroService {

    private final LibroRepository libroRepository;
    private final EditorialRepository editorialRepository;
    private final GeneroRepository generoRepository;
    private final LibroMapper libroMapper;

    @Transactional(readOnly = true)
    public Slice<LibroResponseDTO> getAllLibros(Pageable pageable) {
        // La API devuelve DTOs, no entidades JPA.
        Slice<Libro> libros = libroRepository.findBy(pageable);

        if (libros.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontraron libros en la base de datos."
            );
        }

        return libros.map(libroMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public Page<Libro> getAllLibrosParaVista(Pageable pageable) {
        // Metodo usado por Thymeleaf/admin, donde todavia se renderizan entidades.
        Page<Libro> libros = libroRepository.findAll(pageable);

        if (libros.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No se encontraron libros en la base de datos."
            );
        }

        return libros;
    }

    @Transactional(readOnly = true)
    public LibroResponseDTO getLibroById(Long id) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado con id: " + id));
        return libroMapper.toResponseDTO(libro);
    }

    @Transactional
    public LibroResponseDTO crearLibro(LibroCreateDTO libroDTO) {
        // MapStruct copia los campos simples: titulo, autor, isbn, fecha y precio.
        Libro libro = libroMapper.toEntity(libroDTO);

        // Las relaciones se resuelven aqui usando los IDs que llegaron en el DTO.
        libro.setEditorial(buscarEditorial(libroDTO.editorialId()));
        libro.setGeneros(buscarGeneros(libroDTO.generoIds()));

        return libroMapper.toResponseDTO(libroRepository.save(libro));
    }

    @Transactional
    public LibroResponseDTO actualizarLibro(Long id, LibroUpdateDTO libroDTO) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado con id: " + id));

        // Actualiza campos simples sin reemplazar con null los valores existentes.
        libroMapper.updateEntityFromDto(libroDTO, libro);

        // Las relaciones solo se cambian si el cliente envio nuevos IDs.
        if (libroDTO.editorialId() != null) {
            libro.setEditorial(buscarEditorial(libroDTO.editorialId()));
        }
        if (libroDTO.generoIds() != null) {
            libro.setGeneros(buscarGeneros(libroDTO.generoIds()));
        }

        return libroMapper.toResponseDTO(libroRepository.save(libro));
    }

    @Transactional
    public Libro guardarLibroParaVista(Libro libro) {
        // Metodo de apoyo para el controlador HTML, no para la API REST.
        return libroRepository.save(libro);
    }

    private Editorial buscarEditorial(Long editorialId) {
        // Convierte editorialId en una entidad Editorial real.
        return editorialRepository.findById(editorialId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Editorial no encontrada con id: " + editorialId
                ));
    }

    private Set<Genero> buscarGeneros(Set<Long> generoIds) {
        // Convierte los IDs de generos en entidades Genero reales.
        Set<Genero> generos = new HashSet<>();
        if (generoIds != null && !generoIds.isEmpty()) {
            generos = new HashSet<>(generoRepository.findAllById(generoIds));
            if (generos.size() != generoIds.size()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uno o más géneros no existen.");
            }
        }

        return generos;
    }

    @Transactional
    public void descatalogarLibro(Long id) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado con id: " + id));

        // Soft delete: no borra el registro, solo lo marca como no disponible.
        libro.softDelete();
        libroRepository.save(libro);
    }
}
