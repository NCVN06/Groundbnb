package es.uclm.rental_platform.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.repository.PropertyRepository;

/**
 * Proporciona operaciones de búsqueda de propiedades.
 */
@Service
public class PropertySearchService extends AbstractPropertyService {

    public PropertySearchService(PropertyRepository propertyRepository) {
        super(propertyRepository);
    }

    /**
     * Busca propiedades por texto en sus datos descriptivos y de ubicación.
     *
     * @param query texto libre que se buscará
     * @return propiedades que coinciden con la consulta
     */
    @Transactional(readOnly = true)
    public List<Property> searchProperties(String query) {
        if (query == null || query.isBlank()) {
            return propertyRepository.findAll();
        }

        String searchTerm = query.trim();
        return propertyRepository.searchByText(searchTerm);
    }
}
