package es.uclm.rental_platform.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import es.uclm.rental_platform.service.CreatePropertyCommand;
import es.uclm.rental_platform.service.PropertyService;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Transient;

/**
 * Usuario que puede registrar propiedades en la plataforma.
 */
@Entity
@DiscriminatorValue("PROPIETARIO")
public class Propietario extends Usuario {

    @Transient
    private final List<Long> propiedades = new ArrayList<>();

    @Transient
    private PropertyService propertyService;

    public Propietario() {
    }

    /**
     * Crea un propietario con acceso a la operación de registro de propiedades.
     *
     * @param propertyService servicio que registra las propiedades
     */
    public Propietario(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    /**
     * Registra una propiedad delegando en el servicio de propiedades.
     *
     * @param command datos necesarios para crear la propiedad
     * @return la propiedad guardada
     */
    public Property crearPropiedad(CreatePropertyCommand command) {
        if (propertyService == null) {
            throw new IllegalStateException("El propietario no tiene configurado el servicio de propiedades.");
        }
        Property propiedad = propertyService.createProperty(command);
        propiedades.add(propiedad.getId());
        return propiedad;
    }

    /**
     * Devuelve los identificadores de las propiedades creadas por este propietario.
     *
     * @return identificadores de las propiedades registradas
     */
    public List<Long> getPropiedades() {
        return Collections.unmodifiableList(propiedades);
    }
}
