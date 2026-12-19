package es.uclm.rental_platform.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.uclm.rental_platform.domain.Inquilino;
import es.uclm.rental_platform.domain.Propietario;
import es.uclm.rental_platform.domain.Usuario;
import es.uclm.rental_platform.repository.UsuarioRepository;

/**
 * Registra cuentas y valida las credenciales de inicio de sesión.
 */
@Service
public class AccountService {

    private final UsuarioRepository usuarioRepository;
    private final PropertyCreationService propertyCreationService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AccountService(UsuarioRepository usuarioRepository,
            PropertyCreationService propertyCreationService) {
        this.usuarioRepository = usuarioRepository;
        this.propertyCreationService = propertyCreationService;
    }

    @Transactional
    public Usuario createAccount(AccountType accountType, String login, String password,
            String nombre, String apellidos, String direccion) {
        if (accountType == null) {
            throw new IllegalArgumentException("El tipo de cuenta es obligatorio.");
        }
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("El login es obligatorio.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria.");
        }

        String normalizedLogin = login.trim();
        if (usuarioRepository.existsByLogin(normalizedLogin)) {
            throw new IllegalArgumentException("Ya existe una cuenta con ese login.");
        }

        Usuario usuario = switch (accountType) {
            case USUARIO -> new Usuario();
            case INQUILINO -> new Inquilino();
            case PROPIETARIO -> new Propietario(propertyCreationService);
        };
        usuario.setLogin(normalizedLogin);
        usuario.setPass(passwordEncoder.encode(password));
        usuario.setNombre(nombre);
        usuario.setApellidos(apellidos);
        usuario.setDireccion(direccion);

        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public Usuario login(String login, String password) {
        if (login == null || login.isBlank() || password == null) {
            throw invalidCredentials();
        }

        Usuario usuario = usuarioRepository.findByLogin(login.trim())
                .filter(account -> passwordEncoder.matches(password, account.getPass()))
                .orElseThrow(this::invalidCredentials);

        if (usuario instanceof Propietario propietario) {
            propietario.setPropertyCreationService(propertyCreationService);
        }
        return usuario;
    }

    private IllegalArgumentException invalidCredentials() {
        return new IllegalArgumentException("Login o contraseña incorrectos.");
    }
}
