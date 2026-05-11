package com.lab1.dia1.controller;

import com.lab1.dia1.model.Libro;
import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/libros")
public class LibroController {
    private List<Libro> libros = new ArrayList<>();
    private Long idCounter = 1L;


    @GetMapping
    public List<Libro> getLibros() {
        return libros;
    }

    @PostMapping
    public Libro agregarLibro(@RequestBody Libro libro) {
        libro.setId(idCounter++);
        libros.add(libro);
        return libro;
    }

    @PutMapping("/{id}")
    public Libro actualizarLibro(@PathVariable Long id, @RequestBody Libro libroActualizado) {
        for (int i = 0; i < libros.size(); i++) {
            Libro libro = libros.get(i);
            if (libro.getId().equals(id)) {
                libroActualizado.setId(id);
                libros.set(i, libroActualizado);
                return libroActualizado;
            }
        }
        return null;
    }
    @DeleteMapping("/{id}")
    public void eliminarLibro(@PathVariable Long id) {
        libros.removeIf(libro -> libro.getId().equals(id));
    }

    
}
