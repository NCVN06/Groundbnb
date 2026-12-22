# TEST_PLAN — Plan de Pruebas del Proyecto



> **Ingeniería del Software II · Laboratorio 2026-2027**  

> Este documento recoge la estrategia global de pruebas del proyecto y se actualiza progresivamente durante las sesiones S6–S8 y el resto del desarrollo.

>

> **Es un único documento para todo el proyecto.** No debe duplicarse por cada issue, historia de usuario o prueba. Los casos y pruebas relevantes se registran de forma resumida en las tablas y solo se documentan con mayor detalle cuando exista una decisión, carencia, defecto o evidencia especialmente significativa.

>

> El objetivo no es maximizar el número de tests ni alcanzar un porcentaje aislado de cobertura, sino comprobar comportamientos relevantes mediante pruebas comprensibles, reproducibles y capaces de detectar defectos.



---



## 1. Identificación




**Equipo / empresa:**  Groundbnb \
**Repositorio:** github.com/NCVN06/Groundbnb \
**Versión del documento:** 0.8  \
**Responsable de mantener el plan:** Pedro Jesús \
**Sprint / iteración actual:** 10  \
**Última actualización:** 20/12/2026


---



## 2. Estrategia general de pruebas



### Objetivo



> Indicar brevemente qué pretende conseguir el equipo con las pruebas automatizadas y qué comportamientos considera prioritario proteger.



### Prioridades actuales



Flujos funcionales críticos.
Reglas de negocio relevantes.
Validaciones y errores controlados.
Persistencia y consultas significativas.
Comportamientos propensos a fallo.
Funcionalidades modificadas o susceptibles de regresión.


### Tipos de prueba utilizados



| Tipo | Cuándo se utiliza | Ejemplos en el proyecto |
|---|---|---|
| Unitaria | Para comprobar una clase, método o regla de negocio de forma aislada | FP-01 |
| Integración | Para comprobar la colaboración entre varios componentes o con persistencia | FP-02 |
| Web / controlador | Para comprobar rutas, formularios o respuestas cuando aporte valor |  |



> El equipo no tiene que utilizar todos los tipos de prueba en todas las funcionalidades. Debe seleccionar el nivel de prueba adecuado al comportamiento que quiere proteger.



---



## 3. Funcionalidades y comportamientos prioritarios



> Registrar aquí los principales flujos o comportamientos que el equipo considera relevantes para probar. No es necesario incluir todas las issues del proyecto.



| ID | Funcionalidad / comportamiento | Issue o requisito relacionado | Motivo de prioridad | Estado de pruebas |
|---|---|---|---|---|
| FP-01 | Alta de prioridades propiedades  | 13 | Comprobar la funcionalidad básica de creación de propiedades | Cubierto |
| FP-02 | Buscar propiedades | 11 | Comprobar la recuperación de información con mediante la funcionalidad de búsqueda | Cubierto  |
| FP-03 | Inicializar programa con datos cargados | 35 | Comprobar que la web muestre las propiedades | Cubierto  |
| FP-04 | Gestionar la lista de deseos | 21 | Proteger el guardado y retirada de favoritos, su autorización y la integridad de sus relaciones | Cubierto |
| FP-05 | Aplicar filtros avanzados a la búsqueda de propiedades | 19 | Proteger la combinación de criterios, la validación del rango de precios y los resultados sin consulta textual | Cubierto |
| FP-06 | Reservar propiedades y gestionar solicitudes | 20 | Proteger el pago simulado, la disponibilidad, las decisiones del propietario y la devolución simulada | En progreso |




---



## 4. Catálogo de casos de prueba



> Los casos se diseñan primero en lenguaje natural. Después, cuando proceda, se automatizan con JUnit.



| ID | Funcionalidad | Criterio protegido | Tipo de caso | Entrada / situación | Resultado esperado | Prioridad |
|---|---|---|---|---|---|---|
| CP-01 | FP-01 | Las propiedades deben tener un nombre, una descripción, su dirección, el precio por noche y las comodidades que ofrece. | Válido | Rellenamos los campos con valores validos para crear una propiedad  | Se crea la propiedad | Alta |
| CP-02 | FP-01 | Deben tener un nombre, una descripción, su dirección, el precio por noche y las comodidades que ofrece | Inválido | Rellenamos los campos con valores incorrectos al crear la vivienda | El sistema informa que los datos introducidos no son correctos | Alta |
| CP-03 | FP-02 | El sistema debe devolver y mostrar el listado de propiedades resultantes que coincidan con la búsqueda
 | Valido | Introducimos los datos de una propiedad que existe en la base de datos | Se recupera la información de la propiedad | Alta |
| CP-04 | FP-03 | El sistema debe mostrar al menos cinco propiedades en la pestaña de inicio de la aplicción
 | Regresión | Hay datos cargados en la base de datos | Se recupera la información | Baja |
| CP-05 | FP-01 | Las propiedades deben tener un precio por noche
 | Valido | Introducimos un valor valido en el campo de precio por noche | Se crea la propiedad | Alta |
| CP-06 | FP-01 | Las propiedades deben tener un precio por noche
 | Limite | Introducimos un valor limite en el campo de precio por noche | Se crea la propiedad | Media |
| CP-07 | FP-01 | Las propiedades deben tener un precio por noche
 | Invalido | Introducimos un valor invalido en el campo de precio por noche | No se crea la propiedad | Alta |
| CP-08 | FP-01 | Las propiedades pueden tener de manera opcional una dirección extendida 
 | Valido | Introducimos los datos en los campos opcionales de dirección | Se crea la propiedad | Media |
| CP-09 | FP-04 | Guardar sin login abre las opciones de acceso y registro | Inválido | Un visitante pulsa el favorito de una propiedad | Se muestra el modal y no se persiste ningún favorito | Alta |
| CP-10 | FP-04 | Un inquilino autenticado puede guardar una propiedad | Válido | El inquilino pulsa el botón de favorito | Se crea la relación y el icono queda marcado | Alta |
| CP-11 | FP-04 | Pulsar de nuevo elimina el favorito | Válido | El inquilino pulsa el botón de una propiedad ya guardada | Se elimina solo la relación; la propiedad y la cuenta permanecen | Alta |
| CP-12 | FP-04 | Solo los inquilinos autenticados pueden gestionar favoritos | Inválido | Un visitante o propietario solicita las rutas de lista de deseos | El servidor responde con 401 o 403 y no modifica datos | Alta |
| CP-13 | FP-04 | No se muestran referencias a propiedades eliminadas | Regresión | Se elimina una propiedad guardada | Su relación desaparece y la lista no devuelve el inmueble | Alta |
| CP-14 | FP-04 | No puede repetirse una combinación usuario-propiedad | Inválido | Se intenta persistir dos veces la misma combinación | La base de datos rechaza el duplicado y conserva una sola relación | Alta |
| CP-15 | FP-04 | El login devuelve al usuario al inmueble seleccionado | Regresión | Un visitante inicia sesión desde el modal | Regresa a la tarjeta original sin guardar automáticamente | Alta |
| CP-16 | FP-04 | Cada inquilino consulta exclusivamente sus favoritos | Válido | Dos inquilinos guardan propiedades distintas | Cada lista contiene únicamente las propiedades de su dueño | Alta |
| CP-17 | FP-05 | Se pueden combinar texto, rango de precio, tipo y comodidades | Válido | Se envían varios filtros que identifican una propiedad | Solo se muestran propiedades que cumplen todos los criterios | Alta |
| CP-18 | FP-05 | Los filtros avanzados se pueden aplicar sin texto y se ofrece limpiarlos | Válido | Se aplica un filtro de precio sin indicar ciudad o nombre | Se muestran las coincidencias, no aparece el aviso de búsqueda vacía y se muestra el enlace para limpiar filtros | Alta |
| CP-19 | FP-05 | El precio máximo no puede ser menor que el mínimo | Inválido | Se envía un mínimo de 100 y un máximo de 50 | Se muestra un error de validación y no se listan propiedades | Alta |
| CP-20 | FP-05 | El precio mínimo no puede ser negativo | Inválido | Se envía un precio mínimo de -1 | Se muestra un error de validación | Alta |
| CP-21 | FP-06 | Una reserva inmediata se confirma con el importe calculado por noche | Válido | Un inquilino elige fechas y método de pago | Se crea la reserva confirmada con el importe correspondiente | Alta |
| CP-22 | FP-06 | Una solicitud pendiente bloquea fechas solapadas y el rechazo devuelve el pago | Válido / conflicto | Un propietario rechaza una solicitud pendiente tras un intento solapado | Se rechaza, queda registrada la devolución simulada y el periodo se libera | Alta |
| CP-23 | FP-06 | La fecha de salida debe ser posterior a la de entrada | Inválido | Se envía una fecha de salida anterior a la fecha de entrada | El formulario vuelve a mostrarse con un mensaje y no se crea la reserva | Alta |
| CP-24 | FP-06 | Las fechas ocupadas por reservas pendientes o confirmadas no se pueden seleccionar | Integración / Web | Se consulta la disponibilidad de una propiedad con una reserva activa | El calendario recibe como no disponibles las noches reservadas | Alta |
| CP-25 | FP-06 | El pago correcto muestra confirmación y el inquilino puede consultar sus reservas | Válido / autorización | Un inquilino completa una reserva; un propietario intenta abrir su listado | Se muestra el éxito y el listado del inquilino; el propietario recibe 403 | Alta |



### Convención



**Válido:** comprueba comportamiento esperado con datos correctos. \
**Inválido:** comprueba que una entrada o situación incorrecta se trata de forma controlada. \
**Límite:** comprueba valores frontera o casos especialmente sensibles. \
**Regresión:** protege un comportamiento ante cambios futuros. 


---



## 5. Particiones de equivalencia y valores límite



> Utilizar esta sección únicamente en los comportamientos donde estas técnicas aporten valor. No es necesario rellenarla para cada prueba.



### Particiones de equivalencia



| Dato / condición | Partición válida | Partición inválida | Casos asociados |
|---|---|---|---|
| Precio por noche | 50.00 | 0.00 | CP-05  | 


### Valores límite



| Dato / condición | Valores límite relevantes | Comportamiento esperado | Casos asociados |
|---|---|---|---|
| Precio por noche | 0.01 | Se acepta el valor introducido | CP-06 |




---



## 6. Pruebas automatizadas implementadas



> Relacionar los casos diseñados con las pruebas JUnit existentes. Una prueba puede cubrir uno o varios casos relacionados si está justificado.



| ID caso | Clase / método JUnit | Tipo | Comportamiento protegido | Estado |
|---|---|---|---|---|
| CP-01 | `PropertyRegistrationTests.shouldCreatePropertyWhenDataIsValid` | Integración | Registra y persiste una propiedad con datos válidos | Implementada |
| CP-02 | `PropertyRegistrationTests.shouldRejectPropertyWhenDataIsInvalid` | Integración | Rechaza un formulario incompleto y no crea una propiedad | Implementada |
| CP-03 | `PropertySearchTests.shouldReturnPropertyWhenExists` | Integración / Web | Recupera la propiedad coincidente y excluye propiedades que no coinciden | Implementada |
| CP-04 | `InitialPropertyDataLoaderTests.loadsAtLeastFivePropertiesOnStartup` | Web | Muestra el catalogo de ejemplo en la web | Implementada |
| CP-05 | `PropertyPricePerNight.shouldAcceptPricePerNightWhenDataIsValid` | Unitaria | Registra una propiedad con un valor valido | Implementada |
| CP-06 | `PropertyPricePerNight.shouldAcceptPricePerNightWhenDataIsLimitValue` | Unitaria | Registra una propiedad con un valor límite | Implementada |
| CP-07 | `PropertyPricePerNight.shouldRejectPricePerNightWhenDataIsInvalid` | Unitaria | Introduce un valor invalido en precio por noche |
| CP-08 | `PropertyAddresTest.shouldReturnPropertyWhenExists` | Integración | Registra una propiedad con una dirección extendida | Implementada |
| CP-09 | `WishlistControllerTests.anonymousCatalogShowsLoginRegistrationModal`, `anonymousUserCannotToggleOrOpenWishlist` | Web / integración | Muestra el modal y bloquea modificaciones anónimas en el servidor | Implementada |
| CP-10 | `WishlistServiceTests.tenantCanAddPropertyToWishlist`, `WishlistControllerTests.tenantCanAddFavoriteAndIconChangesState` | Integración / Web | Persiste el favorito y representa el icono marcado | Implementada |
| CP-11 | `WishlistServiceTests.togglingFavoriteAgainRemovesOnlyWishlistItem`, `WishlistControllerTests.tenantCanRemoveFavoriteFromCatalog` | Integración / Web | Elimina únicamente la relación de favorito | Implementada |
| CP-12 | `WishlistServiceTests.ownerCannotUseWishlistService`, `WishlistControllerTests.ownerCannotToggleOrOpenWishlist` | Integración / Web | Aplica la autorización tanto en servicio como en controlador | Implementada |
| CP-13 | `WishlistServiceTests.deletingPropertyRemovesItsWishlistItems` | Integración | Elimina las relaciones al dar de baja la propiedad | Implementada |
| CP-14 | `WishlistServiceTests.duplicateUserPropertyCombinationCannotBePersisted` | Integración | Comprueba la restricción única real de la base de datos | Implementada |
| CP-15 | `AccountControllerTests.loginReturnsTenantToSelectedProperty`, `registrationPreservesSelectedPropertyForLogin` | Web | Conserva la propiedad de retorno durante autenticación y registro | Implementada |
| CP-16 | `WishlistServiceTests.wishlistsAreIsolatedBetweenTenants`, `WishlistControllerTests.wishlistPageShowsOnlyAuthenticatedTenantFavorites` | Integración / Web | Aísla las listas de deseos por inquilino | Implementada |
| CP-17 | `PropertySearchTests.advancedFiltersCanBeCombined` | Integración / Web | Combina consulta textual, precio mínimo y máximo, tipo y comodidad | Implementada |
| CP-18 | `PropertySearchTests.advancedFiltersWithoutTextQueryAreApplied` | Integración / Web | Aplica filtros sin consulta textual, omite el aviso de búsqueda vacía y muestra el enlace para limpiar | Implementada |
| CP-19 | `PropertySearchTests.maximumPriceBelowMinimumShowsValidationError` | Integración / Web | Rechaza un rango de precio imposible y no muestra propiedades | Implementada |
| CP-20 | `PropertySearchTests.negativePriceShowsValidationError` | Integración / Web | Rechaza un precio mínimo negativo | Implementada |
| CP-21 | `ReservationServiceTests.immediateBookingIsConfirmedAndUsesNightlyPrice` | Integración | Confirma automáticamente y calcula el importe total | Implementada |
| CP-22 | `ReservationServiceTests.pendingRequestBlocksOverlappingDatesAndRejectionRefundsPayment` | Integración | Bloquea el solapamiento y registra devolución al rechazar | Implementada |
| CP-23 | `ReservationServiceTests.checkoutDateBeforeCheckinReturnsToFormWithErrorMessage` | Integración / Web | Rechaza fechas inconsistentes y devuelve el mensaje al formulario | Implementada |
| CP-24 | `ReservationServiceTests.reservedDatesAreReturnedAsUnavailable` | Integración / Web | Expone las fechas ocupadas para deshabilitarlas en el calendario | Implementada |
| CP-25 | `ReservationServiceTests.validReservationReturnsToPropertyDetailsWithSuccessMessage` | Integración / Web | Confirma el pago y redirige al listado de reservas del inquilino | Implementada |



### Criterios de diseño



Las pruebas implementadas deberían, cuando resulte aplicable:



seguir una estructura comprensible **Arrange – Act – Assert**;
tener nombres descriptivos;
utilizar datos de prueba claros;
contener aserciones significativas;
comprobar un objetivo entendible;
fallar cuando se rompe el comportamiento protegido;
evitar dependencias innecesarias de detalles internos;
ser repetibles desde Maven.


---



## 7. Revisión de calidad de las pruebas



> Esta sección sirve para revisar el conjunto de pruebas, no para crear una ficha por cada test.



### Checklist general



- [x] Las pruebas están relacionadas con requisitos, criterios o comportamientos relevantes. 
- [x] Existen casos válidos, inválidos y límite cuando corresponda. 
- [x] Las aserciones comprueban resultados significativos. 
- [x] Las pruebas pueden fallar ante defectos reales relacionados con el comportamiento protegido. 
- [X] No existen pruebas vacías o que siempre pasen. 
- [X] No se mezclan demasiados objetivos no relacionados en una misma prueba. 
- [X] Se han detectado y corregido pruebas frágiles cuando ha sido necesario. 
- [X] El equipo comprende qué protege cada prueba relevante. 
- [X] Las pruebas pueden ejecutarse de forma reproducible con Maven. 

### Pruebas frágiles, débiles o poco significativas detectadas



| Prueba | Problema detectado | Decisión | Estado |
|---|---|---|---|
| CP-01 | No puede comprobr valores límite ni negativos  | Dividir | Resuelto |

| CP-01 | No comprueba los parametros opcionales | Dividir | Resuelto |



---



## 8. Defecto deliberado — Evidencia S6



> Durante S6 el equipo debe introducir de forma controlada al menos un defecto para comprobar si una prueba es capaz de detectarlo.



**Prueba seleccionada:** (src/main/test/java/es/uclm/rental_platfom/InitialPropertyDataLoaderTests.java) \
**Comportamiento protegido:** Comprobar que la persistencia simulada funciona creando 5 propiedades al arrancar el programa. \ 
**Defecto introducido:** Crear solo 4 propiedades en vez de 5. \
**Resultado esperado:**  Debe fallar al realizar la comprobación "assertTrue(homes=>5)". \
**¿La prueba falló?:** Sí. ![Ver captura de los resultados](./assets/DefectoDeliberado.png) \
**Corrección realizada:** Implementar nuevamente la propiedad eliminada. \
**Resultado después de corregir:**  BUILD SUCCESS \


### Evidencia de ejecución



```powershell

.\mvnw.cmd test

.\mvnw.cmd verify

```



**Resultado antes del defecto:** BUILD SUCCESS \
**Resultado con el defecto:**  BUILD FAILURE \
**Resultado tras la corrección:**  BUILD SUCCESS \


> La finalidad no es romper el proyecto sin motivo, sino demostrar que la prueba puede detectar el defecto que afirma proteger.



---



## 9. Ejecución reproducible del conjunto de pruebas



### Comandos de referencia



```powershell

.\mvnw.cmd test

.\mvnw.cmd verify

```



### Estado actual



- [X] El conjunto de pruebas puede ejecutarse desde Maven. 
- [X] El build completo finaliza correctamente. 
- [X] Los fallos existentes están identificados y documentados. 
- [X] No existen pruebas deshabilitadas o eliminadas únicamente para obtener un build verde. 
 

### Última ejecución



**Fecha:** 28-11-2026  \
**Resultado:**  BUILD SUCCESS \
**Incidencias:**  Ninguna 

---



## 10. Verificación y relación con cobertura y calidad



> Esta sección se completa progresivamente durante S7 y S8.

>

> **Importante:** la cobertura y Sonar aportan evidencias complementarias, pero no sustituyen el diseño de buenos casos de prueba. El **Hito 2** se cierra en **S7** con pruebas y verificación automatizada; Sonar pertenece a la dimensión de **Calidad** y prepara información para el mantenimiento posterior.



### 10.1 Verificación — S7 · Maven y Surefire



> Registrar aquí la evidencia mínima de que el conjunto de pruebas puede ejecutarse de forma reproducible fuera del IDE.



**Fecha de verificación:**  28-11-2026 \
**Rama / commit verificado:**  feat/04-Verificacion-automatizada \
**Comandos ejecutados:** 


```powershell

.\mvnw.cmd test

.\mvnw.cmd verify

```



**Resultado de `test`:**  BUILD SUCCESS \
**Resultado de `verify`:**  BUILD SUCCESS \
**Número de tests ejecutados:**  14 \
**Fallos o errores relevantes:**  0 \
**Informe Surefire revisado:** `target/surefire-reports/`  
**Evidencia / enlace:**  

| Evidencia | Enlace |
|---|---|
| Comando `test` | [Ver captura de los resultados](./assets/VerificacionMavenSurefireTest.png) |
| Comando `verify` | [Ver captura de los resultados](./assets/VerificacionMavenSurefireVerify.png) |

### 10.2 Cobertura — S7 · JaCoCo



**Informe generado:** `target/site/jacoco/index.html`  \
**Cobertura observada de forma global:**  97% \
**Clase / paquete / comportamiento revisado:** RentalPlatformApplication.java \
- **Ramas o casos relevantes no ejercitados:**
  - Rama main(String[] args): ejecuta el Spring Boot. No se ejecuta en ls pruebas


**Conclusion:** Se ha logrado la cobertura esperada, el 3% restante corresponde a ramas no ejercitadas 



> No se exige perseguir un porcentaje concreto por sí mismo. La cobertura debe interpretarse en relación con comportamientos, requisitos, casos de prueba y riesgos reales.



### 10.3 Interpretación y decisión — S7



> La cobertura debe provocar una decisión técnica explícita, aunque la decisión sea no añadir ninguna prueba.



**Carencia o riesgo detectado:**  No se prueba el main en RentalPlatformApplication.java \
**Caso(s) del plan afectados:**  Ninguno \
**Decisión:** Justificar no cobertura  \
**Cambio realizado:**  Ninguno \
**Motivo:**  El metodo main ejecuta la aplicación spring boot, con el comando verify no se ejecuta el spring boot \
**Resultado tras repetir `test` / `verify`:**  \
**Relación con AI-02, si procede:**  \
**Evidencia / enlace:**  


### 10.4 Sonar — S8 · Contexto para nuevas necesidades de prueba



Problemas o incidencias que sugieren añadir o revisar pruebas:
  - 
    No se ha observado ninguna incidencia. SonarQube no informa de ninguna incidencia que jacoco no haya observado y se haya justificado antes.
  -



Pruebas añadidas o modificadas como consecuencia del análisis de calidad:
  - 
    Los tests no se modifican ya que la cobertura actual no requiere de ninguna modificación.
  -



> **La cobertura no se interpreta como un objetivo aislado.** Debe relacionarse con requisitos, casos de prueba, defectos que se pretende detectar y zonas relevantes del código.



---



## 11. Pendientes y evolución del plan



| Pendiente / mejora | Motivo | Prioridad | Responsable | Estado |
|---|---|---|---|---|
| Verificar en navegador el desplazamiento condicional al catálogo | MockMvc comprueba el destino `#results` y la configuración del formulario, pero no ejecuta `home-search.js` ni verifica el comportamiento del navegador con filtros válidos o inválidos | Media |  | Pendiente |
| Añadir una prueba para el precio máximo negativo | La prueba automatizada cubre el precio mínimo negativo, aunque el controlador también valida el máximo | Media |  | Pendiente |
|  |  |  |  | Pendiente |



El plan debe actualizarse cuando:



se incorporen nuevas funcionalidades relevantes;
cambien criterios o reglas de negocio;
se detecten defectos significativos;
se añadan o eliminen pruebas importantes;
se detecten pruebas frágiles;
JaCoCo muestre zonas relevantes no ejercitadas;
la verificación S7 produzca una decisión sobre añadir, mejorar o justificar pruebas;
Sonar revele nuevas necesidades de verificación;
cambie la estrategia de pruebas del equipo.


---



## 12. Resumen del estado de pruebas



> Completar en 3–5 líneas y mantenerlo actualizado.



**Principales comportamientos protegidos:**  Creación y búsqueda normal y avanzada de propiedades, carga inicial, favoritos y reserva con disponibilidad y gestión por el propietario \
**Pruebas automatizadas relevantes:**  CP-01, CP-03, CP-17 a CP-25 y CP-09 a CP-16 \
**Carencias actuales:**  El desplazamiento condicional no tiene cobertura automatizada y el precio máximo negativo no tiene un caso específico \
**Próxima prioridad de pruebas:**  Verificar el desplazamiento en navegador, precio máximo negativo y el flujo web completo de creación/decisión de reserva \
**Estado general:**  En progreso
