package es.uclm.rental_platform.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.service.AccountService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

/**
 * Muestra y actualiza el perfil de la cuenta autenticada.
 */
@Controller
public class ProfileController {

    private final AccountService accountService;

    public ProfileController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/profile")
    public String profile(@RequestParam(defaultValue = "false") boolean updated,
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario authenticatedUser,
            Model model) {
        if (authenticatedUser == null) {
            return "redirect:/login";
        }

        model.addAttribute("updated", updated);
        return "profile";
    }

    @GetMapping("/profile/edit")
    public String editProfile(
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario authenticatedUser,
            Model model) {
        if (authenticatedUser == null) {
            return "redirect:/login";
        }

        model.addAttribute("profileForm", ProfileForm.from(authenticatedUser));
        return "profile-edit";
    }

    @PostMapping("/profile/edit")
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileForm profileForm,
            BindingResult bindingResult,
            @SessionAttribute(name = "authenticatedUser", required = false) Usuario authenticatedUser,
            HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (authenticatedUser == null) {
            return "redirect:/login";
        }
        if (bindingResult.hasErrors()) {
            return "profile-edit";
        }

        Usuario updatedUser = accountService.updateProfile(authenticatedUser.getId(),
                profileForm.getNombre(), profileForm.getApellidos(), profileForm.getDireccion());
        session.setAttribute("authenticatedUser", updatedUser);
        redirectAttributes.addAttribute("updated", true);
        return "redirect:/profile";
    }
}
