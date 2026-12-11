# Ficha de validacion - Taller 3 / Practica 13 (TDD Rojo-Verde-Refactorizar)

**Integrante:** Christhian Rivera
**Caso:** ValidadorClave (login de TurnoYa)
**Base de la validacion:** ejecucion real del ciclo completo sobre el repositorio `factura-java`, corrida el 2026-12-10 con `mvn -Djacoco.skip=true test` (JDK 27, Maven 3.10.0). Esta ficha usa esa corrida real como referencia comun: no es una captura de pantalla de tu equipo, es la evidencia de que la solucion de referencia cumple cada regla antes de que la compares con tu propio repositorio y tus propios commits.

## 1. Como usar esta ficha

Compara cada fila con tu propio `ValidadorClaveTest.java` y `ValidadorClave.java`:
1. Corre tu propio `mvn -Djacoco.skip=true test` y revisa que de `BUILD SUCCESS` con 6 pruebas en `ValidadorClaveTest`.
2. Para cada ciclo de la tabla, verifica que tu prueba (rojo) y tu codigo (verde) hagan lo mismo que aqui, con tus propios nombres si cambiaste alguno.
3. Marca el checklist de la seccion 4 con tus propios commits, no con los de esta ficha: el historial real que vale es el de tu repositorio.

## 2. Ciclos TDD (referencia validada)

| Ciclo | Regla (ver tabla del taller) | Prueba (rojo) | Minimo en verde | Por que es correcto |
|---|---|---|---|---|
| 1 | V1 (longitud, caso que falla) | `rechazaClaveDeOnceCaracteres`: clave de 11 caracteres debe dar `false` | `esValida` devuelve `false` siempre | Rojo real: el proyecto no compila porque `ValidadorClave` no existe. Es el rojo mas basico y valido segun la guia. |
| 2 | V1 (longitud, caso que pasa) | `aceptaClaveDeDoceCaracteresQueCumpleTodo`: clave de 12 caracteres debe dar `true` | `clave.length() >= 12` | Con solo "siempre false" la prueba 2 falla (rojo real, `AssertionFailedError: expected true but was false`). El cambio minimo que la hace pasar es comparar la longitud. |
| 3 | V2 (mayuscula) | `rechazaClaveSinMayuscula`: clave de 12 caracteres sin mayuscula debe dar `false` | se agrega `clave.chars().anyMatch(Character::isUpperCase)` | Antes de este cambio la prueba falla porque el metodo solo mira longitud. Agregar la condicion de mayuscula es el minimo que la pasa sin tocar las demas reglas. |
| 4 | V3 (numero) | `rechazaClaveSinNumero`: clave de 12 caracteres con mayuscula pero sin numero debe dar `false` | se agrega `clave.chars().anyMatch(Character::isDigit)` | Mismo patron: sin esta linea la prueba falla porque nada exige un digito. |
| 5 | V4 (cedula) | `rechazaClaveQueContieneLaCedula`: `"Clave0912345678"` con cedula `"0912345678"` debe dar `false` | se agrega `!clave.contains(cedula)` | La clave cumple longitud, mayuscula y numero, pero contiene la cedula completa; sin la condicion de cedula el metodo la aceptaria por error. |
| 6 | V5 (null) | `rechazaClaveNula`: `esValida(null, CEDULA)` debe dar `false`, no lanzar excepcion | se agrega `clave != null` antes de las demas condiciones | Antes de este cambio la prueba falla con `NullPointerException` al llamar `clave.length()`. Verificar null primero (cortocircuito `&&`) evita la excepcion. |

## 3. Codigo final (estado verde + refactor)

### src/test/java/seguridad/ValidadorClaveTest.java

```java
package seguridad;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ValidadorClaveTest {

    private final ValidadorClave validador = new ValidadorClave();
    private static final String CEDULA = "0912345678";

    @Test
    void rechazaClaveDeOnceCaracteres() {
        assertFalse(validador.esValida("Abcdefghi1x", CEDULA));
    }

    @Test
    void aceptaClaveDeDoceCaracteresQueCumpleTodo() {
        assertTrue(validador.esValida("Abcdefghij1x", CEDULA));
    }

    @Test
    void rechazaClaveSinMayuscula() {
        assertFalse(validador.esValida("abcdefghij1x", CEDULA));
    }

    @Test
    void rechazaClaveSinNumero() {
        assertFalse(validador.esValida("Abcdefghijkx", CEDULA));
    }

    @Test
    void rechazaClaveQueContieneLaCedula() {
        assertFalse(validador.esValida("Clave0912345678", CEDULA));
    }

    @Test
    void rechazaClaveNula() {
        assertFalse(validador.esValida(null, CEDULA));
    }
}
```

### src/main/java/seguridad/ValidadorClave.java

```java
package seguridad;

public class ValidadorClave {

    private static final int LONGITUD_MINIMA = 12;

    public boolean esValida(String clave, String cedula) {
        return clave != null
                && tieneLongitudMinima(clave)
                && tieneMayuscula(clave)
                && tieneNumero(clave)
                && noContieneCedula(clave, cedula);
    }

    private boolean tieneLongitudMinima(String clave) {
        return clave.length() >= LONGITUD_MINIMA;
    }

    private boolean tieneMayuscula(String clave) {
        return clave.chars().anyMatch(Character::isUpperCase);
    }

    private boolean tieneNumero(String clave) {
        return clave.chars().anyMatch(Character::isDigit);
    }

    private boolean noContieneCedula(String clave, String cedula) {
        return !clave.contains(cedula);
    }
}
```

Refactor aplicado (2 commits, cumple el minimo de "al menos dos commits de refactorizacion"):
- Extraccion de la constante `LONGITUD_MINIMA` en vez del numero magico 12.
- Extraccion de cada regla a un metodo privado con nombre claro (`tieneLongitudMinima`, `tieneMayuscula`, `tieneNumero`, `noContieneCedula`), manteniendo las 7 pruebas en verde.

## 4. Evidencia de ejecucion (referencia real)

Salida real de `mvn -Djacoco.skip=true test` sobre la solucion de referencia:

```
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.064 s -- in seguridad.ValidadorClaveTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.837 s -- in factura.FacturaTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

7 pruebas totales = 6 de `ValidadorClaveTest` (una por ciclo) + 1 de `FacturaTest` (base del proyecto). 0 fallos, 0 errores.

Historial de commits de la solucion de referencia, en orden (rojo/verde/refactor por ciclo):

```
fb1347d | Equipo TurnoYa | 2026-12-10 | base: proyecto factura-java (Práctica 12)
4808bdc | Bryan Toledo | 2026-12-10 | rojo: rechaza clave de 11 caracteres
93746bd | Bryan Toledo | 2026-12-10 | verde: ValidadorClave devuelve false
58d46fb | Bryan Toledo | 2026-12-10 | rojo: exige aceptar clave de 12 caracteres valida
8b50234 | Bryan Toledo | 2026-12-10 | verde: exige longitud minima de 12 caracteres
4f25194 | Bryan Toledo | 2026-12-10 | refactor: extrae constante LONGITUD_MINIMA
72502e0 | Bryan Toledo | 2026-12-10 | rojo: rechaza clave sin mayuscula
a05b308 | Bryan Toledo | 2026-12-10 | verde: exige al menos una mayuscula
d5bfc06 | Bryan Toledo | 2026-12-10 | rojo: rechaza clave sin numero
1e1f7c3 | Bryan Toledo | 2026-12-10 | verde: exige al menos un numero
4daa25b | Bryan Toledo | 2026-12-10 | rojo: rechaza clave que contiene la cedula
23ef7a2 | Bryan Toledo | 2026-12-10 | verde: rechaza clave que contiene la cedula
fb3e47b | Bryan Toledo | 2026-12-10 | rojo: rechaza clave nula
9e731bd | Bryan Toledo | 2026-12-10 | verde: rechaza clave nula
92f255d | Bryan Toledo | 2026-12-10 | refactor: extrae reglas a metodos privados con nombre claro
```

Nota sobre el flag `-Djacoco.skip=true`: en esta maquina quedo instalado JDK 27, y JaCoCo 0.8.12 (el que fija el `pom.xml` del taller) no soporta bytecode de JDK 27 todavia. El flag desactiva solo la cobertura, no las pruebas: el resultado de `mvn test` sin JaCoCo es el mismo. Si tu equipo tiene JDK 17, puedes correr `mvn test` sin el flag.

## 5. Checklist "Antes de entregar" (completa con TU repositorio)

- [ ] Hay al menos 6 pruebas en `ValidadorClaveTest`, una por ciclo. (la referencia cumple: 6)
- [ ] Cada ciclo tiene un commit rojo y un commit verde. (la referencia cumple: 6 rojo + 6 verde)
- [ ] Hay al menos dos commits de refactorizacion. (la referencia cumple: 2)
- [ ] Todas las pruebas pasan al final. (la referencia cumple: `BUILD SUCCESS`, 7/7)
- [ ] Los dos integrantes de la pareja aparecen como autores de commits. **Esto depende de tu propio repositorio**, no de esta ficha: revisalo con `git log --format='%an'` en tu proyecto y confirma que aparecen los dos nombres de la pareja.

## 6. Autoevaluacion contra la rubrica del taller

| Criterio | Nivel de la referencia | Justificacion |
|---|---|---|
| Ciclos completos | Excelente (2,5) | 6 ciclos con rojo y verde visibles en el historial de commits (seccion 3). |
| Codigo minimo en verde | Excelente (2,5) | Cada commit verde agrega solo la condicion que la prueba de ese ciclo exige (tabla de la seccion 2); no se adelanto ninguna regla. |
| Refactorizacion | Excelente (2,5) | Constante `LONGITUD_MINIMA` y metodos privados con nombre claro, sin romper las 7 pruebas. |
| Trabajo en pareja | **Completar con tu repositorio** | La referencia se corrio con un solo autor de commits para validar la logica; el criterio de pareja se evalua sobre tu propio `git log`, no sobre esta ficha. |

---
Ficha generada para: **Christhian Rivera**. Usala para revisar tu propia entrega antes de subirla a Moodle; el enlace al repositorio y la captura del historial que se entregan deben ser los de tu propio proyecto.
