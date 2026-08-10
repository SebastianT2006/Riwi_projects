package com.lab1.dia1.controller.ui;

import com.lab1.dia1.model.Editorial;
import com.lab1.dia1.model.Libro;
import com.lab1.dia1.service.LibroService;
import com.lab1.dia1.repository.EditorialRepository;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Slice;
@Controller
@RequestMapping("/admin/libros")
public class LibroUIController {

    @Autowired
    private LibroService libroService;

    @Autowired
    private EditorialRepository editorialRepository;
        @GetMapping
public String listarLibrosUI(
        Model model,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
) {

    Pageable pageable = PageRequest.of(page, size);

    Slice<Libro> librosSlice = libroService.getAllLibrosParaVista(pageable);

    model.addAttribute("libros", librosSlice.getContent());
    model.addAttribute("currentPage", page);
    model.addAttribute("hasNext", librosSlice.hasNext());
    model.addAttribute("hasPrevious", librosSlice.hasPrevious());
    model.addAttribute("tituloPantalla", "Catálogo de Libros - Dashboard");
    model.addAttribute("size", size);

    return "libros/lista";
}
@GetMapping("/nuevo")
public String mostrarFormularioCreacion(Model model) {

    model.addAttribute("libro", new Libro());

    model.addAttribute(
            "editoriales",
            editorialRepository.findAll()
    );

    model.addAttribute("tituloPantalla", "Registrar Nuevo Libro");

    return "libros/formulario";
}

@PostMapping("/guardar")
public String guardarLibro(
        @ModelAttribute("libro") Libro libro,
        @RequestParam Long editorialId,
        Model model) {

    int anioActual = LocalDate.now().getYear();

    if (libro.getFechaPublicacion().getYear() > anioActual) {

        model.addAttribute("errorAnio",
                "El año de publicación no puede ser mayor al año actual");

        model.addAttribute("editoriales",
                editorialRepository.findAll());

        return "libros/formulario";
    }

    Editorial editorial =
            editorialRepository.findById(editorialId).orElse(null);

    libro.setEditorial(editorial);

    libroService.guardarLibroParaVista(libro);

    return "redirect:/admin/libros";
}
}
