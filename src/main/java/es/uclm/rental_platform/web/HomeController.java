package es.uclm.rental_platform.web;

import java.util.List;
import java.math.BigDecimal;
import java.util.Set;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import es.uclm.rental_platform.domain.Inquilino;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.Propietario;
import es.uclm.rental_platform.domain.PropertyType;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.service.PropertySearchService;
import es.uclm.rental_platform.service.WishlistService;

/**
 * Gestiona las solicitudes de la página principal de la aplicación.
 */
@Controller
public class HomeController {

    private final PropertySearchService propertySearchService;
    private final WishlistService wishlistService;

    public HomeController(PropertySearchService propertySearchService, WishlistService wishlistService) {
        this.propertySearchService = propertySearchService;
        this.wishlistService = wishlistService;
    }

    /**
     * Muestra el catálogo de propiedades y, si se indica, los resultados de una
     * búsqueda por texto.
     *
     * @param query texto opcional para buscar propiedades
     * @param model modelo que se completa con las propiedades y la consulta
     * @return nombre lógico de la vista de la página principal
     */
    @GetMapping("/")
    public String home(@RequestParam(required = false) String query,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) PropertyType type,
            @RequestParam(required = false) String amenities,
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario authenticatedUser,
            Model model) {
        if (authenticatedUser instanceof Propietario) {
            return "redirect:/properties/mine";
        }

        boolean searchSubmitted = query != null || minPrice != null || maxPrice != null || type != null
                || (amenities != null && !amenities.isBlank());
        boolean hasAdvancedFilters = minPrice != null || maxPrice != null || type != null
                || (amenities != null && !amenities.isBlank());
        boolean invalidPriceRange = (minPrice != null && minPrice.signum() < 0)
                || (maxPrice != null && maxPrice.signum() < 0)
                || (minPrice != null && maxPrice != null && maxPrice.compareTo(minPrice) < 0);
        String searchText = query == null ? "" : query;
        boolean hasQuery = !searchText.isBlank();
        boolean canSearchProperties = authenticatedUser == null || authenticatedUser instanceof Inquilino;

        List<Property> properties;
        if (!canSearchProperties || invalidPriceRange || (searchSubmitted && !hasQuery && !hasAdvancedFilters)) {
            properties = List.of();
        } else {
            properties = searchProperties(authenticatedUser, searchText, minPrice, maxPrice, type, amenities);
        }
        model.addAttribute("properties", properties);
        model.addAttribute("query", searchText);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("type", type);
        model.addAttribute("amenities", amenities);
        model.addAttribute("invalidPriceRange", invalidPriceRange);
        model.addAttribute("propertyTypes", PropertyType.values());
        model.addAttribute("searchSubmitted", searchSubmitted);
        model.addAttribute("hasAdvancedFilters", hasAdvancedFilters);
        model.addAttribute("hasQuery", hasQuery);
        model.addAttribute("canSearchProperties", canSearchProperties);
        model.addAttribute("canViewProperties", canSearchProperties);
        Set<Long> favoritePropertyIds;
        if (authenticatedUser instanceof Inquilino inquilino && inquilino.getId() != null) {
            favoritePropertyIds = wishlistService.listPropertyIds(inquilino.getId());
        } else {
            favoritePropertyIds = Set.of();
        }
        model.addAttribute("favoritePropertyIds", favoritePropertyIds);
        return "home";
    }

    private List<Property> searchProperties(Usuario usuario, String query, BigDecimal minPrice, BigDecimal maxPrice,
            PropertyType type, String amenities) {
        if (usuario == null) {
            return propertySearchService.searchProperties(query, minPrice, maxPrice, type, amenities);
        }
        if (usuario instanceof Inquilino inquilino) {
            return propertySearchService.searchProperties(query, minPrice, maxPrice, type, amenities);
        }
        return List.of();
    }
}
