package es.uclm.rental_platform.service;

import java.util.List;
import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.PropertyType;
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
        return searchByNormalizedQuery(normalize(query));
    }

    /** Busca propiedades aplicando solo los filtros que se hayan especificado. */
    @Transactional(readOnly = true)
    public List<Property> searchProperties(String query, BigDecimal minPrice, BigDecimal maxPrice,
            PropertyType type, String amenities) {
        String normalizedQuery = normalize(query);
        String normalizedAmenities = normalize(amenities);
        if (minPrice == null && maxPrice == null && type == null && normalizedAmenities == null) {
            return searchByNormalizedQuery(normalizedQuery);
        }
        return propertyRepository.searchWithFilters(normalizedQuery, minPrice, maxPrice, type, normalizedAmenities);
    }

    private List<Property> searchByNormalizedQuery(String query) {
        if (query == null) {
            return propertyRepository.findAll();
        }
        return propertyRepository.searchByText(query);
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        } else {
            return value.trim();
        }
    }
}
