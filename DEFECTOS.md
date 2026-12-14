# Defectos encontrados en Factura

## 1. `agregar` no valida la cantidad (R1)

**Pruebas que lo revelan:** `agregarConCantidadCeroLanzaExcepcion`, `agregarConCantidadNegativaLanzaExcepcion`.

`agregar(codigo, cantidad)` nunca comprueba que `cantidad` sea 1 o más. Llamar a `factura.agregar("CUADERNO", 0)` o `factura.agregar("CUADERNO", -2)` no lanza `IllegalArgumentException` como pide R1; la línea se agrega igual a la factura.

## 2. `total` no aplica el descuento antes del IVA (R4 y R6)

**Pruebas que lo revelan:** `totalConDiezPorCientoDeDescuento`, `totalConDescuentoDeCienPorCientoEsCero`.

`total()` calcula `subtotal() * (1 + IVA) - descuento()`, es decir, el IVA se calcula sobre el subtotal completo y el descuento se resta después. Según R4 y R6, el descuento se aplica al subtotal antes del IVA: `total = subtotal - descuento + iva`, con `iva = (subtotal - descuento) * 0.15`.

Con subtotal 100 y 10 % de descuento, el resultado correcto es 103,50 (subtotal 100 − descuento 10 + IVA 13,50), pero `total()` da 105,00.

Con subtotal 100 y 100 % de descuento, el resultado correcto es 0,00, pero `total()` da 15,00 (comprobado con subtotal 10 en la prueba, que da 1,50 en vez de 0,00).
