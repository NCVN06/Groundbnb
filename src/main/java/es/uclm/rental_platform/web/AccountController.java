package es.uclm.rental_platform.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import es.uclm.rental_platform.domain.Propietario;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.service.AccountService;
import es.uclm.rental_platform.service.AccountType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

/**
 * Gestiona el registro de cuentas y el inicio y cierre de sesión.
 */
@Controller
public class AccountController {

    private static final String AUTHENTICATED_USER = "authenticatedUser";

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/login")
    public String loginForm(@RequestParam(required = false) Long returnPropertyId, Model model) {
        model.addAttribute("loginForm", new LoginForm());
        model.addAttribute("returnPropertyId", returnPropertyId);
        return "login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginForm") LoginForm loginForm,
            BindingResult bindingResult,
            @RequestParam(required = false) Long returnPropertyId,
            HttpServletRequest request, Model model) {
        model.addAttribute("returnPropertyId", returnPropertyId);
        if (bindingResult.hasErrors()) {
            return "login";
        }

        try {
            Usuario usuario = accountService.login(loginForm.getLogin(), loginForm.getPassword());
            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute(AUTHENTICATED_USER, usuario);
            if (usuario instanceof Propietario) {
                return "redirect:/properties/mine";
            }
            if (returnPropertyId != null) {
                return "redirect:/?focus=" + returnPropertyId + "#property-" + returnPropertyId;
            }
            return "redirect:/";
        } catch (IllegalArgumentException exception) {
            bindingResult.reject("invalid.credentials", exception.getMessage());
            return "login";
        }
    }

    @GetMapping("/register")
    public String registrationForm(@RequestParam(required = false) Long returnPropertyId, Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        model.addAttribute("returnPropertyId", returnPropertyId);
        addAccountTypes(model);
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
            BindingResult bindingResult,
            @RequestParam(required = false) Long returnPropertyId,
            Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("returnPropertyId", returnPropertyId);
        if (bindingResult.hasErrors()) {
            addAccountTypes(model);
            return "register";
        }

        try {
            accountService.createAccount(form.getAccountType(), form.getLogin(), form.getPassword(),
                    form.getNombre(), form.getApellidos(), form.getDireccion());
        } catch (IllegalArgumentException exception) {
            bindingResult.reject("registration.error", exception.getMessage());
            addAccountTypes(model);
            return "register";
        }

        redirectAttributes.addAttribute("registered", true);
        if (returnPropertyId != null) {
            redirectAttributes.addAttribute("returnPropertyId", returnPropertyId);
        }
        return "redirect:/login";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/";
    }

    private void addAccountTypes(Model model) {
        model.addAttribute("accountTypes", List.of(AccountType.INQUILINO, AccountType.PROPIETARIO));
    }
}
