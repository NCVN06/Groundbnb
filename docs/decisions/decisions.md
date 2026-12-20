# Decisiones realizadas

## Arquitectura utilizada

**¿Por qué usamos H2?**
Permite guardar datos para utilizarlos en consultas posteriores, verificando el estado de los datos y sirviendo como una base de datos relacional para reservas reales.

**¿Por qué usamos JPA?**
Permite manejar datos relacionales en aplicaciones Java con la intencion de no perder las ventajas de la orientacion a objetos al interactuar con una base de datos.

## Funcionalidad candidata para el hito 1

Alta de propiedades.

Elegida esta funcionalidad para presentar un producto minimo viable de la plataforma de alquiler. 

Para ello también se ha de implementar la funcionalidad de inquilino, aunque no sea una versión final y completamente funcional, o bien implementar una función que según unos parámetros pueda dar alta propiedades.
También estaría bien implementar la búsqueda de propiedades para poder mostrar los inmuebles publicados.

Al final se implementaron el alta y la búsqueda de propiedades.

## Otras decisiones

### Frontend
Hemos utilizado JavaScript y css a parte de html para una mejor apariencia de la UI.

### Problemas a la hora de utilizar SonarQube

Los Quality Gate y Quality Profile de SonarQube que se asociaban por defecto pertenecían a otros grupos. Esto dio lugar a confusiones. Después de haberse hablado en clase, decidimos crear nuestros propios Quality Gate y Quality Profile. Se mantendrán las reglas aplicadas en el Hito3, pero la calidad de siguientes funcionalidades se medirá a través de las nuevas reglas.