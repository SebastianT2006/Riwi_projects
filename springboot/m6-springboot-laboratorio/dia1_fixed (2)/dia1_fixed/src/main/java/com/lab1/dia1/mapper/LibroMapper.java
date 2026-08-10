package com.lab1.dia1.mapper;

import com.lab1.dia1.dto.LibroCreateDTO;
import com.lab1.dia1.dto.LibroResponseDTO;
import com.lab1.dia1.dto.LibroUpdateDTO;
import com.lab1.dia1.model.Genero;
import com.lab1.dia1.model.Libro;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface LibroMapper {

    // Convierte la entidad a DTO de respuesta y evita exponer Editorial completa.
    @Mapping(source = "editorial.nombre",target = "nombreEditorial")
    @Mapping(source = "generos",target = "generos", qualifiedByName = "mapGenerosToNombres")
    LibroResponseDTO toResponseDTO(Libro libro);

    // Convierte Set<Genero> en Set<String> para mostrar solo los nombres.
    @Named("mapGenerosToNombres")
    default Set<String> mapGenerosToNombres(Set<Genero> generos) {
        if (generos == null) return null;
        return generos.stream().map(Genero::getNombre).collect(Collectors.toSet());
    }

    // Crea una entidad base desde el DTO; las relaciones se asignan en el service.
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "disponible", constant = "true")
    @Mapping(target = "editorial", ignore = true)
    @Mapping(target = "generos", ignore = true)
    Libro toEntity(LibroCreateDTO dto);

    // Actualiza solo los campos enviados; los null no pisan valores existentes.
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "disponible", ignore = true)
    @Mapping(target = "editorial", ignore = true)
    @Mapping(target = "generos", ignore = true)
    void updateEntityFromDto(LibroUpdateDTO dto, @MappingTarget Libro libro);

}
