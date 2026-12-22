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
     * búsqueda por texto y filtros avanzados.
     *
     * @param query texto opcional para buscar propiedades
     * @param minPrice precio mínimo por noche, opcional
     * @param maxPrice precio máximo por noche, opcional
     * @param type tipo de alojamiento, opcional
     * @param amenities comodidades buscadas, opcional
     * @param authenticatedUser usuario de la sesión, o {@code null} si es anónimo
     * @param model modelo que se completa con las propiedades y los filtros
     * @return nombre lógico de la vista de la página principal, o la redirección
     *         a sus propiedades si el usuario es propietario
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

        PropertySearchFilters filters = new PropertySearchFilters(query, minPrice, maxPrice, type, amenities);
        boolean canSearchProperties = authenticatedUser == null || authenticatedUser instanceof Inquilino;
        List<Property> properties = findProperties(canSearchProperties, filters);

        addSearchAttributes(model, filters, properties, canSearchProperties);
        model.addAttribute("favoritePropertyIds", favoritePropertyIds(authenticatedUser));
        return "home";
    }

    private List<Property> findProperties(boolean canSearchProperties, PropertySearchFilters filters) {
        if (!canSearchProperties || filters.hasInvalidPriceRange() || filters.isEmptySubmission()) {
            return List.of();
        }
        return propertySearchService.searchProperties(filters.searchText(), filters.minPrice(),
                filters.maxPrice(), filters.type(), filters.amenities());
    }

    private void addSearchAttributes(Model model, PropertySearchFilters filters, List<Property> properties,
            boolean canSearchProperties) {
        model.addAttribute("properties", properties);
        model.addAttribute("query", filters.searchText());
        model.addAttribute("minPrice", filters.minPrice());
        model.addAttribute("maxPrice", filters.maxPrice());
        model.addAttribute("type", filters.type());
        model.addAttribute("amenities", filters.amenities());
        model.addAttribute("invalidPriceRange", filters.hasInvalidPriceRange());
        model.addAttribute("propertyTypes", PropertyType.values());
        model.addAttribute("searchSubmitted", filters.isSubmitted());
        model.addAttribute("hasAdvancedFilters", filters.hasAdvancedFilters());
        model.addAttribute("hasQuery", filters.hasQuery());
        model.addAttribute("canSearchProperties", canSearchProperties);
        model.addAttribute("canViewProperties", canSearchProperties);
    }

    private Set<Long> favoritePropertyIds(Usuario authenticatedUser) {
        if (authenticatedUser instanceof Inquilino inquilino && inquilino.getId() != null) {
            return wishlistService.listPropertyIds(inquilino.getId());
        }
        return Set.of();
    }
}
