package com.lab1.dia1.controller;

import com.lab1.dia1.dto.LibroCreateDTO;
import com.lab1.dia1.dto.LibroResponseDTO;
import com.lab1.dia1.dto.LibroUpdateDTO;
import com.lab1.dia1.service.LibroService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {

    // El controlador solo recibe JSON, llama al service y devuelve DTOs.
    // No trabaja directamente con la entidad Libro.
    private final LibroService libroService;

    @GetMapping
    public ResponseEntity<Slice<LibroResponseDTO>> listar(Pageable pageable) {
        // Pageable llega desde parametros como ?page=0&size=10.
        return ResponseEntity.ok(libroService.getAllLibros(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LibroResponseDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(libroService.getLibroById(id));
    }

    @PostMapping
    public ResponseEntity<LibroResponseDTO> agregarLibro(@RequestBody LibroCreateDTO libroDTO) {
        // El cliente envia IDs de editorial/generos, no objetos completos.
        return ResponseEntity.status(HttpStatus.CREATED).body(libroService.crearLibro(libroDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LibroResponseDTO> actualizarLibro(
            @PathVariable Long id,
            @RequestBody LibroUpdateDTO libroDTO
    ) {
        return ResponseEntity.ok(libroService.actualizarLibro(id, libroDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarLibro(@PathVariable Long id) {
        libroService.descatalogarLibro(id);
        return ResponseEntity.ok("Libro descatalogado correctamente");
    }
}
