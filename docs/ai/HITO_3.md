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

- **Equipo / empresa:**  
- **Integrantes:**  
- **Repositorio:**  
- **Rama de trabajo:**  
- **Commit / versión de partida:**  
- **Problema de calidad / deuda / issue seleccionada:**  
- **Regla Sonar, métrica o referencia asociada, si procede:**  
- **Quality Profile activo:**  
- **Quality Gate aplicado:**  
- **Responsable principal del Hito 3:**  
- **Participantes y contribución de cada uno:**  

---

## 2. Punto de partida y selección del objetivo

> Completar antes de pedir al agente una propuesta de intervención.

### Evidencia de partida

- **Referencia en `docs/quality/QUALITY_PLAN.md`:**  
- **Línea base Sonar utilizada:**  
- **Fecha del análisis:**  
- **Rama / commit analizado:**  
- **Quality Profile activo:**  
- **Reglas relevantes del Quality Profile relacionadas con el problema seleccionado:**  
- **Quality Gate aplicado:**  
- **Estado del Quality Gate:** PASS / FAIL  
- **Condición(es) del Quality Gate relevantes para el análisis, si procede:**  
- **Métrica, issue o deuda relevante:**  
- **Archivo / componente afectado:**  

### Motivo de selección

- **Qué problema se observa:**  
- **Por qué es relevante para el producto:**  
- **Por qué se prioriza ahora:**  
- **Qué impacto puede tener si no se trata:**  
- **Por qué su alcance es adecuado para el Hito 3:**  

### Comprensión de Quality Profile y Quality Gate

> El equipo debe identificar y comprender la configuración de calidad que se está aplicando al proyecto. No es obligatorio modificar el Quality Profile ni el Quality Gate, pero sí saber interpretar su función y justificar cualquier cambio realizado.

- **Quality Profile activo:**  
- **Lenguaje(s) al que se aplica:**  
- **Reglas relevantes activas para el problema seleccionado:**  
- **¿Se ha revisado alguna regla concreta del perfil?:** Sí / No  
- **Regla(s) revisada(s) y motivo:**  
- **Quality Gate aplicado:**  
- **Condición(es) principales del Quality Gate:**  
- **Estado del Quality Gate en la línea base:** PASS / FAIL  
- **¿Qué condición ha fallado, si procede?:**  
- **Interpretación del equipo:**  
- **¿Se ha modificado el Quality Profile o el Quality Gate?:** Sí / No  
- **Si se ha modificado, qué se ha cambiado y por qué:**  

> **Recordatorio:** el **Quality Profile** define qué reglas se aplican al análisis; el **Quality Gate** define qué condiciones debe cumplir el resultado para considerarse aceptable. No deben modificarse únicamente para “obtener verde”.

### Comprobación de que es un buen candidato

- [ ] Está respaldado por una evidencia real de calidad.
- [ ] La causa puede localizarse y comprenderse.
- [ ] El cambio previsto tiene un alcance acotado.
- [ ] No exige añadir funcionalidad innecesaria.
- [ ] Requiere una decisión técnica justificable.
- [ ] Su efecto puede comprobarse mediante pruebas.
- [ ] Permite comparar evidencia de calidad antes/después.

---

## 3. Diagnóstico humano previo

> Esta sección debe completarse **antes de solicitar el análisis del agente**.

### Comprensión del problema

- **Qué significa la issue / métrica / deuda:**  
- **Causa probable:**  
- **Código o responsabilidades implicadas:**  
- **Comportamiento funcional que debe conservarse:**  
- **Riesgo técnico actual:**  
- **Impacto estimado en mantenibilidad / fiabilidad / seguridad / otro:**  

### Alternativas consideradas por el equipo

| Alternativa | Ventajas | Inconvenientes / riesgos | Verificación necesaria |
|---|---|---|---|
|  |  |  |  |
|  |  |  |  |
|  |  |  |  |

### Propuesta humana inicial

1.  
2.  
3.  

**Alternativa preferida inicialmente:**  

**Justificación:**  

---

## 4. Contexto proporcionado al agente

- [ ] Repositorio abierto.
- [ ] Rama correcta.
- [ ] `AGENTS.md` y skills aplicables.
- [ ] `docs/quality/QUALITY_PLAN.md`.
- [ ] Evidencia de Sonar / issue / métrica seleccionada.
- [ ] Quality Profile activo y reglas relevantes.
- [ ] Quality Gate aplicado y condición(es) relevantes.
- [ ] Código afectado y contexto necesario.
- [ ] Pruebas existentes relacionadas.
- [ ] Diagnóstico humano ya realizado.

**Herramienta / agente:**  
**Entorno:**  
**Modelo, si procede:**  

### Prompt principal

```text
[Incluir el prompt utilizado o una versión resumida fiel.]
```

> El prompt debe pedir análisis y alternativas antes de modificar archivos, y debe exigir aprobación humana previa a cualquier implementación.

---

## 5. Análisis y propuesta del agente

### Interpretación del problema

- **Qué regla / problema identifica:**  
- **Por qué aparece según el agente:**  
- **Impacto real que atribuye:**  
- **Relación con el contexto del proyecto:**  
- **Relación con `QUALITY_PLAN.md`:**  
- **Relación con el Quality Profile y las reglas activas:**  
- **Relación con el Quality Gate, si procede:**  

### Alternativas propuestas

| Alternativa propuesta por el agente | Ventajas | Riesgos / inconvenientes | Pruebas sugeridas |
|---|---|---|---|
|  |  |  |  |
|  |  |  |  |
|  |  |  |  |

### Recomendación del agente

- **Opción recomendada:**  
- **Justificación:**  
- **Archivos que propone modificar:**  
- **Pruebas / regresión que propone ejecutar:**  

---

## 6. Comparación humano–agente y decisión aprobada

### Comparación de los análisis

| Aspecto | Diagnóstico humano | Análisis del agente | Coincidencia / diferencia |
|---|---|---|---|
| Causa |  |  |  |
| Impacto |  |  |  |
| Alternativas |  |  |  |
| Riesgos |  |  |  |
| Verificación |  |  |  |

### Revisión humana de la propuesta

- [ ] Coincidimos con la propuesta del agente.
- [ ] La modificamos antes de implementarla.
- [ ] La rechazamos y elegimos otra alternativa.
- [ ] Decidimos no intervenir y justificamos la deuda / posposición.

**Qué se acepta:**  

**Qué se modifica o rechaza:**  

**Justificación de la decisión:**  

### Plan final aprobado

1.  
2.  
3.  
4.  

### Límites de la intervención

- **Qué archivos / componentes se pueden modificar:**  
- **Qué queda fuera de alcance:**  
- **Qué comportamiento debe permanecer inalterado:**  
- **Qué comprobaciones son obligatorias antes de integrar:**  

---

## 7. Implementación o refactorización supervisada

### Tipo de mantenimiento

- [ ] Preventivo.
- [ ] Perfectivo.
- [ ] Refactorización orientada a calidad interna.
- [ ] Resolución de deuda técnica documentada.
- [ ] Otro:  

### Cambios realizados

| Archivo / componente | Cambio realizado | Motivo |
|---|---|---|
|  |  |  |
|  |  |  |
|  |  |  |

### Revisión del diff

- [ ] El cambio corresponde al problema seleccionado.
- [ ] No se ha ampliado innecesariamente el alcance.
- [ ] No se ha añadido funcionalidad no solicitada.
- [ ] El comportamiento observable esperado se mantiene.
- [ ] El equipo comprende el cambio realizado.
- [ ] No se han eliminado tests para facilitar el cambio.
- [ ] No se han debilitado aserciones o requisitos.
- [ ] No se han ocultado o suprimido issues solo para mejorar métricas.
- [ ] No aparecen archivos generados, temporales o ajenos.

### Problemas o ajustes durante la implementación

| Problema detectado | Decisión / corrección |
|---|---|
|  |  |
|  |  |

---

## 8. Pruebas de regresión y verificación

### Riesgo de regresión identificado

- **Qué podría romperse con la intervención:**  
- **Qué comportamiento debe protegerse:**  

### Pruebas existentes reutilizadas

-  
-  

### Pruebas añadidas o modificadas

| Prueba | Qué protege | Motivo |
|---|---|---|
|  |  |  |
|  |  |  |

### Ejecución reproducible

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean verify
```

- **Resultado de tests:**  
- **Resultado del build:**  
- **Número de tests, si procede:**  
- **Fallos / errores:**  
- **Observaciones:**  

### Evidencia de no regresión

- **Caso funcional relevante comprobado:**  
- **Resultado esperado:**  
- **Resultado obtenido:**  
- **Qué demuestra:**  

---

## 9. Nuevo análisis de calidad y comparación antes/después

### Ejecución de Sonar

```powershell
.\mvnw.cmd clean verify sonar:sonar
```

### Comparación

| Indicador | Antes | Después | Interpretación |
|---|---:|---:|---|
| Issue / regla seleccionada |  |  |  |
| Maintainability / deuda |  |  |  |
| Cobertura |  |  |  |
| Duplicación |  |  |  |
| Quality Profile |  |  |  |
| Quality Gate |  |  |  |
| Condición(es) relevantes del Quality Gate |  |  |  |
| Otro indicador relevante |  |  |  |

### Consistencia de la comparación

- **¿Se ha utilizado el mismo Quality Profile antes y después?:** Sí / No  
- **¿Se ha utilizado el mismo Quality Gate antes y después?:** Sí / No  
- **Si alguno ha cambiado, justificar el motivo y explicar cómo afecta a la comparación:**  

### Resultado sobre el problema seleccionado

- [ ] Resuelto.
- [ ] Mejorado parcialmente.
- [ ] Se mantiene, pero la decisión queda justificada.
- [ ] Ha aparecido un efecto no esperado que requiere revisión.

**Interpretación del cambio:**  

**¿La mejora de la métrica corresponde realmente a una mejora del código?:** Sí / No / Parcial  

**Justificación:**  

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

- **Qué queda pendiente después del Hito 3:**  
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

- [ ] Problema real de calidad seleccionado y justificado.
- [ ] Diagnóstico humano realizado antes de usar IA.
- [ ] Análisis agéntico documentado.
- [ ] Comparación humano–agente realizada.
- [ ] Plan aprobado explícitamente.
- [ ] Cambio / refactorización revisado.
- [ ] Pruebas de regresión ejecutadas.
- [ ] Build completo correcto.
- [ ] Sonar ejecutado antes y después.
- [ ] Quality Profile identificado y reglas relevantes comprendidas.
- [ ] Quality Gate identificado e interpretado correctamente.
- [ ] Cualquier cambio de Quality Profile / Quality Gate está justificado.
- [ ] Resultado interpretado, no solo capturado.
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
