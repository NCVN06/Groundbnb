package es.uclm.rental_platform.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import es.uclm.rental_platform.repository.UsuarioRepository;

/**
 * Carga la cuenta inicial si se configura su contraseña en el entorno.
 */
@Component
public class InitialAccountDataLoader implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(InitialAccountDataLoader.class);
    private static final String INITIAL_LOGIN = "ricardoPerez01";

    private final AccountService accountService;
    private final UsuarioRepository usuarioRepository;
    private final String initialPassword;

    public InitialAccountDataLoader(AccountService accountService, UsuarioRepository usuarioRepository,
            @Value("${groundbnb.initial-user.password:}") String initialPassword) {
        this.accountService = accountService;
        this.usuarioRepository = usuarioRepository;
        this.initialPassword = initialPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuarioRepository.existsByLogin(INITIAL_LOGIN)) {
            return;
        }
        if (initialPassword == null || initialPassword.isBlank()) {
            LOGGER.warn("No se precargó la cuenta inicial: configura GROUNDBNB_INITIAL_USER_PASSWORD.");
            return;
        }

        accountService.createAccount(AccountType.USUARIO, INITIAL_LOGIN, initialPassword,
                "Ricardo", "Sabroson", "Mis nalgas");
    }
}
