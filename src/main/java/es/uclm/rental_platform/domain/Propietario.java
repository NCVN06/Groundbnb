package es.uclm.rental_platform.domain;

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
        return propertyService.createProperty(command);
    }
}
