package es.uclm.rental_platform.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import es.uclm.rental_platform.domain.PropertyType;
import es.uclm.rental_platform.web.PropertySearchFilters;

/**
 * Pruebas unitarias de las reglas de {@link PropertySearchFilters}.
 */
class PropertySearchFiltersTests {

    private static PropertySearchFilters prices(String min, String max) {
        return new PropertySearchFilters(null, toPrice(min), toPrice(max), null, null);
    }

    private static BigDecimal toPrice(String value) {
        if (value == null) {
            return null;
        }
        return new BigDecimal(value);
    }

    @Test
    void withoutParametersNothingIsSubmitted() {
        PropertySearchFilters filters = new PropertySearchFilters(null, null, null, null, null);

        assertThat(filters.isSubmitted()).isFalse();
        assertThat(filters.isEmptySubmission()).isFalse();
        assertThat(filters.searchText()).isEmpty();
        assertThat(filters.hasQuery()).isFalse();
        assertThat(filters.hasAdvancedFilters()).isFalse();
    }

    @Test
    void blankQueryWithoutFiltersIsAnEmptySubmission() {
        PropertySearchFilters filters = new PropertySearchFilters("  ", null, null, null, null);

        assertThat(filters.isSubmitted()).isTrue();
        assertThat(filters.hasQuery()).isFalse();
        assertThat(filters.isEmptySubmission()).isTrue();
    }

    @Test
    void queryWithTextIsNotAnEmptySubmission() {
        PropertySearchFilters filters = new PropertySearchFilters("Cuenca", null, null, null, null);

        assertThat(filters.hasQuery()).isTrue();
        assertThat(filters.isEmptySubmission()).isFalse();
    }

    @Test
    void blankAmenitiesDoNotCountAsFilter() {
        PropertySearchFilters filters = new PropertySearchFilters(null, null, null, null, " ");

        assertThat(filters.hasAmenities()).isFalse();
        assertThat(filters.hasAdvancedFilters()).isFalse();
        assertThat(filters.isSubmitted()).isFalse();
    }

    @Test
    void typeOrAmenitiesAloneAreAdvancedFilters() {
        assertThat(new PropertySearchFilters(null, null, null, PropertyType.ROOM, null).hasAdvancedFilters()).isTrue();
        assertThat(new PropertySearchFilters(null, null, null, null, "Wi-Fi").hasAdvancedFilters()).isTrue();
    }

    @Test
    void negativeOrInvertedPricesAreInvalid() {
        assertThat(prices("-1", null).hasInvalidPriceRange()).isTrue();
        assertThat(prices(null, "-1").hasInvalidPriceRange()).isTrue();
        assertThat(prices("100", "50").hasInvalidPriceRange()).isTrue();
    }

    @Test
    void equalOrSingleBoundPricesAreValid() {
        assertThat(prices("80", "80").hasInvalidPriceRange()).isFalse();
        assertThat(prices("80", null).hasInvalidPriceRange()).isFalse();
        assertThat(prices(null, "80").hasInvalidPriceRange()).isFalse();
        assertThat(prices(null, null).hasInvalidPriceRange()).isFalse();
    }
}
