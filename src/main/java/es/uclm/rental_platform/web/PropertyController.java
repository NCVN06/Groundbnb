package es.uclm.rental_platform.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import es.uclm.rental_platform.domain.Propietario;
import es.uclm.rental_platform.domain.Property;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.service.CreatePropertyCommand;
import es.uclm.rental_platform.service.PropertyListingService;
import jakarta.validation.Valid;

/**
 * Gestiona el listado de propiedades del propietario y el registro de propiedades.
 */
@Controller
public class PropertyController {

    private final PropertyListingService propertyListingService;

    public PropertyController(PropertyListingService propertyListingService) {
        this.propertyListingService = propertyListingService;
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
     * @param created indica si el registro anterior se completó correctamente
     * @param model modelo que se completa con el formulario y el estado del registro
     * @return nombre lógico de la vista de registro de propiedades
     */
    @GetMapping("/properties/new")
    public String newProperty(@RequestParam(defaultValue = "false") boolean created, Model model,
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario authenticatedUser) {
        requireOwner(authenticatedUser);
        model.addAttribute("propertyForm", new PropertyForm());
        model.addAttribute("created", created);
        return "property-form";
    }

    /**
     * Valida y procesa el envío del registro de una propiedad.
     *
     * @param propertyForm valores de la propiedad enviados en el formulario
     * @param bindingResult resultados de validación asociados a
     *        {@code propertyForm}
     * @param redirectAttributes atributos que se incluirán en la solicitud de
     *        redirección
     * @return la vista del formulario si falla la validación, o una redirección al
     *         formulario tras completar el registro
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

        CreatePropertyCommand command = CreatePropertyCommand.builder()
                .title(propertyForm.getTitle())
                .description(propertyForm.getDescription())
                .address(propertyForm.getAddress())
                .pricePerNight(propertyForm.getPricePerNight())
                .amenities(propertyForm.getAmenities())
                .type(propertyForm.getType())
                .instantBooking(propertyForm.getInstantBooking())
                .build();
        propietario.crearPropiedad(command);

        redirectAttributes.addAttribute("created", true);
        return "redirect:/properties/new";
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
