package es.uclm.rental_platform.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import es.uclm.rental_platform.service.CreatePropertyCommand;
import es.uclm.rental_platform.service.PropertyCreationService;
import es.uclm.rental_platform.service.PropertySearchService;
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

    public Propietario() {
    }

    /**
     * Crea un propietario con acceso a la operación de registro de propiedades.
     *
     * @param propertyCreationService servicio que registra las propiedades
     */
    public Propietario(PropertyCreationService propertyCreationService) {
        super(propertyCreationService);
    }

    public Propietario(PropertyCreationService propertyCreationService, String login, String pass,
            String nombre, String apellidos, String direccion) {
        super(propertyCreationService);
        setLogin(login);
        setPass(pass);
        setNombre(nombre);
        setApellidos(apellidos);
        setDireccion(direccion);
    }

    public void setPropertyCreationService(PropertyCreationService propertyCreationService) {
        this.propertyCreationService = propertyCreationService;
    }

    /**
     * Crea un propietario con servicios separados para búsqueda y creación.
     */
    public Propietario(PropertySearchService propertySearchService,
            PropertyCreationService propertyCreationService) {
        super(propertySearchService, propertyCreationService);
    }

    @Override
    public List<Property> buscarPropiedades(String query) {
        throw new UnsupportedOperationException("Un propietario no puede buscar propiedades.");
    }

    /**
     * Registra una propiedad delegando en el servicio de propiedades.
     *
     * @param command datos necesarios para crear la propiedad
     * @return la propiedad guardada
     */
    public Property crearPropiedad(CreatePropertyCommand command) {
        if (propertyCreationService == null) {
            throw new IllegalStateException("El propietario no tiene configurado el servicio de propiedades.");
        }
        Property propiedad = propertyCreationService.createProperty(command);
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
