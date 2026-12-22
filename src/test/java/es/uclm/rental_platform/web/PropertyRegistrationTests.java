package es.uclm.rental_platform.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MultipartFile;

import es.uclm.rental_platform.domain.Inquilino;
import es.uclm.rental_platform.domain.Propietario;
import es.uclm.rental_platform.domain.PropertyType;
import es.uclm.rental_platform.repository.PropertyRepository;
import es.uclm.rental_platform.repository.UsuarioRepository;
import es.uclm.rental_platform.service.AccountService;
import es.uclm.rental_platform.service.AccountType;
import es.uclm.rental_platform.service.PropertyImageStorageService;
import java.util.ArrayList;
import java.util.Base64;

@SpringBootTest
@AutoConfigureMockMvc
class PropertyRegistrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AccountService accountService;

    @Autowired
    private PropertyImageStorageService imageStorage;

    @BeforeEach
    void clearProperties() {
        propertyRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    @Test
    void propertyFormDefensivelyCopiesImagesList() {
        var image = new MockMultipartFile("images", "image.png", "image/png", new byte[] { 1 });
        var submittedImages = new ArrayList<MultipartFile>();
        submittedImages.add(image);
        PropertyForm propertyForm = new PropertyForm();

        propertyForm.setImages(submittedImages);
        submittedImages.clear();

        assertThat(propertyForm.getImages()).containsExactly(image);
        var returnedImages = propertyForm.getImages();
        returnedImages.clear();
        assertThat(propertyForm.getImages()).containsExactly(image);
    }

    @Test
    void shouldCreatePropertyWhenDataIsValid() throws Exception {
        // Arrange
        String title = "Casa rural";
        String address = "Calle Mayor, s/n, C.P. 45001, Ajofrín, Toledo";

        // Act
        MockHttpSession session = ownerSession();
        mockMvc.perform(post("/properties")
                .session(session)
                .param("title", title)
                .param("description", "Casa junto al parque")
                .param("streetType", "Calle")
                .param("streetName", "Mayor")
                .param("number", "s/n")
                .param("postalCode", "45001")
                .param("city", "Ajofrín")
                .param("province", "Toledo")
                .param("pricePerNight", "85.50")
                .param("amenities", "Wi-Fi, cocina")
                .param("type", "HOME")
                .param("instantBooking", "true"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/properties/confirmation"));

        // Assert
        assertThat(propertyRepository.findAll())
                .singleElement()
                .satisfies(property -> {
                    assertThat(property.getTitle()).isEqualTo(title);
                    assertThat(property.getDescription()).isEqualTo("Casa junto al parque");
                    assertThat(property.getAddress()).isEqualTo(address);
                    assertThat(property.getPricePerNight()).isEqualByComparingTo("85.50");
                    assertThat(property.getAmenities()).isEqualTo("Wi-Fi, cocina");
                    assertThat(property.getType()).isEqualTo(PropertyType.HOME);
                    assertThat(property.isInstantBooking()).isTrue();
                    assertThat(property.getImagePaths()).isEmpty();
                });
        Propietario owner = (Propietario) session.getAttribute("authenticatedUser");
        assertThat(propertyRepository.findByOwner_Id(owner.getId()))
                .extracting(property -> property.getTitle())
                .containsExactly(title);
    }

    @Test
    void shouldStoreOptionalImageAndShowItOnPropertyDetails() throws Exception {
        byte[] png = Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/" +
                "lZkAAAAASUVORK5CYII=");
        MockMultipartFile image = new MockMultipartFile("images", "home.png", "image/png", png);
        MockHttpSession session = ownerSession();

        mockMvc.perform(multipart("/properties").file(image).session(session)
                .param("title", "Casa con imagen")
                .param("description", "Casa junto al parque")
                .param("streetType", "Calle")
                .param("streetName", "Imagen")
                .param("number", "1")
                .param("postalCode", "45001")
                .param("city", "Toledo")
                .param("province", "Toledo")
                .param("pricePerNight", "85.50")
                .param("amenities", "Wi-Fi")
                .param("type", "HOME")
                .param("instantBooking", "true"))
                .andExpect(status().is3xxRedirection());

        var property = propertyRepository.findAll().get(0);
        assertThat(property.getImagePaths()).hasSize(1);
        String imagePath = property.getImagePaths().get(0);
        try {
            mockMvc.perform(get("/properties/{propertyId}", property.getId()))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("src=\"" + imagePath + "\"")));
            mockMvc.perform(get(imagePath)).andExpect(status().isOk());
        } finally {
            imageStorage.delete(property.getImagePaths());
        }
    }

    @Test
    void shouldRejectFilesThatAreNotValidImages() throws Exception {
        MockMultipartFile invalidImage = new MockMultipartFile("images", "notes.png", "image/png",
                "esto no es una imagen".getBytes(java.nio.charset.StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/properties").file(invalidImage).session(ownerSession())
                .param("title", "Casa sin imagen inválida")
                .param("description", "Descripción de prueba")
                .param("streetType", "Calle")
                .param("streetName", "Imagen")
                .param("number", "1")
                .param("postalCode", "45001")
                .param("city", "Toledo")
                .param("province", "Toledo")
                .param("pricePerNight", "85.50")
                .param("amenities", "Wi-Fi")
                .param("type", "HOME")
                .param("instantBooking", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("property-form"))
                .andExpect(content().string(containsString("Cada archivo debe ser una imagen PNG o JPEG válida.")));

        assertThat(propertyRepository.count()).isZero();
    }

    @Test
    void ownerPropertiesPageShowsOnlyPropertiesCreatedByThatOwner() throws Exception {
        MockHttpSession firstOwner = ownerSession("owner-one");
        MockHttpSession secondOwner = ownerSession("owner-two");
        createProperty(firstOwner, "Casa de propietario uno");
        createProperty(secondOwner, "Casa de propietario dos", "Nueva");

        mockMvc.perform(get("/properties/mine").session(firstOwner))
                .andExpect(status().isOk())
                .andExpect(view().name("owner-properties"))
                .andExpect(content().string(containsString("Casa de propietario uno")))
                .andExpect(content().string(not(containsString("Casa de propietario dos"))))
                .andExpect(content().string(not(containsString("Explorar alojamientos"))));
    }

    @Test
    void ownerPropertiesPageLinksToPropertyDetails() throws Exception {
        MockHttpSession session = ownerSession();
        createProperty(session, "Casa con detalle");
        Long propertyId = propertyRepository.findAll().get(0).getId();

        mockMvc.perform(get("/properties/mine").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/properties/" + propertyId)))
                .andExpect(content().string(containsString("Ver detalles")));
    }

    @Test
    void duplicateAddressIsRejectedEvenWhenOtherPropertyFieldsDiffer() throws Exception {
        MockHttpSession session = ownerSession();
        createProperty(session, "Primera casa");
        long propertyCountBeforeRequest = propertyRepository.count();

        mockMvc.perform(post("/properties")
                .session(session)
                .param("title", "Otra casa")
                .param("description", "Descripción distinta")
                .param("streetType", "Calle")
                .param("streetName", "mayor")
                .param("number", "1")
                .param("postalCode", "45001")
                .param("city", "Toledo")
                .param("province", "Toledo")
                .param("pricePerNight", "99.00")
                .param("amenities", "Terraza")
                .param("type", "ROOM")
                .param("instantBooking", "false"))
                .andExpect(status().isOk())
                .andExpect(view().name("property-form"))
                .andExpect(content().string(containsString("Ya existe un alojamiento en esa dirección")));

        assertThat(propertyRepository.count()).isEqualTo(propertyCountBeforeRequest);
    }

    @Test
    void propertyCreationRedirectsToConfirmationWithNextActions() throws Exception {
        MockHttpSession session = ownerSession();
        var result = mockMvc.perform(post("/properties")
                .session(session)
                .param("title", "Casa confirmada")
                .param("description", "Casa de prueba")
                .param("streetType", "Calle")
                .param("streetName", "Mayor")
                .param("number", "1")
                .param("postalCode", "45001")
                .param("city", "Toledo")
                .param("province", "Toledo")
                .param("pricePerNight", "85.50")
                .param("amenities", "Wi-Fi")
                .param("type", "HOME")
                .param("instantBooking", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/properties/confirmation"))
                .andReturn();

        mockMvc.perform(get("/properties/confirmation")
                .session(session)
                .flashAttrs(result.getFlashMap()))
                .andExpect(status().isOk())
                .andExpect(view().name("property-created"))
                .andExpect(content().string(containsString("La propiedad se ha registrado correctamente")))
                .andExpect(content().string(containsString("Ver catálogo")))
                .andExpect(content().string(containsString("Publicar otra propiedad")));
    }

    @Test
    void ownerPropertiesPageRejectsUsersWithoutOwnerRole() throws Exception {
        mockMvc.perform(get("/properties/mine"))
                .andExpect(status().isUnauthorized());

        accountService.createAccount(AccountType.INQUILINO, "tenant", "test-password",
                "Nombre", "Apellidos", "Dirección");
        Inquilino inquilino = (Inquilino) accountService.login("tenant", "test-password");
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("authenticatedUser", inquilino);

        mockMvc.perform(get("/properties/mine").session(session))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectPropertyWhenDataIsInvalid() throws Exception {
        // Arrange
        long propertyCountBeforeRequest = propertyRepository.count();

        // Act
        mockMvc.perform(post("/properties").session(ownerSession()))
            .andExpect(status().isOk())
            .andExpect(view().name("property-form"))
            .andExpect(model().attributeHasFieldErrors(
                    "propertyForm", "title", "description", "city", "pricePerNight", "amenities",
                    "type", "instantBooking"));

        // Assert
        assertThat(propertyRepository.count()).isEqualTo(propertyCountBeforeRequest);
    }

    @Test
void shouldRejectIncompletePropertyWhenTitleIsBlank() throws Exception {
    // Arrange
    long propertyCountBeforeRequest = propertyRepository.count();

    // Act + Assert web
    mockMvc.perform(post("/properties")
            .session(ownerSession())
            .param("title", " ")
            .param("description", "Casa junto al parque")
            .param("streetType", "Calle")
            .param("streetName", "Mayor")
            .param("number", "10")
            .param("postalCode", "45001")
            .param("city", "Toledo")
            .param("province", "Toledo")
            .param("pricePerNight", "85.50")
            .param("amenities", "Wi-Fi, cocina")
            .param("type", "HOME")
            .param("instantBooking", "true"))
        .andExpect(status().isOk())
        .andExpect(view().name("property-form"))
        .andExpect(model().attributeHasFieldErrors("propertyForm", "title"));

    // Assert persistence
    assertThat(propertyRepository.count())
        .isEqualTo(propertyCountBeforeRequest);
}

    @Test
    void shouldDenyPropertyCreationToAnonymousAndInquilinoUsers() throws Exception {
        mockMvc.perform(get("/properties/new"))
                .andExpect(status().isUnauthorized());

        accountService.createAccount(AccountType.INQUILINO, "tenant", "test-password",
                "Nombre", "Apellidos", "Dirección");
        Inquilino inquilino = (Inquilino) accountService.login("tenant", "test-password");
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("authenticatedUser", inquilino);

        mockMvc.perform(get("/properties/new").session(session))
                .andExpect(status().isForbidden());
    }

    private MockHttpSession ownerSession() {
        return ownerSession("owner");
    }

    private MockHttpSession ownerSession(String login) {
        accountService.createAccount(AccountType.PROPIETARIO, login, "test-password",
                "Nombre", "Apellidos", "Dirección");
        Propietario propietario = (Propietario) accountService.login(login, "test-password");
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("authenticatedUser", propietario);
        return session;
    }

    private void createProperty(MockHttpSession session, String title) throws Exception {
        createProperty(session, title, "Mayor");
    }

    private void createProperty(MockHttpSession session, String title, String streetName) throws Exception {
        mockMvc.perform(post("/properties")
                .session(session)
                .param("title", title)
                .param("description", "Alojamiento cómodo")
                .param("streetType", "Calle")
                .param("streetName", streetName)
                .param("number", "1")
                .param("postalCode", "45001")
                .param("city", "Toledo")
                .param("province", "Toledo")
                .param("pricePerNight", "85.50")
                .param("amenities", "Wi-Fi")
                .param("type", "HOME")
                .param("instantBooking", "true"))
                .andExpect(status().is3xxRedirection());
    }
}
