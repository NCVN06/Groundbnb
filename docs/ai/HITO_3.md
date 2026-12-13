# AI-03 — Hito 3 · Mantenimiento de la calidad con IA agéntica

> **Ingeniería del Software II · Laboratorio 2026-2027**
>
> Esta ficha documenta el **Hito 3 de IA agéntica**, centrado en una intervención de mantenimiento de la calidad sobre código existente.
>
> El hito parte de la **línea base de calidad y las incidencias priorizadas en S8**, se desarrolla principalmente durante **S9 (mantenimiento, evolución y refactorización)** y deja evidencias preparadas para su **auditoría y cierre en S10**.
>
> El objetivo no es “poner Sonar en verde”, sino demostrar que el equipo **selecciona un problema real, realiza un diagnóstico humano previo, contrasta después la propuesta del agente, aprueba conscientemente una intervención, la verifica mediante regresión y compara evidencias antes/después**.

---

## 1. Identificación

- **Equipo / empresa:** Groundbnb  
- **Integrantes:** Ángel Leonardo Curiel Cañizalez, Pablo Dalda Sánchez, Pedro Jesús de los Reyes Cabañas, Nuria Sanhonorato Ruiz y Nicolás Carlos Vladila Nastasoiu.
- **Repositorio:** https://github.com/NCVN06/Groundbnb
- **Rama de trabajo:** 05-Calidad-con-SonarQube. 
- **Commit / versión de partida:** 0633429
- **Problema de calidad / deuda / issue seleccionada:** Constructor has 8 parameters, which is greater than 7 authorized.  
- **Regla Sonar, métrica o referencia asociada, si procede:** java:S107  
- **Quality Profile activo:** Perfil_AlquilaYa
- **Quality Gate aplicado:** PlayTime-Code-Gate  
- **Responsable principal del Hito 3:** Pablo Dalda Sánchez
- **Participantes y contribución de cada uno:** **Pablo Dalda Sánchez:** creación token para SonarQube, AGENTS.md y documentación; **Pedro Jesús de los Reyes Cabañas:** Documentación TEST_PLAN.md y QUALITY_PLAN.md; **Nicolás Carlos Vladila Nastasoiu:** Supervisión, implementación de cambios y documentación.

---

## 2. Punto de partida y selección del objetivo

> Completar antes de pedir al agente una propuesta de intervención.

### Evidencia de partida

- **Referencia en `docs/quality/QUALITY_PLAN.md`:** Sección de Línea base SonarQube e Incidencias priorizadas. 
- **Línea base Sonar utilizada: Análisis inicial del proyecto Groundbnb**  
- **Fecha del análisis:** 02/12/2026  
- **Rama / commit analizado:** 05-Calidad-con-SonarQube
- **Quality Profile activo:** Perfil_AlquilaYa 
- **Reglas relevantes del Quality Profile relacionadas con el problema seleccionado:**  
- **Quality Gate aplicado:** PlayTime-Code-Gate
- **Estado del Quality Gate:** PASS
- **Condición(es) del Quality Gate relevantes para el análisis, si procede:**  
- **Métrica, issue o deuda relevante:** java:S107
- **Archivo / componente afectado:** `Property.java`, `PropertyService.java`, `PropertyForm.java`, `PropertyRegistrationTests.java`  

### Motivo de selección

- **Qué problema se observa:** Un método de la capa de servicio (`PropertyService.java`) recibe 8 parámetros individuales sueltos, superando el umbral de 7 parámetros establecido por la regla `java:S107` de SonarQube (mientras que la misma regla en el constructor de `Property.java` se ha justificado y aceptado como deuda al tratarse de una entidad de dominio sin lógica). 
- **Por qué es relevante para el producto:** Mejora la mantenibilidad, legibilidad y facilidad de evolución del código en la capa de negocio, evitando errores al invocar el método con múltiples parámetros del mismo tipo o al añadir nuevos atributos de propiedad en el futuro. 
- **Por qué se prioriza ahora:** Porque afecta directamente a la lógica de servicio principal de gestión de propiedades y permite aplicar una refactorización preventiva/perfectiva limpia antes de ampliar funcionalidades.  
- **Qué impacto puede tener si no se trata:** Aumenta la carga cognitiva al mantener el servicio, dificulta las pruebas unitarias y eleva el riesgo de intercambiar argumentos por error cuando se modifique la firma del método.
- **Por qué su alcance es adecuado para el Hito 3:** Es un problema acotado a un método concreto de `PropertyService.java` y sus llamadas directas, no requiere añadir funcionalidad nueva, permite contrastar alternativas y su efecto es verificable con los tests existentes y un nuevo análisis de SonarQube.  

### Comprensión de Quality Profile y Quality Gate

> El equipo debe identificar y comprender la configuración de calidad que se está aplicando al proyecto. No es obligatorio modificar el Quality Profile ni el Quality Gate, pero sí saber interpretar su función y justificar cualquier cambio realizado.

- **Quality Profile activo:** Perfil_AlquilaYa 
- **Lenguaje(s) al que se aplica:** Java
- **Reglas relevantes activas para el problema seleccionado:** java:S107 
- **¿Se ha revisado alguna regla concreta del perfil?:** Sí.
- **Regla(s) revisada(s) y motivo:** Se ha revisado `java:S107` para distinguir entre su aparición en el constructor de la entidad `Property.java` (donde solo asigna campos del dominio y se decide aceptar la deuda) y su aparición en `PropertyService.java` (donde sí conviene encapsular los parámetros de entrada en un objeto de datos para mejorar la mantenibilidad).  
- **Quality Gate aplicado:** PlayTime-Code-Gate
- **Condición(es) principales del Quality Gate:** Umbrales mínimos de cobertura, duplicación de código y ausencia de incidencias bloqueantes/críticas sobre el código analizado.
- **Estado del Quality Gate en la línea base:** PASS  
- **¿Qué condición ha fallado, si procede?:** Ninguna, está en PASS  
- **Interpretación del equipo:** Que el Quality Gate esté en `PASS` no significa que el código esté libre de deuda técnica. SonarQube detecta 5 *Code Smells* de mantenibilidad que el equipo debe evaluar con criterio técnico para decidir cuáles corregir y cuáles aceptar justificadamente.  
- **¿Se ha modificado el Quality Profile o el Quality Gate?:** No  
- **Si se ha modificado, qué se ha cambiado y por qué:**  No aplica

> **Recordatorio:** el **Quality Profile** define qué reglas se aplican al análisis; el **Quality Gate** define qué condiciones debe cumplir el resultado para considerarse aceptable. No deben modificarse únicamente para “obtener verde”.

### Comprobación de que es un buen candidato

- [x] Está respaldado por una evidencia real de calidad.
- [x] La causa puede localizarse y comprenderse.
- [x] El cambio previsto tiene un alcance acotado.
- [x] No exige añadir funcionalidad innecesaria.
- [x] Requiere una decisión técnica justificable.
- [x] Su efecto puede comprobarse mediante pruebas.
- [x] Permite comparar evidencia de calidad antes/después.

---

## 3. Diagnóstico humano previo

> Esta sección debe completarse **antes de solicitar el análisis del agente**.

### Comprensión del problema

- **Qué significa la issue / métrica / deuda:** La regla `java:S107` de SonarQube advierte que un método en `PropertyService.java` recibe 8 parámetros individuales, superando el límite máximo recomendado de 7 parámetros para mantener el código legible y adaptable.
- **Causa probable:** Durante la implementación inicial del alta o actualización de propiedades, se pasaron todos los atributos del formulario como argumentos sueltos desde el controlador hacia la capa de servicio en lugar de agruparlos en un objeto de transferencia o comando.
- **Código o responsabilidades implicadas:** La firma del método en `PropertyService.java`, las invocaciones realizadas desde la capa web (`PropertyController`) y las llamadas directas desde las clases de prueba (`PropertyRegistrationTests` y resto de tests de servicio).
- **Comportamiento funcional que debe conservarse:**  Las validaciones de negocio, la creación y persistencia de la entidad `Property` en base de datos, los códigos de respuesta HTTP/redirecciones y los mensajes de error ante datos inválidos deben mantenerse exactamente iguales.
- **Riesgo técnico actual:** Alta carga cognitiva al leer o invocar el método, riesgo elevado de intercambiar el orden de parámetros del mismo tipo sin que el compilador lo detecte, y acoplamiento rígido en la firma del servicio ante cualquier atributo nuevo de las propiedades.
- **Impacto estimado en mantenibilidad / fiabilidad / seguridad / otro:** Impacto directo en **mantenibilidad** y **adaptabilidad** 

### Alternativas consideradas por el equipo

|             Alternativa               |        Ventajas      |Inconvenientes / riesgos|  Verificación necesaria |
|---|---|---|---|
| **Alternativa 1: Encapsular los parámetros en un objeto de datos / DTO (p. ej. `PropertyData` o `CreatePropertyCommand`)** | Reduce la firma del método a 1 parámetro claro; elimina el riesgo de confundir el orden de varios `String`; facilita añadir campos futuros sin romper firmas. | Requiere crear una clase/record auxiliar y actualizar las llamadas en el controlador y los tests existentes. | Ejecutar `./mvnw.cmd clean verify` para comprobar que todos los tests unitarios y de integración siguen en verde y verificar en SonarQube que desaparece `java:S107`. |
| **Alternativa 2: Reutilizar directamente el formulario web (`PropertyForm`) como parámetro del servicio** | No requiere crear ninguna clase nueva; cambio rápido y con pocas líneas modificadas. | Acopla la capa de negocio (`service`) con una clase de presentación/validación web (`web`), rompiendo la separación de responsabilidades de la arquitectura. | Ejecutar `./mvnw.cmd clean verify` y revisar en el `diff` que no se introducen dependencias circulares entre paquetes. |
| **Alternativa 3: Aceptar la deuda y no modificar el método (posponer)** | Riesgo cero de introducir regresiones funcionales inmediatas; no requiere cambiar llamadas ni tests. | Mantiene el Code Smell *Major* en la capa de servicio y perpetúa una firma difícil de mantener cuando crezca el modelo de propiedades. | Documentar la justificación en `QUALITY_PLAN.md` y el registro de incidencias. |

### Propuesta humana inicial

1.  Crear un objeto inmutable ligero (record o clase DTO en el paquete de servicio/dominio, como `PropertyInput` o `CreatePropertyRequest`) que agrupe los 8 atributos necesarios para registrar la propiedad.
2.  Refactorizar la firma del método en `PropertyService.java` para que reciba dicho objeto en lugar de los 8 parámetros sueltos, manteniendo intacta la lógica interna de creación y persistencia.
3.  Actualizar las llamadas en el controlador web y en las clases de test existentes (`PropertyRegistrationTests`, etc.), asegurando que se conservan todas las aserciones y casos de prueba sin añadir funcionalidad nueva.

**Alternativa preferida inicialmente:**  Alternativa 1

**Justificación:** Es menos complicado y mantenemos las responsabilidades.

---

## 4. Contexto proporcionado al agente

- [x] Repositorio abierto.
- [x] Rama correcta.
- [x] `AGENTS.md` y skills aplicables.
- [x] `docs/quality/QUALITY_PLAN.md`.
- [x] Evidencia de Sonar / issue / métrica seleccionada.
- [x] Quality Profile activo y reglas relevantes.
- [x] Quality Gate aplicado y condición(es) relevantes.
- [x] Código afectado y contexto necesario.
- [x] Pruebas existentes relacionadas.
- [x] Diagnóstico humano ya realizado.

**Herramienta / agente:** Codex 
**Entorno:**  Visual Studio Code con GitHub Copilot
**Modelo, si procede:** Auto  

### Prompt principal

```text
[Incluir el prompt utilizado o una versión resumida fiel.]
```

Analiza este objetivo de mantenimiento aplicando la skill de calidad definida en AGENTS.md:

- Problema seleccionado: Regla java:S107 ("Method has 8 parameters, which is greater than 7 authorized") en src/main/java/es/uclm/rental_platform/service/PropertyService.java.
- Contexto y restricciones: El comportamiento funcional, validaciones y persistencia deben mantenerse intactos. No debemos modificar Property.java (cuya deuda en el constructor ya fue evaluada y aceptada por el equipo).

Sigue exactamente estos pasos:
1. Lee docs/quality/QUALITY_PLAN.md para alinear el análisis con nuestros objetivos de calidad.
2. Revisa la incidencia java:S107 e inspecciona el código afectado en PropertyService.java y sus llamadas.
3. Contrasta nuestro diagnóstico humano previo (especialmente el trade-off entre crear un DTO específico frente a reutilizar PropertyForm directamente en el servicio).
4. Propón alternativas concretas de refactorización detallando ventajas, inconvenientes y alcance.
5. Indica los riesgos técnicos y las pruebas de regresión necesarias para verificar el cambio.
6. No modifiques ningún archivo todavía.
7. Espera aprobación humana explícita antes de implementar cualquier cambio.


> El prompt debe pedir análisis y alternativas antes de modificar archivos, y debe exigir aprobación humana previa a cualquier implementación.

---

## 5. Análisis y propuesta del agente

### Interpretación del problema

- **Qué regla / problema identifica:** Regla `java:S107` en `PropertyService.java`, donde el método `createProperty` recibe ocho valores individuales para construir y persistir una entidad `Property`.
- **Por qué aparece según el agente:** Porque `createProperty` recibe ocho argumentos sueltos desde `PropertyController.java` en lugar de agrupar los datos de entrada en un objeto específico de la capa de servicio/aplicación.   
- **Impacto real que atribuye:**  Problema de **mantenibilidad**
- **Relación con el contexto del proyecto:**  La llamada de producción está en `PropertyController.java`, que ya depende del servicio manteniendo el sentido de las capas; además, el agente respeta que el constructor de `Property.java` queda fuera de esta intervención al haberse aceptado conscientemente como deuda.
- **Relación con `QUALITY_PLAN.md`:**  El Plan de Calidad prioriza la mantenibilidad, las responsabilidades acotadas, la separación entre `Controller`, `Service` y `Repository`, y la fiabilidad mediante cambios controlados, errores visibles y un *build* verificable.
- **Relación con el Quality Profile y las reglas activas:** Se analiza bajo el Quality Profile `Perfil_AlquilaYa`, manteniendo activa la regla `java:S107` para evitar firmas con exceso de parámetros en la lógica de servicio.
- **Relación con el Quality Gate, si procede:** El Quality Gate `PlayTime-Code-Gate` está en estado `PASS`, pero el agente señala que ese aprobado no elimina la deuda técnica existente y que conviene resolverla de forma controlada.

### Alternativas propuestas

| Alternativa propuesta por el agente | Ventajas | Riesgos / inconvenientes | Pruebas sugeridas |
|---|---|---|---|
| **Alternativa 1: Comando/DTO de creación dedicado (`CreatePropertyCommand` o `PropertyInput`)** | Mantiene las capas desacopladas (`Controller` → `Service`), hace explícito el contrato del servicio y evita pasar argumentos sueltos. | Añade un tipo nuevo y obliga a adaptar el controlador y los tests; además, hay que verificar en SonarQube que el nuevo objeto no genere otra incidencia `java:S107` (p. ej., por un constructor con 8 parámetros). | Ejecutar `PropertyRegistrationTests`, `PropertyAddressTests`, `PropertyPricePerNightTest`, comprobar que se persisten todos los campos con `./mvnw.cmd clean verify` y repetir SonarQube con el mismo perfil. |
| **Alternativa 2: Pasar `PropertyForm` directamente al servicio** | Requiere el menor cambio inmediato y elimina la llamada con ocho argumentos sin crear una clase adicional. | Acopla la capa de negocio (`service`) con la de presentación/validación web (`web`), invirtiendo la separación de capas establecida en `AGENTS.md` y en `QUALITY_PLAN.md` (el agente la descarta). | Ejecutar las pruebas existentes de registro y formulario (`PropertyRegistrationTests`, `PropertyAddressTests`) y `./mvnw.cmd clean verify`. |
| **Alternativa 3: Mantener la firma actual y posponer** | No introduce riesgo de regresión por refactorización y mantiene el Quality Gate actual en `PASS`. | Deja activo el *Code Smell* y el riesgo de mantenimiento en `PropertyService.java`, obligando a registrar la decisión como deuda aceptada. | Mantener la batería de pruebas actual en verde sin cambios en el código. |

### Recomendación del agente

- **Opción recomendada:** Alternativa 1: usar un objeto de entrada específico de la capa de servicio/aplicación (`CreatePropertyCommand` o `PropertyInput`), descartando reutilizar `PropertyForm`.
- **Justificación:**  Preserva la separación arquitectónica entre `web` y `service` definida en `AGENTS.md` y en `QUALITY_PLAN.md`, mantiene la validación del formulario en el controlador y conserva intacta la construcción y persistencia de `Property` (vigilando que el constructor del nuevo comando no vuelva a disparar `java:S107`).
- **Archivos que propone modificar:** `PropertyService.java` (firma de `createProperty`), el nuevo objeto de entrada (`CreatePropertyCommand` o `PropertyInput`), `PropertyController.java` (llamada al servicio y mapeo desde el formulario) y las clases de prueba afectadas (`PropertyRegistrationTests.java`, `PropertyAddressTests.java`, etc.), dejando `Property.java` intacto.
- **Pruebas / regresión que propone ejecutar:**  Verificar los tests existentes (`PropertyRegistrationTests.java`, `PropertyAddressTests.java`, `PropertyPricePerNightTest.java`) comprobando que se conservan todos los campos, validaciones, persistencia y redirecciones mediante `./mvnw.cmd clean verify`, y relanzar el análisis de SonarQube con el perfil `Perfil_AlquilaYa` para confirmar el cierre de `java:S107`.

---

## 6. Comparación humano–agente y decisión aprobada

### Comparación de los análisis

| Aspecto | Diagnóstico humano | Análisis del agente | Coincidencia / diferencia |
|---|---|---|---|
| Causa | Pasar los 8 atributos de la propiedad como argumentos sueltos desde el controlador hacia `PropertyService` en lugar de agruparlos. | El método `createProperty` en `PropertyService.java` recibe 8 valores individuales desde `PropertyController.java` para construir y persistir `Property`. | **Coincidencia total.** Ambos identifican el exceso de argumentos sueltos en la firma del servicio como origen de `java:S107`. |
| Impacto | Degradación de la mantenibilidad y adaptabilidad, riesgo de confundir argumentos del mismo tipo (`String`) y mayor esfuerzo al ampliar campos. | Problema exclusivo de mantenibilidad (firma difícil de leer y riesgo de confundir parámetros), sin tratarse de un fallo funcional. | **Coincidencia.** Ambos coinciden en que es un problema estructural/preventivo y no un defecto funcional. |
| Alternativas | 1) Crear un DTO/Command dedicado; 2) Reutilizar `PropertyForm` en el servicio; 3) Aceptar la deuda y posponer. | Las mismas tres opciones, pero descarta explícitamente reutilizar `PropertyForm` para no violar la separación de capas entre `web` y `service`. | **Diferencia clave (aporte del agente).** El agente advierte que pasar `PropertyForm` acoplaría `service` con `web`, incumpliendo `AGENTS.md` y `QUALITY_PLAN.md`. |
| Riesgos | Romper invocaciones existentes en controladores y tests o alterar validaciones y persistencia. | Añade dos riesgos concretos: mapear algún campo al equivocado desde el formulario y provocar una nueva `java:S107` si el constructor del DTO nuevo tiene 8 parámetros. | **Aporte significativo del agente.** Detecta el riesgo de reproducir `java:S107` en la clase nueva y concreta el riesgo de mapeo de campos. |
| Verificación | Ejecutar `./mvnw.cmd clean verify` sobre los tests existentes (`PropertyRegistrationTests`, etc.) y relanzar SonarQube. | Identifica los tests exactos (`PropertyRegistrationTests`, `PropertyAddressTests`, `PropertyPricePerNightTest`), señala que en `PropertyPricePerNightTest` faltan anotaciones `@Test` en casos límite y pide verificar todos los campos persistidos. | **Aporte técnico del agente.** Concreta exactamente qué clases de test cubren cada flujo y qué limitaciones tienen actualmente. |
### Revisión humana de la propuesta

- [x] Coincidimos con la propuesta del agente.
- [ ] La modificamos antes de implementarla.
- [ ] La rechazamos y elegimos otra alternativa.
- [ ] Decidimos no intervenir y justificamos la deuda / posposición.

**Qué se acepta:** Se acepta la recomendación del agente de descartar `PropertyForm` para mantener desacopladas las capas `web` y `service` según `AGENTS.md` y `QUALITY_PLAN.md`, creando un objeto de entrada específico (`CreatePropertyCommand`) para `PropertyService.createProperty(...)` y dejando intacta la entidad `Property.java`.  

**Qué se modifica o rechaza:** Para evitar el riesgo advertido por el propio agente de generar una nueva incidencia `java:S107` al crear `CreatePropertyCommand`, se especifica en el diseño que `CreatePropertyCommand` no tendrá un constructor de 8 parámetros (se construirá mediante patrón *Builder* o constructor sin argumentos + *setters* / métodos fluidos). 

**Justificación de la decisión:**  Aunque reutilizar `PropertyForm` requería menos líneas de código, acoplaría la capa de dominio/servicio con un formulario de presentación web, contradiciendo la arquitectura del proyecto. Usar `CreatePropertyCommand` (sin constructor de 8 argumentos) resuelve definitivamente `java:S107` en `PropertyService`, respeta la separación de responsabilidades y mantiene una intervención acotada y verificable mediante regresión.

### Plan final aprobado

1. Crear la clase `CreatePropertyCommand` en el paquete de servicio/aplicación con los 8 atributos de alta de propiedad, evitando un constructor de 8 parámetros (mediante *Builder* o *setters*) para no disparar `java:S107`.
2. Refactorizar la firma de `createProperty` en `PropertyService.java` para que reciba `CreatePropertyCommand` como único parámetro, conservando exactamente la misma construcción de `Property` y llamada al repositorio.
3. Actualizar `PropertyController.java` (mapeando los datos validados de `PropertyForm` a `CreatePropertyCommand`) y adaptar las llamadas directas en las clases de test afectadas.
4. Añadir o revisar las aserciones de regresión en `PropertyRegistrationTests.java` para garantizar que todos los campos de la propiedad se persisten correctamente, ejecutar `./mvnw.cmd clean verify` y lanzar un nuevo análisis en SonarQube con el perfil `Perfil_AlquilaYa`.

### Límites de la intervención

- **Qué archivos / componentes se pueden modificar:** `CreatePropertyCommand.java` (nuevo archivo en paquete de servicio), `PropertyService.java`, `PropertyController.java` y las clases de test que invoquen directamente a `createProperty` (como `PropertyRegistrationTests.java`). 
- **Qué queda fuera de alcance:** El constructor de `Property.java` (deuda `java:S107` ya aceptada por el equipo), la lógica de validación de anotaciones de `PropertyForm.java`, otras incidencias de SonarQube no seleccionadas en Hito 3, el Quality Profile `Perfil_AlquilaYa` y el Quality Gate `PlayTime-Code-Gate`. 
- **Qué comportamiento debe permanecer inalterado:** Todas las reglas de validación del formulario en el controlador, las redirecciones y códigos HTTP, los mensajes de error, el comportamiento transaccional y la persistencia íntegra de los 8 atributos de `Property` en base de datos. 
- **Qué comprobaciones son obligatorias antes de integrar:**  Revisión manual del `git diff` para verificar que no hay cambios ajenos ni aserciones eliminadas, ejecución limpia de `./mvnw.cmd clean verify` con todos los tests en verde y nuevo análisis de SonarQube confirmando la desaparición de `java:S107` en `PropertyService.java` sin introducir nuevas incidencias.

---

## 7. Implementación o refactorización supervisada

### Tipo de mantenimiento

- [ ] Preventivo.
- [ ] Perfectivo.
- [X] Refactorización orientada a calidad interna.
- [ ] Resolución de deuda técnica documentada.
- [ ] Otro:  

### Cambios realizados

| Archivo / componente | Cambio realizado | Motivo |
|---|---|---|
| `src/main/java/es/uclm/rental_platform/service/CreatePropertyCommand.java` | Añadido comando inmutable con builder para agrupar los ocho datos de alta, sin constructor de ocho parámetros. | Evitar `java:S107` en el nuevo objeto de entrada y desacoplar el servicio del formulario web. |
| `src/main/java/es/uclm/rental_platform/service/PropertyService.java` | `createProperty` recibe `CreatePropertyCommand` y construye `Property` con los mismos valores antes de persistirla. | Sustituir los ocho argumentos sueltos manteniendo la construcción y persistencia existentes. |
| `src/main/java/es/uclm/rental_platform/web/PropertyController.java` | Mapea los campos validados de `PropertyForm` al comando mediante su builder y lo pasa al servicio. | Mantener el flujo web y evitar una dependencia del servicio respecto a `web`. |
| `src/test/java/es/uclm/rental_platform/PropertyRegistrationTests.java` | La prueba de alta válida comprueba los ocho atributos persistidos. | Proteger el mapeo completo de los datos del formulario a la entidad. |

### Revisión del diff

- [X] El cambio corresponde al problema seleccionado.
- [X] No se ha ampliado innecesariamente el alcance.
- [X] No se ha añadido funcionalidad no solicitada.
- [X] La revisión del código confirma que se conservan la creación de `Property` y su persistencia; la regresión aún debe verificarse ejecutando las pruebas.
- [X] El equipo comprende el cambio realizado.
- [X] No se han eliminado tests para facilitar el cambio.
- [X] No se han debilitado aserciones o requisitos; se añadieron comprobaciones de los campos persistidos.
- [X] No se han ocultado o suprimido issues solo para mejorar métricas.
- [X] No se añadieron archivos generados, temporales ni ajenos al alcance de esta intervención.

### Problemas o ajustes durante la implementación

| Problema detectado | Decisión / corrección |
|---|---|
| No se detectaron problemas | - |

---

## 8. Pruebas de regresión y verificación

### Riesgo de regresión identificado

- **Qué podría romperse con la intervención:** Un mapeo incorrecto u omitido entre `PropertyForm`, `CreatePropertyCommand` y `Property` podría persistir datos equivocados; también podría cambiar la dirección compuesta, la redirección tras el alta o el rechazo de formularios inválidos.
- **Qué comportamiento debe protegerse:** El alta válida debe persistir íntegramente los ocho atributos y redirigir a `/properties/new?created=true`; las entradas inválidas deben permanecer en el formulario y no crear una propiedad.

### Pruebas existentes reutilizadas

- `PropertyRegistrationTests.shouldCreatePropertyWhenDataIsValid`: prueba de integración web que comprueba la redirección y la persistencia de los ocho atributos.
- `PropertyRegistrationTests.shouldRejectPropertyWhenDataIsInvalid` y `shouldRejectIncompletePropertyWhenTitleIsBlank`: comprueban que los datos inválidos no crean una propiedad.
- `PropertyAddressTests.validDetailedAddressIsFormattedAndPersisted` y `optionalAddressComponentsCanBeOmitted`: protegen el formato de la dirección que el controlador entrega al servicio.

### Pruebas añadidas o modificadas

| Prueba | Qué protege | Motivo |
|---|---|---|
| `PropertyRegistrationTests.shouldCreatePropertyWhenDataIsValid` (modificada) | Comprueba título, descripción, dirección, ciudad, precio, comodidades, tipo y reserva inmediata persistidos. | Detectar errores u omisiones al mapear los campos al comando y a la entidad. |

### Ejecución reproducible

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean verify
```

- **Resultado de tests:** BUILD SUCCESS. 15 ejecutados, 0 fallos, 0 errores y 0 omitidos.

![alt text](./assets/ResultadoTests_H3.png)

- **Resultado del build:** BUILD SUCCESS.

![alt text](./assets/ResultadoBuild_H3.png)

- **Número de tests, si procede:** 15.
- **Fallos / errores:** 0 fallos y 0 errores.
- **Observaciones:** 

### Evidencia de no regresión

- **Caso funcional relevante comprobado:** Alta web válida con los ocho atributos y persistencia completa (CP-01, `PropertyRegistrationTests.shouldCreatePropertyWhenDataIsValid`).
- **Resultado esperado:** Redirección a `/properties/new?created=true` y persistencia de todos los valores enviados.
- **Resultado obtenido:** BUILD SUCCESS. la clase `PropertyRegistrationTests` ejecutó sus 3 tests sin fallos y el test de alta válida comprobó los ocho campos.
- **Qué demuestra:** El flujo de registro conservó la redirección y persistió los ocho atributos esperados. los 15 tests de la suite no detectaron regresiones.

---

## 9. Nuevo análisis de calidad y comparación antes/después

### Ejecución de Sonar

```powershell
.\mvnw.cmd clean verify sonar:sonar
```

### Comparación

| Indicador | Antes | Después | Interpretación |
|---|---:|---:|---|
| Issue / regla seleccionada | Constructor has 8 parameters, which is greater than 7 authorized. | - | - |
| Maintainability / deuda | 6 | 3 | Se han reducido al implementar los cambios. |
| Cobertura | 95.5% | 96.4% | Solucionar la issue ha aumentado el factor de cobertura. |
| Duplicación | 0.0% | 0.0% | No ha cambiado nada. |
| Quality Profile | Perfil_AlquilaYa | Perfil_AlquilaYa | Perfil por defecto |
| Quality Gate | PlayTime-Code-Gate | PlayTime-Code-Gate | Gate por defecto |
| Condición(es) relevantes del Quality Gate | - | - | - |
| Otro indicador relevante | - | - | - |

### Consistencia de la comparación

- **¿Se ha utilizado el mismo Quality Profile antes y después?:** Sí.
- **¿Se ha utilizado el mismo Quality Gate antes y después?:** Sí.  
- **Si alguno ha cambiado, justificar el motivo y explicar cómo afecta a la comparación:**  

### Resultado sobre el problema seleccionado

- [X] Resuelto.
- [ ] Mejorado parcialmente.
- [ ] Se mantiene, pero la decisión queda justificada.
- [ ] Ha aparecido un efecto no esperado que requiere revisión.

**Interpretación del cambio:**  

**¿La mejora de la métrica corresponde realmente a una mejora del código?:** Sí.

**Justificación:** Disminuyó el número de issues y la cobertura aumentó en un 1.4% según las metricas de sonar.

> La comparación debe hacerse sobre el mismo proyecto y un contexto equivalente. Si cambia la rama, el commit, el alcance analizado o cualquier condición relevante, debe explicarse.

---

## 10. Actualización de documentación y deuda técnica

### `docs/quality/QUALITY_PLAN.md`

- [ ] Se ha actualizado la incidencia / deuda seleccionada.
- [ ] Se ha registrado la decisión adoptada.
- [ ] Se ha añadido la evidencia antes/después.
- [ ] Se ha registrado el Quality Profile y Quality Gate utilizados cuando sean relevantes.
- [ ] Se ha indicado el commit / fecha correspondiente.
- [ ] Se han actualizado responsables o acciones, si procede.

### Deuda pendiente

- **Qué queda pendiente después del Hito 3:** Implementación del resto de funcionalidades especificadas en los requisitos.
- **Qué se acepta conscientemente:**  
- **Motivo:**  
- **Prioridad futura:**  

---

## 11. Evidencias

| Evidencia | Captura / enlace |
|---|---|
| Línea base Sonar / evidencia inicial |  |
| Quality Profile y reglas relevantes |  |
| Quality Gate y condiciones relevantes |  |
| Problema / issue / deuda seleccionada |  |
| Diagnóstico humano previo |  |
| Prompt y análisis del agente |  |
| Comparación humano–agente |  |
| Plan final aprobado |  |
| Diff / refactorización realizada |  |
| Pruebas de regresión |  |
| `clean verify` correcto |  |
| Sonar antes/después |  |
| `QUALITY_PLAN.md` actualizado |  |
| Pull Request / revisión |  |

---

## 12. Pull Request, integración y revisión

- **PR:**  
- **Issue / deuda vinculada:**  
- **Rama origen:**  
- **Rama destino:**  
- **Revisor/a:**  
- **Estado:** Abierta / En revisión / Aprobada / Integrada  

### Revisión de la PR

- [ ] El problema de calidad está claramente identificado.
- [ ] La intervención está justificada.
- [ ] El alcance es correcto.
- [ ] El diff es comprensible y acotado.
- [ ] Las pruebas de regresión son suficientes.
- [ ] Build y tests son correctos.
- [ ] Existe evidencia Sonar antes/después.
- [ ] El Quality Profile y Quality Gate utilizados están identificados y comprendidos.
- [ ] Cualquier cambio de Quality Profile / Quality Gate está justificado y no busca únicamente mejorar métricas.
- [ ] La documentación afectada está actualizada.
- [ ] El uso de IA está declarado.
- [ ] Las decisiones humanas relevantes son trazables.

### Observaciones del revisor

-  
-  

---

## 13. Conclusión y defensa

### Conclusión

- **Problema de calidad seleccionado:**  
- **Por qué se priorizó:**  
- **Qué diagnosticó inicialmente el equipo:**  
- **Qué aportó el agente:**  
- **En qué coincidieron o discreparon ambos análisis:**  
- **Qué decisión humana fue más importante:**  
- **Qué cambio se realizó:**  
- **Cómo se protegió frente a regresiones:**  
- **Qué cambió en Sonar / calidad:**  
- **Qué Quality Profile y Quality Gate se utilizaron y cómo influyeron en el análisis:**  
- **Qué deuda queda pendiente:**  

### Estado final

- [X] Problema real de calidad seleccionado y justificado.
- [X] Diagnóstico humano realizado antes de usar IA.
- [X] Análisis agéntico documentado.
- [X] Comparación humano–agente realizada.
- [X] Plan aprobado explícitamente.
- [X] Cambio / refactorización revisado.
- [X] Pruebas de regresión ejecutadas.
- [X] Build completo correcto.
- [X] Sonar ejecutado antes y después.
- [ ] Quality Profile identificado y reglas relevantes comprendidas.
- [ ] Quality Gate identificado e interpretado correctamente.
- [ ] Cualquier cambio de Quality Profile / Quality Gate está justificado.
- [X] Resultado interpretado, no solo capturado.
- [ ] `QUALITY_PLAN.md` actualizado.
- [ ] Evidencias completadas.
- [ ] PR revisable / integrada según corresponda.

### Resumen breve para defensa

**Problema seleccionado:**  
**Evidencia inicial:**  
**Diagnóstico humano:**  
**Qué propuso el agente:**  
**Qué aceptó / modificó / rechazó el equipo:**  
**Cambio realizado:**  
**Regresión ejecutada:**  
**Resultado Sonar antes/después:**  
**Quality Profile / Quality Gate utilizados:**  
**Conclusión:**

---

### Regla final

> **La IA puede analizar y proponer una intervención de mantenimiento, e incluso implementarla tras aprobación, pero no puede decidir por sí sola qué problema merece ser corregido ni validar su propio resultado.**
>
> **El equipo debe seleccionar, diagnosticar, comparar, aprobar, verificar y justificar la intervención con evidencias de regresión y calidad antes/después.**
