# Registro de uso de IA

Este documento recoge los usos relevantes de inteligncia artificial realizados durante el proyecto.

## Principios

- La IA puede proponer, pero el equipo decide.
- Todo cambio debe ser comprendido y revisado.
- Las propuestas deben verificarse mediante las herramientas correspondientes.
- No se integrará código generado por IA sin revisión humana.

## Hito 1 - Desarrollo funcional

> Para información más detallada consultar docs/ai/HITO_1.md

Analiza este repositorio.
1. Lee AGENTS.md.
2. Identifica tecnología
y estructura.
3. Resume las reglas que
debes respetar.
4. Indica la rama actual.
No modifiques archivos.
No ejecutes cambios.

Actúa como desarrollador Java experto en Spring Boot. Necesitamos implementar la historia de usuario "Alta de propiedades" (Issue #13). 
Crea la estructura para registrar una propiedad. Los campos obligatorios son: nombre, descripción, dirección, precio por noche, comodidades, tipo de propiedad (vivienda o habitación) y un booleano para reserva directa.
Genera el código para la entidad (Property.java), el repositorio JPA (PropertyRepository.java), el servicio con la lógica de guardado (PropertyService.java) y el controlador (PropertyController.java).


## Crear JavaDoc
Tu tarea es crear la documentación Javadoc completa, clara y detallada para el proyecto para todos los archivos pertinentes en java. Debes documentar el propósito de las clases, métodos, parámetros (@param), valores de retorno (@return) y excepciones (@throws), siguiendo las convenciones oficiales de Oracle. Usa las skills planteadas en el documento AGENTS.md. cualquier duda que tengas planteamela antes de hacer nada 

## Arreglar errores
### Simular persistencia
Analiza la issue #35 y el repositorio.
Antes de modificar código:

Indica qué archivos revisarías
Propón un plan de implementación
Señala dependencias, supuestos o dudas
relevantes
No hagas cambios hasta aprobar el plan.
Contexto: Java + Spring Boot + Maven,
capas domain/repository/service/web.

### Agregar enlace para volver a la pantalla de inicio
Añade la opción de volver a la pantalla de inicio desde la vista de registro de propiedades.
Antes de modificar código:

Indica qué archivos revisarías
Propón un plan de implementación
Señala dependencias, supuestos o dudas
relevantes
No hagas cambios hasta aprobar el plan.
Contexto: Java + Spring Boot + Maven,
capas domain/repository/service/web.

### Implementacion de front end hasta 

Quiero modernizar el frontend de este proyecto (Groundbnb, plataforma de alquiler en Spring Boot).

Detecta problemas actuales: estilos duplicados o en línea, falta de diseño responsive, incoherencias visuales, accesibilidad, formularios poco claros, mensajes de error mal mostrados.
Propón un plan con:
   - Un sistema de diseño sencillo: paleta de colores, tipografía, espaciados, bordes y sombras definidos como variables CSS en un único archivo.
   - Los componentes base a crear: botones, tarjetas de alojamiento, formularios, alertas, navegación, paginación, estados vacíos.
   - El orden de las vistas a rediseñar, empezando por las más visibles (inicio/listado de alojamientos, detalle, formulario de publicar propiedad, login/registro).
   - Si hace falta añadir alguna librería, justifícala y espera mi aprobación.
Espera a que apruebe el plan antes de continuar.


- Primero crea el sistema de diseño y los fragmentos comunes (layout, cabecera, pie). Después rediseña vista por vista, y al terminar cada una muéstrame un resumen de los cambios.
- Diseño mobile-first y responsive (móvil, tablet y escritorio).
- Accesibilidad: HTML semántico, contraste suficiente, foco visible, labels en todos los campos, textos alternativos en imágenes, navegable con teclado.
- Formularios: errores de validación junto a cada campo usando los mensajes que ya existen en el backend, estados de carga y mensajes de éxito claros.
- Las imágenes de alojamientos deben verse bien en cualquier tamaño (proporción fija, sin deformarse).
- Añade estados vacíos ("No hay alojamientos que coincidan con tu búsqueda") y páginas de error coherentes con el diseño.
- No cambies controladores, servicios, entidades, rutas, nombres de atributos del modelo ni la lógica de negocio: solo la capa de presentación (plantillas, CSS, JS de interfaz).
- No elimines funcionalidades existentes. Si algo parece no usarse, pregúntame.
- No hagas commits; yo reviso y confirmo los cambios.
