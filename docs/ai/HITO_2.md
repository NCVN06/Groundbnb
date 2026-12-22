# AI-02 — Hito 2 · Pruebas y verificación con IA agéntica

> **Ingeniería del Software II · Laboratorio 2026-2027**
>
> Esta ficha documenta el **Hito 2 de IA agéntica**, centrado exclusivamente en la revisión, mejora y verificación de una prueba automatizada propuesta por IA.
>
> Se completa progresivamente durante **S6 y S7**. La sesión **S8 (Sonar y gestión de la calidad)** pertenece a la dimensión de Calidad y prepara evidencias que podrán alimentar posteriormente el **Hito 3 · Mantenimiento de la calidad**, pero **no forma parte del Hito 2**.

---

## 1. Identificación

- **Equipo / empresa:** Groundbnb 
- **Integrantes:** Ángel Leonardo Curiel Cañizalez, Pablo Dalda Sánchez, Pedro Jesús de los Reyes Cabañas, Nuria Sanhonorato Ruiz y Nicolás Carlos Vladila Nastasoiu. 
- **Repositorio:** https://github.com/NCVN06/Groundbnb
- **Issue / requisito relacionado:** Issue #13 — Alta de propiedades. Caso CP-02 del plan de pruebas Issue #43 — Verificación automatizada.
- **Criterio o comportamiento protegido:** Un formulario de alta incompleto debe rechazarse mostrando errores de validación y sin persistir una nueva propiedad.  
- **Responsable principal del Hito 2:** Nuria Sanhonorato  
- **Participantes y contribución de cada uno:** Ángel Leonardo Curiel Cañizalez: tests, Pablo Dalda Sánchez: creación del test PropertyAddressTests.java, Pedro Jesús de los Reyes Cabañas: Documentación, Nuria Sanhonorato Ruiz : Documentación , Nicolás Carlos Vladila Nastasoiu: Documentación  

## 2. Diseño humano previo

> Completar antes de pedir al agente una propuesta de prueba.

- **Caso relacionado de `docs/testing/TEST_PLAN.md`, si procede:** CP-02 — Alta de propiedades con datos inválidos 
- **Entrada / situación:** Enviar una petición POST a `/properties` con el formulario vacío, sin proporcionar los campos obligatorios. 
- **Resultado esperado:** El servidor devuelve la vista `property-form`, informa de errores de validación en los campos obligatorios y no aumenta el número de propiedades almacenadas.
- **Tipo de caso:** Inválido  
- **Qué defecto debería detectar una buena prueba:** Que el sistema acepte un registro incompleto, omita validaciones obligatorias o persista una propiedad pese a haber rechazado el formulario. 
- **Qué aserción o resultado observable debería comprobar:** Respuesta HTTP 200 y vista `property-form`; errores asociados a `propertyForm` en los campos obligatorios; mismo número de propiedades en el repositorio antes y después de la petición.

### Prueba existente de partida

Ángel Leonardo Curiel Cañizalez implementó inicialmente `shouldRejectPropertyWhenDataIsInvalid()` en `PropertyRegistrationTests.java`. Según su descripción, la prueba envía un formulario vacío, comprueba los errores de los campos obligatorios y verifica que no se persiste ninguna propiedad. Está organizada en Arrange–Act–Assert y utiliza JUnit.

### Contexto proporcionado al agente

- [x] Repositorio abierto.
- [x] `AGENTS.md` y skill de revisión de pruebas aplicable.
- [x] Issue / criterio de aceptación.
- [x] `docs/testing/TEST_PLAN.md`.
- [x] Código de producción relevante.
- [x] Pruebas existentes relacionadas.

**Herramienta / agente:** OpenAI Codex integrado en Visual Studio Code. 

**Prompt principal:**

```text
Revisa AGENTS.md, la issue #13, docs/testing/TEST_PLAN.md,
PropertyRegistrationTests.java y el código de producción relacionado.

El equipo ha seleccionado CP-02: rechazar un formulario de alta
incompleto sin crear una propiedad.

Propón una prueba JUnit de integración/web que proteja ese criterio.
Identifica datos de entrada, resultado esperado, aserciones y el
posible defecto que detectaría. Analiza si el test existente es
suficiente y si conviene complementarlo con un caso inválido concreto.

No modifiques archivos. Espera aprobación humana.
```

---

## 3. Propuesta inicial de la IA

### Prueba propuesta

- **Clase / método:** `PropertyRegistrationTests.shouldRejectIncompletePropertyWhenTitleIsBlank()` (método nuevo propuesto, **no implementado todavía**).  
- **Datos de prueba:**  petición POST a `/properties` con `title = " "` (solo un espacio); `description = "Casa junto al parque"`, `streetType = "Calle"`, `streetName = "Mayor"`, `number = "10"`, `postalCode = "45001"`, `city = "Toledo"`, `province = "Toledo"`, `pricePerNight = "85.50"`, `amenities = "Wi-Fi, cocina"`, `type = "HOME"` e `instantBooking = "true"`.
- **Aserciones:** respuesta HTTP 200 (`status().isOk()`), vista `property-form`, error de validación específico `model().attributeHasFieldErrors("propertyForm", "title")` y `propertyRepository.count()` sin cambios respecto al valor anterior a la petición.
- **Qué pretende comprobar:** que un título obligatorio formado solo por espacios se rechaza aunque los demás datos sean válidos, y que la propiedad no se persiste.
- **Tipo de prueba:** integración / web, caso inválido aislado, vinculado al CP-02 y a la issue #13.

**Código propuesto por la IA (sin aplicar todavía):**

```java
@Test
void shouldRejectIncompletePropertyWhenTitleIsBlank() throws Exception {
    // Arrange
    long propertyCountBeforeRequest = propertyRepository.count();

    // Act + Assert web
    mockMvc.perform(post("/properties")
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
```

### Resultado de la inspección y ejecución inicial realizada por la IA

El agente informó de que la issue #13 exige impedir el alta si faltan campos obligatorios. Señaló que `PropertyForm.java` contiene las restricciones y que `PropertyController.java` interrumpe el flujo antes de crear la propiedad cuando existen errores de validación.

El agente ejecutó `./mvnw.cmd -Dtest=PropertyRegistrationTests test` (en Windows: `.\mvnw.cmd -Dtest=PropertyRegistrationTests test`) y comunicó **`BUILD FAILURE`**, con dos fallos relacionados con el formulario antiguo:

1. `shouldRejectPropertyWhenDataIsInvalid`: espera un error en `address`, campo que ya no existe como tal en el formulario actual.
2. `shouldCreatePropertyWhenDataIsValid`: envía el parámetro antiguo `address`; por ello recibe HTTP 200 en lugar de la redirección esperada.

Según el agente, `PropertyAddressTests.requiredAddressComponentsAreValidatedBeforePersisting` ya comprueba un caso inválido de `streetName` vacío, pero no sustituye una comprobación específica del título para CP-02.

**Alcance de esta evidencia:** resultado comunicado por el agente en la conversación; 

**Captura o informe Surefire de la ejecución:**

![alt text](./assets/InformeSurefire.png)

### Valoración inicial del equipo

- **¿Protege realmente el criterio seleccionado?:** **Sí, de forma específica**, porque comprueba un campo obligatorio y la ausencia de persistencia.
- **¿Los datos de entrada son adecuados?:** **Sí, en principio**; los demás campos se presentan como válidos. Confirmar con ejecución real que no generan otros errores. 
- **¿Las aserciones son significativas?:** **Sí**; cubren respuesta, vista, error del campo y persistencia.  
- **¿Incluye los casos límite relevantes?:** **Parcial**; prueba título con solo espacios, pero no cubre todas las variantes inválidas ni todos los campos.  
- **¿Podría pasar aunque exista un defecto importante?:** **Sí**; una validación defectuosa de otro campo podría quedar sin detectar, por lo que se conserva el resto del conjunto de pruebas.  
---

## 4. Revisión humana y mejora

### Carencia detectada

- La propuesta de IA comprueba que existe un error en `title`, pero no garantiza que sea el único error del formulario. Otros campos inválidos podrían impedir el alta y ocultar problemas de validación o datos de prueba incorrectos.

### Cambio realizado

-  Se propone conservar CP-02 original y añadir el método sugerido por Codex, incorporando una aserción adicional:

```java
.andExpect(model().attributeHasFieldErrors("propertyForm", "title"))

```

### Motivo del cambio

-  Aislar el título como única causa de rechazo y evitar que otros errores enmascaren el comportamiento que se pretende comprobar.

### Defecto que ahora puede detectar

-  Una validación que rechace indebidamente otro campo válido, además del título. El escenario completo también permite detectar la pérdida de la validación del título o una persistencia indebida.

### Decisión sobre la propuesta

- [ ] Aceptada sin cambios.
- [x] Modificada.
- [ ] Rechazada y sustituida por otra propuesta.

**Justificación:**

-  Se propone modificar la prueba para comprobar exactamente un error

---

## 5. Verificación de la prueba

### Ejecución reproducible

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
```

- **Resultado:**  

![alt text](./assets/VerificacionPrueba.png)

### Defecto deliberado

- **Defecto introducido:** Retirar temporalmente la anotación `@NotBlank` del atributo `title` en `PropertyForm.java`.
- **Prueba seleccionada:** `PropertyRegistrationTests.shouldRejectIncompletePropertyWhenTitleIsBlank`.
- **Resultado esperado con el defecto:** La petición con `title = " "` dejaría de generar un error de validación en ese campo; el controlador aceptaría el formulario y la prueba fallaría al esperar HTTP 200 y un error de `title`.
- **¿La prueba falló?:** Si.
- **Qué demuestra ese fallo:** Falla porque el formulario se acepta en lugar de rechazarse, la prueba detecta la ausencia de la validación del título.
- **Corrección realizada:** Volver a añadir `@NotBlank` a `title`.
- **Resultado tras corregir:** BUILD SUCCESS

### Evidencia mínima obligatoria

- **Prueba propuesta por IA:** Forzar el atributo `instantBooking` a false en la clase `PropertyController.java` para validar el test `shouldCreatePropertyWhenDataIsValid()`.  
- **Carencia detectada:** Mostrar que el conjunto detecta un defecto de mapeo.
- **Cambio realizado:** Retirar temporalmente la anotación `@NotBlank` del atributo `title` en `PropertyForm.java`.
- **Motivo:** No está alineado con la prueba introducida en el hito 2.
- **Defecto que ahora puede detectar:** Detecta que se ha perdido la validación obligatoria del título.
- **Resultado de ejecución:** BUILD SUCCESS

---

## 6. Verificación automatizada y cobertura · S7

> En S7 se completa la parte de verificación del Hito 2 y se actualiza también `docs/testing/TEST_PLAN.md` con la ejecución reproducible, la cobertura observada y la decisión tomada a partir de esa evidencia.

- [x] Las pruebas se ejecutan correctamente mediante Maven / Surefire.
- [x] El build completo es reproducible.
- [x] Se ha generado el informe de cobertura con JaCoCo.
- [x] La cobertura se ha interpretado en relación con requisitos, casos de prueba y defectos.
- [x] Se han identificado zonas relevantes poco ejercitadas cuando proceda.
- [ ] Se ha decidido si hace falta añadir, mejorar o mantener una prueba sin cambios.
- [x] La decisión adoptada se ha reflejado en `docs/testing/TEST_PLAN.md`.
- [x] La prueba trabajada en el Hito 2 sigue siendo válida dentro del conjunto completo.

### Evidencia de verificación S7

- **Resultado Maven / Surefire:**  ![alt text](./assets/VerificacionPrueba.png)
- **Zona de cobertura revisada:**  ![alt text](./assets/Cobertura.png)
- **Carencia o riesgo detectado, si existe:**  No aplica.
- **Decisión tomada:** Mejorar prueba para comprobar exactamente un error
- **Actualización realizada en `docs/testing/TEST_PLAN.md`:**  
- **Evidencia enlazada:** ![alt text](./assets/EvidenciaEnlazada.png)

### Decisiones tomadas a partir de la ejecución y cobertura

-  
-  

> **Cobertura alta no implica automáticamente buenas pruebas.** La evidencia debe demostrar capacidad real para detectar defectos relevantes.

---

## 7. Evidencias

| Evidencia | Captura / enlace |
|---|---|
| Propuesta inicial de prueba por IA |  ![alt text](./assets/PlanPropuestoIAHito2.png)|
| Revisión / carencia detectada | ![alt text]![alt text](./assets/CarenciaDetectadaHito2.png)|
| Mejora realizada por el equipo |![alt text](./assets/MejoraRealizadaHito2.png)|
| Defecto deliberado y ejecución | ![alt text](./assets/ErrorDeliberado.png)|
| Resultado Maven / Surefire | ![alt text](./assets/InformeSurefire.png)|
| Cobertura JaCoCo interpretada | ![alt text](./assets/Cobertura.png)|

---

## 8. Conclusión y defensa

### Conclusión

- **Qué aportó la IA:**  Ha ayudado a detectar las carencias de la cobertura para aplicar un test.
- **Qué tuvo que revisar o corregir el equipo:**  Que el alcance y la solución propuestas eran correctas.
- **Qué decisión humana fue más importante:**  Modificar el test para que se adapte al alcance.
- **Qué defecto puede detectar ahora la prueba:**  Los campos introducidos no estén vacíos.
- **Cómo se verificó:** Ejecutando los test, comprobando la cobertura y revisando el código.

### Estado final

- [x] Prueba IA revisada críticamente.
- [x] Carencia identificada.
- [x] Mejora aplicada o rechazo justificado.
- [x] Defecto deliberado detectado.
- [x] Build y pruebas correctos.
- [x] Ejecución reproducible con Maven / Surefire.
- [x] Cobertura JaCoCo interpretada.
- [x] Evidencias completadas.

### Resumen breve para defensa

**Prueba seleccionada:**   CP-02
**Carencia detectada:** Rellenamos los campos con valores incorrectos al crear la vivienda
**Cambio realizado:**  Deben tener un nombre, una descripción, su dirección, el precio por noche y las comodidades que ofrece 
**Defecto que ahora detecta:** Ahora detecta que los campos no pueden ser vacíos al rellenar el formulario.
**Resultado de ejecución:**  BUILD SUCCESS.
**Decisión tomada a partir de la cobertura:**  Mantener el test.
**Conclusión:**  Se ha añadido el test para la detección de campos vacíos.

---

### Regla final

> **La IA puede proponer una prueba, pero el equipo debe revisar si protege realmente el comportamiento esperado, mejorarla cuando sea necesario y demostrar mediante ejecución reproducible que detecta el defecto que afirma proteger.**
>
> La evidencia de **Sonar y calidad** se trabaja fuera de este hito y se incorpora al **Hito 3 · Mantenimiento de la calidad** cuando corresponda.
