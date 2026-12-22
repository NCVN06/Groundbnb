package es.uclm.rental_platform.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import es.uclm.rental_platform.domain.Propietario;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.PropertyDetails;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.service.PropertyListingService;
import es.uclm.rental_platform.service.PropertyImageStorageService;
import jakarta.validation.Valid;

/**
 * Gestiona el listado de propiedades del propietario y el registro de propiedades.
 */
@Controller
public class PropertyController {

    private final PropertyListingService propertyListingService;
    private final PropertyImageStorageService imageStorage;

    public PropertyController(PropertyListingService propertyListingService,
            PropertyImageStorageService imageStorage) {
        this.propertyListingService = propertyListingService;
        this.imageStorage = imageStorage;
    }

    @GetMapping("/properties/mine")
    public String ownerProperties(Model model,
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario authenticatedUser) {
        Propietario propietario = requireOwner(authenticatedUser);
        List<Property> properties = propertyListingService.listPropertiesOwnedBy(propietario);
        model.addAttribute("properties", properties);
        return "owner-properties";
    }

    /**
     * Muestra el formulario para registrar una propiedad.
     *
     * @param model modelo que se completa con el formulario
     * @return nombre lógico de la vista de registro de propiedades
     */
    @GetMapping("/properties/new")
    public String newProperty(Model model,
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario authenticatedUser) {
        requireOwner(authenticatedUser);
        model.addAttribute("propertyForm", new PropertyForm());
        return "property-form";
    }

    @GetMapping("/properties/confirmation")
    public String propertyConfirmation(Model model,
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario authenticatedUser) {
        requireOwner(authenticatedUser);
        if (!model.containsAttribute("propertyCreated")) {
            return "redirect:/properties/new";
        }
        return "property-created";
    }

    /**
     * Valida y procesa el envío del registro de una propiedad.
     *
     * @param propertyForm valores de la propiedad enviados en el formulario
     * @param bindingResult resultados de validación asociados a
     *        {@code propertyForm}
     * @param redirectAttributes atributos que se incluirán en la solicitud de
     *        redirección
     * @return la vista del formulario si falla la validación, o una redirección a
     *         la confirmación tras completar el registro
     * @throws org.springframework.dao.DataAccessException si no se puede persistir
     *         la propiedad
     */
    @PostMapping("/properties")
    public String createProperty(@Valid @ModelAttribute("propertyForm") PropertyForm propertyForm,
            BindingResult bindingResult, RedirectAttributes redirectAttributes,
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario authenticatedUser) {
        Propietario propietario = requireOwner(authenticatedUser);
        if (bindingResult.hasErrors()) {
            return "property-form";
        }

        List<String> imagePaths;
        try {
            imagePaths = imageStorage.store(propertyForm.getImages());
        } catch (IllegalArgumentException exception) {
            bindingResult.rejectValue("images", "property.images", exception.getMessage());
            return "property-form";
        }

        PropertyDetails details = PropertyDetails.builder()
                .title(propertyForm.getTitle())
                .description(propertyForm.getDescription())
                .address(propertyForm.getAddress())
                .pricePerNight(propertyForm.getPricePerNight())
                .amenities(propertyForm.getAmenities())
                .type(propertyForm.getType())
                .instantBooking(propertyForm.getInstantBooking())
                .imagePaths(imagePaths)
                .build();
        try {
            propietario.crearPropiedad(details);
        } catch (IllegalArgumentException exception) {
            imageStorage.delete(imagePaths);
            bindingResult.reject("property.creation", exception.getMessage());
            return "property-form";
        } catch (RuntimeException exception) {
            imageStorage.delete(imagePaths);
            throw exception;
        }

        redirectAttributes.addFlashAttribute("propertyCreated", true);
        return "redirect:/properties/confirmation";
    }

    private Propietario requireOwner(Usuario usuario) {
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (!(usuario instanceof Propietario propietario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return propietario;
    }
}
