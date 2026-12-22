# Plan de Calidad — Versión inicial

> **Objetivo:** definir de forma preliminar qué entendemos por calidad en el proyecto, qué problemas, limitaciones y deuda técnica conocemos y qué acciones se irán realizando durante su evolución.

Esta versión inicial se prepara antes de la entrega intermedia con carácter formativo. **El Plan de Calidad se evaluará íntegramente en la entrega final**, una vez incorporadas las evidencias de Sonar y la evolución del proyecto.

## 1. Identificación

- **Equipo / empresa: Groundbnb**  
- **Fecha:** 13/12/2026
- **Versión del documento:** 1.0
- **Responsable de mantener el plan:** Pablo Dalda Sanchez / Nuria Sanhonorato Ruiz 
- **Sprint actual del equipo:** Sprint 9

---

## 2. Alcance del Plan de Calidad

Este plan se aplica al estado actual del proyecto y se irá actualizando a medida que se incorporen nuevas técnicas y herramientas.

En este momento se centra en:

- fiabilidad básica de los flujos funcionales;
- mantenibilidad de la arquitectura;
- coherencia entre modelo, código y documentación;
- gestión correcta de configuración e integración;
- visibilidad y seguimiento de deuda técnica, limitaciones y problemas conocidos;
- protección de credenciales y datos sensibles;
- preparación para las sesiones posteriores de pruebas, verificación automatizada, cobertura, Sonar y mantenimiento de la calidad.

> En esta versión ya se ha implementado la linea base de SonarQube y la cobertura automatizada de JaCoCo.
>
> Esta versión se revisa en la entrega intermedia con finalidad formativa; la dimensión de **Calidad se evalúa al 100 % en la entrega final**.

---

## 3. Objetivos de calidad

### 3.1. Fiabilidad

Objetivo:

> Los flujos funcionales implementados deben poder ejecutarse de forma repetible y sin errores no controlados.

Criterios actuales:

- la aplicación arranca correctamente desde `main`;
- el build desde limpio finaliza correctamente;
- los datos persistentes aún no se guardan ni recuperan correctamente, pero la base de datos está implementada;
- las entradas inválidas reciben un tratamiento controlado;
- los errores conocidos no se ocultan.

---

### 3.2. Mantenibilidad

Objetivo:

> El código debe mantener una estructura comprensible y coherente con la arquitectura definida.

Criterios actuales:

- separación clara entre Controller, Service, Repository y entidades;
- la lógica de negocio no se concentra en los controladores;
- las clases y métodos tienen responsabilidades acotadas;
- las issues se mantienen con un alcance razonable;
- los cambios incluidos en una PR son comprensibles y están relacionados con su issue;
- las decisiones técnicas relevantes quedan documentadas.

---

### 3.3. Trazabilidad y configuración

Objetivo:

> Todo cambio relevante debe poder seguirse desde su requisito o issue hasta su integración.

Criterios actuales:

- cada funcionalidad relevante tiene issue;
- las ramas siguen la convención del proyecto;
- existe una Pull Request para integrar cambios;
- otra persona revisa la PR;
- `main` no recibe cambios directos injustificados;
- GitHub Project refleja el estado real del trabajo;
- la versión entregada puede identificarse y recuperarse.

---

### 3.4. Seguridad básica

Objetivo:

> El repositorio no debe contener información sensible ni configuraciones inseguras evidentes.

Criterios actuales:

- no se versionan contraseñas;
- no se versionan tokens;
- no se incluyen códigos temporales de autenticación;
- no se incluyen datos personales innecesarios;
- los archivos locales o sensibles se excluyen mediante `.gitignore` cuando corresponda.

---

### 3.5. Usabilidad mínima

Objetivo:

> La interfaz puede ser sencilla, pero debe permitir demostrar correctamente los casos de uso implementados.

Criterios actuales:

- los flujos principales son accesibles;
- los formularios muestran los campos necesarios;
- los mensajes de error son comprensibles;
- el resultado de una operación puede comprobarse;
- la demo puede repetirse desde una versión recuperada de `main`.

---

## 4. Problemas, limitaciones y aspectos pendientes

| Aspecto pendiente | Tipo | Acción prevista | Responsable | Estado |
| --- | --- | --- | --- | --- |
| Persistencia | Funcional | Implementar persistencia real en base de datos | Nicolás | **Hecho** |
| Método `createProperty` de `PropertyService.java` con 8 parámetros (`java:S107`) | Mantenibilidad (Hito 3) | Encapsular parámetros en `CreatePropertyCommand` usando patrón *Builder* (rama `05-Calidad-con-SonarQube`) | Pablo / Nicolás | **Hecho** |
| Constructor de la entidad `Property.java` con 8 parámetros (`java:S107`) | Mantenibilidad | Eliminar el atributo city de la entidad Property, dejar city como parte de address | Pedro | **Hecho** |
| Patron de `PropertyForm.java` con caracteres especiales | Integración | Quitar el carácter especial | Pedro | **Hecho** |
| Casos límite sin anotación `@Test` en `PropertyPricePerNightTest.java` | Verificación / Pruebas | Añadir `@Test` a los métodos de prueba pendientes detectados en la revisión del Hito 3 | Pedro / Nicolás | Pendiente |
| AccountService crea directamente el codificador BCrypt; SonarQube recomienda inyectar la dependencia `java:S3749` | Mantenibilidad | Configurar e inyectar un PasswordEncoder basado en BCrypt; mantener pruebas de creación y autenticación y verificar cobertura y SonarQube | Pablo | **Hecho** |
| Constructor de `Property.java` supera el límite de 7 parámetros (`java:S107`): incluía los datos de la propiedad y el propietario | Mantenibilidad | Agrupar los datos de la propiedad en `PropertyDetails`, actualizar el constructor y comprobar la persistencia de los datos y la asociación del propietario | Pablo | **Hecho**|
| Uso de ternario al asignar `searchText` en `HomeController` (`java:S1774`) | Mantenibilidad | Sustituirlo por `if/else` conservando el comportamiento y verificarlo con `PropertySearchTests` y SonarQube | Pablo | **Hecho** |
| Expresiones ternarias en `HomeController` al asignar `searchText` y `favoritePropertyIds` (`java:S1774`) | Mantenibilidad | Sustituirlas por estructuras `if/else`, preservando el comportamiento, y verificar con `PropertySearchTests` y `WishlistControllerTests`; confirmar la resolución en SonarQube | Pablo | **Hecho**|
| Uso de `UUID.randomUUID()` en `PropertySearchTests` (`java:S2119`) | Mantenibilidad | Sustituir el valor aleatorio por el login fijo `owner-home-redirect` y limpiar esa cuenta antes del test; verificar con `PropertySearchTests` y confirmar la resolución tras un nuevo análisis de SonarQube | Pablo | **Hecho** |
| Autoinvocación de método `@Transactional` en `PropertySearchService` (`java:S6809`) | Mantenibilidad | Extraer la búsqueda común a un método privado y mantener la transacción de solo lectura en los métodos públicos; verificar con `PropertySearchTests` y confirmar la resolución en SonarQube | Pablo | **Hecho** |
| Uso de operador ternario en `PropertySearchService.normalize` (`java:S1774`) | Mantenibilidad | Sustituir el ternario por `if/else`, conservando la normalización de valores nulos, en blanco y con espacios; verificar con `PropertySearchTests` y confirmar la resolución en SonarQube | Pablo | **Hecho** |
| Complejidad ciclomática de `HomeController.home` igual a 26, superior al máximo de 10 (`java:S1541`) | Mantenibilidad | Extraer los criterios de búsqueda al record `PropertySearchFilters` y dividir `home` en métodos privados (`findProperties`, `addSearchAttributes`, `favoritePropertyIds`) sin cambiar el comportamiento; añadir `PropertySearchFiltersTests`, verificar con `PropertySearchTests` y confirmar la resolución en SonarQube | Ángel | **Hecho** |
| Uso de operador ternario en `PropertySearchFilters.searchText` (`java:S1774`) | Mantenibilidad | Sustituir el ternario por `if/else`, conservando la cadena vacía cuando no se envía búsqueda, y eliminar también los ternarios del ayudante de `PropertySearchFiltersTests`; verificar con `PropertySearchFiltersTests` y `PropertySearchTests` y confirmar la resolución en SonarQube | Ángel | **Hecho** |
| Bloque `if` sin llaves al reembolsar reservas en `ReservationService.decide` (`java:S121`) | Mantenibilidad | Añadir llaves al bloque `if (!accept)` sin alterar su comportamiento; verificar el rechazo y reembolso con `ReservationServiceTests` y confirmar la resolución en SonarQube | Pablo | **Hecho**|
| Estructuras `if` sin llaves en `ReservationController.requireTenant` y `requireOwner` (`java:S121`) | Mantenibilidad | Añadir llaves a los cuatro bloques sin alterar las respuestas `401 UNAUTHORIZED` ni `403 FORBIDDEN`; verificar con `ReservationServiceTests` y confirmar la resolución en SonarQube | Pablo | **Hecho** |
| Uso de ternario al asignar el estado de reserva en `ReservationService.request` (`java:S1774`) | Mantenibilidad | Sustituirlo por `if/else`, conservando `CONFIRMED` para reserva inmediata y `PENDING` para solicitudes; verificar ambos casos con `ReservationServiceTests` y confirmar la resolución en SonarQube | Pablo | **Hecho** |
| Línea de 123 caracteres en `ReservationService.unavailableDates` (`java:S103`) | Mantenibilidad | Dividir la llamada a `findByProperty_IdAndStatusIn` en varias líneas sin alterar su comportamiento y confirmar la resolución en SonarQube | Nuria | **Hecho** |
| Uso de operador ternario al asignar `occupied` en `ReservationService.unavailableDates` (`java:S1774`) | Mantenibilidad | Sustituir el ternario por una estructura `if/else`, conservando el cálculo de las fechas ocupadas; verificar con `ReservationServiceTests` y confirmar la resolución en SonarQube | Nuria | **Hecho** |
| Uso de operador ternario al asignar el estado de reserva en `ReservationService.decide` (`java:S1774`) | Mantenibilidad | Sustituir el ternario por `if/else`, conservando los estados `CONFIRMED` y `REJECTED` y la lógica de reembolso; verificar con `ReservationServiceTests` y confirmar la resolución en SonarQube | Nuria | **Hecho** |
| Uso de `@Controller` junto con `@ResponseBody` en `ReservationController` (`java:S6833`) | Mantenibilidad | Extraer el endpoint `unavailableDates` a `ReservationRestController` anotado con `@RestController`, conservando las vistas, redirecciones y respuesta JSON originales; verificar con la suite completa de 70 tests y confirmar la resolución en SonarQube | Nuria | **Hecho** |
| Constructor de `Property` con 8 parámetros (`java:S107`) | Mantenibilidad | Sustituirlo por construcción mediante `PropertyDetails` y adaptar `InitialPropertyDataLoader`, conservando las imágenes de ejemplo y el propietario de las propiedades registradas; verificar con `InitialPropertyDataLoaderTests` y `PropertyRegistrationTests` | Pablo | **Hecho** |
| Uso de ternario en `PropertyForm.setImages` (`java:S1774`) | Mantenibilidad | Sustituirlo por `if/else`, conservando el tratamiento de listas nulas y no nulas; verificar con `PropertyRegistrationTests` y confirmar la resolución en SonarQube | Pablo | **Hecho** |
| Constructores de `Usuario` declarados después de los métodos (`java:S1213`) | Mantenibilidad | Reubicar los constructores antes de getters/setters, manteniendo sus firmas y comportamiento para JPA y los consumidores existentes; verificar con `AccountServiceTests` y `PropertySearchTests` | Pablo | **Hecho**|
| Declaración de `extension` alejada de su uso en `PropertyImageStorageService.store` (`java:S1941`) | Mantenibilidad | Mover la declaración junto a la creación del nombre de archivo, después de validar la imagen; verificar carga y rechazo de imágenes con `PropertyRegistrationTests` y confirmar la resolución en SonarQube | Pablo | **Hecho** |
| Declaraciones de `tenant` y `property` alejadas de su uso en `ReservationService.request` (`java:S1941`) | Mantenibilidad | Reubicar `property` junto a la comprobación de solapamientos y `tenant` antes de guardar; validar previamente fechas y método de pago; verificar con `ReservationServiceTests` y confirmar la resolución en SonarQube | Pablo | **Hecho** |
| Declaraciones de `tenant` y `property` alejadas de su uso en `ReservationService.request` (`java:S1941`) | Mantenibilidad | Reubicar `property` después de la comprobación de solapamientos y antes del cálculo del importe, y `tenant` justo antes de guardar; validar previamente fechas y método de pago; verificar con `ReservationServiceTests` y confirmar la resolución en SonarQube | Pablo | **Hecho** |
| Declaraciones de `inquilino` y `property` alejadas de su uso en `WishlistService.toggle` (`java:S1941`) | Mantenibilidad | Mover la validación del inquilino a la rama de eliminación y cargar `inquilino` y `property` justo antes de guardar el nuevo favorito, manteniendo la validación de rol antes de borrar; verificar con `WishlistServiceTests` y confirmar la resolución en SonarQube | Pablo | **Hecho** |
| Declaración de `propietario` antes de retornos anticipados en `PropertyController.createProperty` (`java:S1941`) | Mantenibilidad | Mantener la validación temprana del propietario y resolverlo en el punto de creación mediante `requireOwner(authenticatedUser).crearPropiedad(details)`; verificar con `PropertyRegistrationTests` y confirmar la resolución en SonarQube | Pablo | **Hecho** |
| Uso de `[0-9]{5}` para validar el código postal en `PropertyForm` (`java:S66353`) | Mantenibilidad | Sustituirlo por `\\d{5}` en la validación Java y `\d{5}` en el patrón HTML, manteniendo el requisito de cinco dígitos; actualizar y verificar `PropertyAddressTests` y confirmar la resolución en SonarQube | Pablo | **Hecho** |
| Acceso directo a la lista mutable `images` en `PropertyForm` (`java:S2384`) | Mantenibilidad | Almacenar y devolver copias defensivas de la lista de imágenes, conservando la lista vacía cuando el setter recibe `null`; verificar que modificar la lista de entrada o la devuelta no altera el estado interno con `PropertyRegistrationTests` y confirmar la resolución en SonarQube | Pablo | **Hecho** |



> El equipo debe adaptar esta tabla a los problemas, limitaciones o dependencias reales de su proyecto. No es necesario conservar ejemplos que no apliquen.

---

## 5. Deuda técnica conocida

Registrar únicamente deuda que el equipo conoce y ha decidido posponer de forma consciente.

| Deuda técnica | Motivo por el que se pospone | Prioridad | Acción futura |
| --- | --- | --- | --- |
| Mostrar propiedades cuando la cadena de búsqueda esté vacía | No es un error que impida el funcionamiento principal de registro/listado | 1 | Revisar filtro de búsqueda en próxima iteración |
| SonarQube sugiere tener 20 opciones en vez de 51 para las provincias | Se pospone porque el formulario debe contemplar todas las provincias españolas | 0 | No modificar nada (Deuda técnica) |
| Usar `\d` en vez de `[0-9]` en `PropertyForm.java` | Expresión regular equivalente y legible para el equipo | 0 | No cambiar nada |


Ejemplos posibles:

- validaciones todavía incompletas;
- manejo de errores mejorable;
- documentación pendiente;
- clases demasiado grandes;
- relaciones JPA provisionales;
- funcionalidades implementadas con una solución temporal.

> La deuda técnica no es un error oculto. Debe ser visible, justificada y planificada.

---

## 6. Criterios de revisión actuales

Antes de considerar una issue lista para integrarse, se comprobará:

- [X] tiene criterios de aceptación;
- [X] el cambio es trazable y está correctamente aislado cuando corresponde;
- [X] el código compila;
- [X] el proyecto ejecuta el build acordado;
- [X] existe una Pull Request cuando el cambio vaya a integrarse en `main`;
- [X] otra persona ha revisado el cambio;
- [X] el equipo comprende los cambios realizados;
- [X] la documentación afectada está actualizada;
- [X] el modelo está actualizado cuando corresponde;
- [X] el uso relevante de IA está declarado;
- [X] no se han incluido credenciales o datos sensibles.

---

## 7. Acciones iniciales antes de la entrega intermedia

| Acción | Responsable | Fecha límite | Estado |
| --- | --- | --- | --- |
| Comprobar `main` desde limpio | Nicolás | 20/10/2026 | Hecho |
| Cerrar e integrar el Hito 1 | Nicolás | 20/10/2026 | Hecho |
| Completar `AI-01-hito-funcional.md` | Ángel | 20/10/2026 | Hecho |
| Revisar README y documentación | Pedro Jesús | 20/10/2026 | Hecho |
| Actualizar modelo/diagramas |Aún no aplica| - | Pendiente |
| Revisar problemas pendientes y deuda técnica | Nicolás | 20/10/2026 | Hecho |
| Identificar versión intermedia | Pablo | 20/10/2026 | Hecho |
| Preparar demo | Nicolás | 20/10/2026 | Hecho |

---

## 8. Preparación para el siguiente bloque de trabajo

Antes de la Sesión 6, el equipo debería identificar:

- flujos funcionales más críticos;
- comportamientos más propensos a fallo;
- entradas válidas e inválidas relevantes;
- casos límite que deberían probarse;
- zonas del código que previsiblemente necesitarán mayor verificación.

Estos elementos servirán como punto de partida para:

- **S6:** diseño e implementación de pruebas con JUnit;
- **S7:** verificación automatizada con Maven, Surefire y JaCoCo;
- **S8:** análisis de calidad con Sonar;
- **Hito 2:** pruebas y verificación con IA agéntica.

El equipo deberá incorporar estas actividades a sus propios sprints o iteraciones, de acuerdo con su planificación y estado real del proyecto.

---

## 9. Revisión del plan

Este documento debe actualizarse cuando:

- cambie el alcance del proyecto;
- aparezcan nuevos problemas, limitaciones o dependencias relevantes;
- se detecte nueva deuda técnica;
- se incorporen pruebas;
- se obtenga la línea base de Sonar;
- se introduzcan métricas o criterios nuevos;
- se cierre una acción de calidad relevante.

### Próxima revisión prevista

- **Fecha / sesión:** 16/12/2026
- **Responsable:** Pedro
---

## 10. Resumen

> En 3–5 líneas, indicar cuáles son ahora mismo los principales objetivos de calidad del equipo, qué problema o limitación considera más importante y cuál es la acción prioritaria antes de la entrega intermedia.
    Como objetivos principales de calidad, antes de la entrega intermedia, el proyecto debe ofrecer un registro de propiedades correcto y comprensible, validar los datos obligatorios, guardar la información de forma consistente y mantener la separación entre presentación, servicio y persistencia. También que los requisitos esten alineados con las evidencias de verificación.

## 11 Evolución de cobertura y métricas de calidad — Después del Hito 3

Se conservan las mediciones por herramienta y alcance; la cobertura SonarQube de código nuevo no se compara directamente con la cobertura global de JaCoCo.

| Fecha | Rama | Herramienta y alcance | Cobertura | Líneas de referencia | Otras métricas | Evidencia |
| --- | --- | --- | ---: | ---: | --- | --- |
| 20/12/2026 | `feat/08-Agregar-lista-de-deseos` | SonarQube — código nuevo, análisis 1 | 81,0 % | 408 nuevas | Duplicación: 2,8 %; Quality Gate: Passed; 12 incidencias nuevas | ![Cobertura tras la primera issue](../ai/assets/coverage_mejorada_primera_issue.png) |
| 20/12/2026 | `feat/08-Agregar-lista-de-deseos` | SonarQube — código nuevo, análisis 2 | 84,0 % | 512 nuevas | Duplicación: 3,0 %; 13 incidencias abiertas de mantenibilidad | ![Cobertura tras la segunda issue](../ai/assets/coverage_mejorada_segunda_issue.png) |
| 20/12/2026 | `feat/08-Agregar-lista-de-deseos` | SonarQube — análisis 3 | 84,0 % | 514 nuevas | Duplicación: 3,0 %; 12 incidencias abiertas de mantenibilidad | ![Cobertura tras la tercera issue](../ai/assets/coverage_mejorada_tercera_issue.png) |
| 20/12/2026 | `feat/08-Agregar-lista-de-deseos` | SonarQube — código nuevo, análisis 4 | 84,0 % | 514 nuevas |  Duplicación: 3,0 %, 11 incidencias abiertas de mantenibilidad | ![Cobertura tras la cuarta issue](../ai/assets/coverage_mejorada_cuarta_issue.png) |
| 20/12/2026 | `feat/08-Agregar-lista-de-deseos` | SonarQube — captura del análisis 5 | 84,0 % | 514 nuevas | Duplicación: 3,0 %, 10 incidencias abiertas de mantenibilidad | ![Cobertura tras la quinta revisión](../ai/assets/coverage_mejorada_quinta_vez.png) |
| 21/12/2026 | `feat/09-Aplicar-filtros-avanzados` | SonarQube — análisis posterior a la refactorización de `PropertySearchService` | 83,1 % | 531 nuevas | Duplicación: 2,9 %, 14 incidencias de mantenibilidad | ![Cobertura tras la sexta revisión, higth impact](../ai/assets/coverage_mejorada_high_impact_1.png) |
| 21/12/2026 | `feat/09-Aplicar-filtros-avanzados` | SonarQube — captura del análisis 6 | 83,1 % | 533 nuevas | Duplicación: 2,9 %; 13 incidencias abiertas de mantenibilidad | ![Cobertura tras la septima revisión](../ai/assets/coverage_mejorada_sexta_vez.png) |
| 21/12/2026 | `feat/09-Aplicar-filtros-avanzados` | SonarQube — captura del análisis 7, tras la refactorización de `HomeController` (`java:S1541`) | 84,7 % | 534 nuevas | Duplicación: 2,8 %; 11 incidencias abiertas de mantenibilidad | ![Cobertura tras la octava revisión](../ai/assets/coverage_mejorada_high_impact_2.png) |
| 21/12/2026 | `feat/09-Aplicar-filtros-avanzados` | SonarQube — captura del análisis 8, tras eliminar el ternario de `PropertySearchFilters` (`java:S1774`) | 84,8 % | 536 nuevas | Duplicación: 2,8 %; 10 incidencias abiertas de mantenibilidad | ![Cobertura tras la novena revisión](../ai/assets/coverage_mejorada_octava_vez.png) |
| 21/12/2026 | `feat/10-Reservar-propiedad` | SonarQube — captura del análisis 9, tras añadir llaves en `ReservationService.decide` (`java:S121`) | 82,8 % | 676 nuevas | Duplicación: 2,4 %; 25 incidencias abiertas de  | ![Cobertura tras la décima revisión](../ai/assets/coverage_mejorada_high_impact_3.png) |
| 21/12/2026 | `feat/10-Reservar-propiedad` | SonarQube — análisis posterior a añadir llaves en `ReservationController` (`java:S121`) | 82,6 % | 680 nuevas | Duplicación: 2,4 %; 17 incidencias abiertas de mantenibilidad | ![Cobertura tras la undécima revisión](../ai/assets/coverage_mejorada_high_impact_4.png) |
| 21/12/2026 | `feat/10-Reservar-propiedad` | SonarQube — código nuevo tras eliminar el ternario de `ReservationService.request` (`java:S1774`) | 80,7 % | 583 nuevas | Duplicación: 2,0 %; 15 incidencias nuevas | ![Cobertura tras la duodécima revisión](../ai/assets/coverage_mejorada_novena_vez.png) |
| 21/12/2026 | `feat/10-Reservar-propiedad` | SonarQube — Overall Code tras corregir la longitud de línea en `ReservationService.unavailableDates` (`java:S103`) | 82,6 % | 681 líneas a cubrir | Duplicación: 2,4 %; 15 incidencias abiertas de mantenibilidad (3 Medium y 12 Low); Quality Gate: Passed | ![Cobertura tras la decimotercera revisión](../ai/assets/coverage_mejorada_decima_vez.png) |
| 21/12/2026 | `feat/10-Reservar-propiedad` | SonarQube — Overall Code tras eliminar el ternario de `ReservationService.unavailableDates` (`java:S1774`) | 82,5 % | 682 líneas a cubrir | Duplicación: 2,4 %; 14 incidencias abiertas de mantenibilidad (2 Medium y 12 Low) | ![Cobertura tras la decimocuarta revisión](../ai/assets/coverage_mejorada_undecima_vez.png) |
| 21/12/2026 | `feat/10-Reservar-propiedad` | SonarQube — Overall Code tras eliminar el ternario de `ReservationService.decide` (`java:S1774`) | 82,4 % | 684 líneas a cubrir | Duplicación: 2,4 %; 13 incidencias abiertas de mantenibilidad (1 Medium y 12 Low) | ![Cobertura tras la decimoquinta revisión](../ai/assets/coverage_mejorada_duodecima_vez.png) |
| 21/12/2026 | `feat/10-Reservar-propiedad` | SonarQube — Overall Code tras separar el endpoint REST de `ReservationController` (`java:S6833`) | 82,5 % | 687 líneas a cubrir | Duplicación: 2,4 %; 12 incidencias abiertas de mantenibilidad, todas Low; 0 Medium | ![Cobertura tras la cuarta refactorización de reservas](../ai/assets/coverage_mejorada_decimotercera_vez.png) |
| 22/12/2026 | `feat/11-Finalizar-frontend` | SonarQube — análisis tras eliminar el constructor de 8 parámetros de `Property` (`java:S107`) | 83,4 % | 818 nuevas | Duplicación: 2,2 %, 15 incidencias de mantenibilidad | ![Métricas Sonar tras refactorizar el constructor de Property](../ai/assets/coverage_mejorada_decimocuarta_vez.png) |
| 22/12/2026 | `feat/11-Finalizar-frontend` | SonarQube — análisis tras sustituir el ternario de `PropertyForm.setImages` (`java:S1774`) | 83,3 % | 820 nuevas | Duplicación: 2,2 % (3k líneas nuevas); 15 incidencias de mantenibilidad ç | ![Métricas Sonar tras el cambio en PropertyForm](../ai/assets/coverage_mejorada_decimoquinta_vez.png) |
| 22/12/2026 | `feat/11-Finalizar-frontend` | SonarQube — análisis tras reubicar los constructores de `Usuario` (`java:S1213`) | 83,3 % | 820 nuevas | Duplicación: 2,2 %, 9 incidencias abiertas de mantenibilidad  | ![Métricas Sonar tras reubicar los constructores de Usuario](../ai/assets/coverage_mejorada_low_impact_1.png) |
| 22/12/2026 | `feat/11-Finalizar-frontend` | SonarQube — análisis tras acercar la declaración de `extension` a su uso en `PropertyImageStorageService.store` (`java:S1941`) | 83,3 % | 820 nuevas | Duplicación: 2,2 %;  8 incidencias abiertas de mantenibilidad | ![Métricas Sonar tras el cambio en PropertyImageStorageService](../ai/assets/coverage_mejorada_low_impact_2.png) |
| 22/12/2026 | `feat/11-Finalizar-frontend` | SonarQube — análisis tras reubicar `tenant` y `property` en `ReservationService.request` (`java:S1941`) | 83,3 % | 820 nuevas | Duplicación: 2,2%; 7 incidencias abiertas de mantenibilidad | ![Métricas Sonar tras el cambio en ReservationService](../ai/assets/coverage_mejorada_low_impact_3.png) |
| 22/12/2026 | `feat/11-Finalizar-frontend` | SonarQube — Overall Code tras reubicar `property` después de la comprobación de solapamientos en `ReservationService.request` (`java:S1941`) | 83,3 % | 820 nuevas | Duplicación: 2,2 %; 6 incidencias abiertas de mantenibilidad | ![Métricas Sonar tras reubicar property en ReservationService](../ai/assets/coverage_mejorada_low_impact_4.png) |
| 22/12/2026 | `feat/11-Finalizar-frontend` | SonarQube — Overall Code tras reubicar las declaraciones en `WishlistService.toggle` (`java:S1941`) | 83,3 % | 821 nuevas | Duplicación: 2,2 %; 4 incidencias abiertas de mantenibilidad | ![Métricas Sonar tras reubicar las declaraciones en WishlistService](../ai/assets/coverage_mejorada_low_impact_5.png) |
| 22/12/2026 | `feat/11-Finalizar-frontend` | SonarQube — Overall Code tras reubicar la obtención de `propietario` en `PropertyController.createProperty` (`java:S1941`) | 83,3 % | 821 nuevas | Duplicación: 2,2 %; 3 incidencias abiertas de mantenibilidad | ![Métricas Sonar tras reubicar propietario en PropertyController](../ai/assets/coverage_mejorada_low_impact_6.png) |
| 22/12/2026 | `feat/11-Finalizar-frontend` | SonarQube — Overall Code tras simplificar el patrón del código postal en `PropertyForm` y `property-form.html` (`java:S66353`) | 83,3 % | 821 nuevas | Duplicación: 2,2 %; 2 incidencias abiertas de mantenibilidad | ![Métricas Sonar tras simplificar el patrón del código postal](../ai/assets/coverage_mejorada_low_impact_7.png) |
| 22/12/2026 | `feat/11-Finalizar-frontend` | SonarQube — Overall Code tras añadir copias defensivas de `images` en `PropertyForm` (`java:S2384`) | 83,3 % | 821 nuevas | Duplicación: 2,2 %; 0 incidencias abiertas de mantenibilidad | ![Métricas Sonar tras añadir copias defensivas a las imágenes del formulario](../ai/assets/coverage_mejorada_final.png) |