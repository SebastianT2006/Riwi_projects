package com.lab1.dia1.model;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import org.hibernate.annotations.SQLRestriction;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;

@Entity
@Table(name="Libros")
@SQLRestriction("disponible = true")
public class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 100)
    private String autor;

    @Column(unique = true, length = 20)
    private String isbn;

    @Column(nullable = false)
    private LocalDate fechaPublicacion;

    private Double precio;

    @Column(nullable = false)
    private boolean disponible = true;

    // Relación Many-to-One con Editorial
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "editorial_id")
    @JsonIgnoreProperties({"libros"}) // Evita referencia circular al serializar
    private Editorial editorial;

    // Relación Many-to-Many con Genero
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "libros_generos",
        joinColumns = @JoinColumn(name = "libro_id"),
        inverseJoinColumns = @JoinColumn(name = "genero_id")
    )
       
    private Set<Genero> generos = new HashSet<>();

        public Libro() {
    }

      public Libro(Long id, String titulo, String autor, String isbn, LocalDate fechaPublicacion, double precio, Editorial editorial) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.fechaPublicacion = fechaPublicacion;
        this.precio = precio;
        this.editorial = editorial;
        this.disponible = true; // Por defecto, el libro está disponible
    }
    
    public void softDelete() {
        this.disponible = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public LocalDate getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(LocalDate fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    public Editorial getEditorial() {
    return editorial;
}

public void setEditorial(Editorial editorial) {
    this.editorial = editorial;
}

public Double getPrecio() {
    return precio;
}

public void setPrecio(Double precio) {
    this.precio = precio;
}

public boolean isDisponible() {
    return disponible;
}

public void setDisponible(boolean disponible) {
    this.disponible = disponible;
}

public Set<Genero> getGeneros() {
    return generos;
}

public void setGeneros(Set<Genero> generos) {
    this.generos = generos;
}
    
    
}
