package es.uclm.rental_platform.domain;

import java.util.List;

import es.uclm.rental_platform.service.PropertyService;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * Representa a un usuario y le permite iniciar búsquedas de propiedades.
 */
@Entity
@Table(name = "usuarios")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public class Usuario {

    /** Identificador del usuario generado por la base de datos. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Transient
    private PropertyService propertyService;

    /**
     * Crea una instancia vacía de la entidad para JPA o para un usuario temporal.
     */
    public Usuario() {
    }

    /**
     * Crea un usuario con acceso al servicio de propiedades.
     *
     * @param propertyService servicio utilizado para buscar propiedades
     */
    public Usuario(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    /**
     * Devuelve el identificador generado por la base de datos.
     *
     * @return el identificador, o {@code null} antes de persistir la entidad
     */
    public Long getId() {
        return id;
    }

    /**
     * Busca propiedades delegando la consulta en el servicio de propiedades.
     *
     * @param query texto que se buscará en las propiedades
     * @return propiedades que coinciden con la búsqueda
     */
    public List<Property> buscarPropiedades(String query) {
        if (propertyService == null) {
            throw new IllegalStateException("El usuario no tiene configurado el servicio de propiedades.");
        }
        return propertyService.searchProperties(query);
    }
}
