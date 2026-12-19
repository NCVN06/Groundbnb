package es.uclm.rental_platform.service;

import es.uclm.rental_platform.repository.PropertyRepository;

/**
 * Servicio base que comparte el acceso al repositorio de propiedades.
 */
public abstract class AbstractPropertyService {

    protected final PropertyRepository propertyRepository;

    protected AbstractPropertyService(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }
}
