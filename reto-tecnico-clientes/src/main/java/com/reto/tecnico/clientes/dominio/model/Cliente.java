package com.reto.tecnico.clientes.dominio.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Entidad de dominio que representa un Cliente 
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("cliente")
public class Cliente implements Persistable<Long> {
    
    @Id
    private Long id;
    
    @NotBlank(message = "El nombre no puede estar vacío")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\\\s]+$", message = "El nombre solo puede contener letras")
    private String nombre;
    
    @NotBlank(message = "El apellido no puede estar vacío")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\\\s]+$", message = "El apellido solo puede contener letras")
    private String apellido;
    
    @NotNull(message = "El estado no puede ser nulo")
    private EstadoCliente estado;
    
    @NotNull(message = "La edad no puede ser nula")
    @Min(value = 1, message = "La edad debe ser mayor a 0")
    private Integer edad;
    
    @Override
    public boolean isNew() {
        return id == null;
    }
    
    @Override
    public Long getId() {
        return id;
    }
}

