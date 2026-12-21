package es.uclm.rental_platform.web;

import java.math.BigDecimal;

import es.uclm.rental_platform.domain.PropertyType;

/**
 * Criterios de búsqueda del catálogo recibidos en la página principal.
 *
 * <p>Agrupa el texto libre y los filtros avanzados, y concentra las reglas que
 * deciden si se ha enviado una búsqueda y si el rango de precios es válido.
 *
 * @param query texto libre; {@code null} si no se ha enviado el buscador
 * @param minPrice precio mínimo por noche, opcional
 * @param maxPrice precio máximo por noche, opcional
 * @param type tipo de alojamiento, opcional
 * @param amenities comodidades buscadas, opcional
 */
public record PropertySearchFilters(String query, BigDecimal minPrice, BigDecimal maxPrice,
        PropertyType type, String amenities) {

    /** @return el texto buscado, o una cadena vacía si no se ha enviado */
    public String searchText() {
        if (query == null) {
            return "";
        }
        return query;
    }

    /** @return {@code true} si hay texto de búsqueda no vacío */
    public boolean hasQuery() {
        return !searchText().isBlank();
    }

    /** @return {@code true} si se ha indicado alguna comodidad */
    public boolean hasAmenities() {
        return amenities != null && !amenities.isBlank();
    }

    /** @return {@code true} si se ha aplicado algún filtro avanzado */
    public boolean hasAdvancedFilters() {
        return minPrice != null || maxPrice != null || type != null || hasAmenities();
    }

    /** @return {@code true} si el usuario ha enviado el buscador o algún filtro */
    public boolean isSubmitted() {
        return query != null || hasAdvancedFilters();
    }

    /** @return {@code true} si se ha enviado una búsqueda sin texto ni filtros */
    public boolean isEmptySubmission() {
        return isSubmitted() && !hasQuery() && !hasAdvancedFilters();
    }

    /** @return {@code true} si algún precio es negativo o el máximo es menor que el mínimo */
    public boolean hasInvalidPriceRange() {
        return isNegative(minPrice) || isNegative(maxPrice) || isInverted();
    }

    private static boolean isNegative(BigDecimal value) {
        return value != null && value.signum() < 0;
    }

    private boolean isInverted() {
        return minPrice != null && maxPrice != null && maxPrice.compareTo(minPrice) < 0;
    }
}
