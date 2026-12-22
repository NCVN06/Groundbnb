package es.uclm.rental_platform.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import es.uclm.rental_platform.service.PropertyImageStorageService;

/** Expone las imágenes subidas mediante sus rutas públicas guardadas. */
@Configuration
public class PropertyImageWebConfiguration implements WebMvcConfigurer {

    private final PropertyImageStorageService imageStorage;

    public PropertyImageWebConfiguration(PropertyImageStorageService imageStorage) {
        this.imageStorage = imageStorage;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = imageStorage.uploadDirectory().toUri().toString();
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);
    }
}
