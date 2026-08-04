# Cambios — Sprint 4: Nuevos Requerimientos de Auditoría (Sistema Polaris)

Se revisó el repositorio contra el Product Backlog del documento `Ing. Software 4`
y se implementaron los 4 requerimientos que figuraban como **Pendiente** (RSF-N01,
RSNF-N02, RSF-N03, RSF-N04). RNF09 (prueba de carga con JMeter) es una actividad
de QA, no de código, y se deja indicada al final.

## RSNF-N02 — Encriptación de credenciales con BCrypt
**Problema encontrado:** `EmpleadoController.login()` comparaba la contraseña con
`.equals()` en texto plano, y `EmpleadoBusiness.insert()` guardaba la contraseña
tal cual llegaba, sin cifrar.

**Cambios:**
- `SecurityConfig`: nuevo bean `PasswordEncoder` (`BCryptPasswordEncoder`).
- `EmpleadoBusiness.insert()`: cifra la contraseña con `passwordEncoder.encode()`
  antes de persistir. `getAll()` ya no expone el hash en las respuestas.
- `EmpleadoController.login()`: usa `passwordEncoder.matches(password, hash)`.
- `BaseDatos/datos base/dbpolaris2025.sql` y nuevo script
  `migracion_sprint4_auditoria.sql`: la contraseña semilla `123456` del empleado
  `Pedro` ahora se guarda como hash BCrypt real y verificado (`$2b$10$...`).

## RSF-N03 — Validación de transición de estados
**Problema encontrado:** `cambiarEstado()` aceptaba cualquier valor de `estado`
sin validar la secuencia (se podía saltar de `ESPERA` a `LISTO` directamente).
Tampoco existían los estados `ENTREGADO` ni `CANCELADO`.

**Cambios:**
- `Pedido.EstadoPedido`: se agregan `ENTREGADO` y `CANCELADO`.
- `PedidoBusiness.cambiarEstado()`: valida contra un mapa de transiciones
  permitidas (`ESPERA→PREPARACION→LISTO→ENTREGADO`); si el salto no es válido
  o el pedido ya está `ENTREGADO`/`CANCELADO`, lanza una excepción.
- `PedidoController`: el endpoint `PUT /pedido/estado/{id}` ahora responde
  **400** con un mensaje claro ante una transición inválida.
- Frontend (`panel-empleado`): botón "Entregado" agregado; los errores del
  backend se muestran ahora en el `alert()` en vez de un mensaje genérico.

## RSF-N04 — Gestión de cancelaciones con motivo
**Problema encontrado:** no existía ningún endpoint ni campo para cancelar un
pedido con motivo obligatorio.

**Cambios:**
- `Pedido`: nuevo campo `motivoCancelacion`.
- `PedidoBusiness.cancelarPedido()`: exige motivo no vacío (**400** si falta),
  rechaza cancelar pedidos `ENTREGADO`/`CANCELADO` (**409**), y registra el
  motivo + cambia el estado a `CANCELADO`.
- Nuevo endpoint `PUT /pedido/cancelar/{idPedido}` con body `{ "motivo": "..." }`.
- Frontend: botón "Cancelar pedido" en el panel de empleado que pide el motivo
  con `prompt()` y muestra el motivo registrado en el detalle del pedido.
- *Nota:* el modelo de datos actual no incluye control de stock por producto
  (fuera del alcance del proyecto, según la sección 1.5.2 "No incluye"), por lo
  que no se implementó reversión de stock — solo trazabilidad del motivo.

## RSF-N01 — Recálculo automático del total con adicionales
**Problema encontrado:** `PedidoItemBusiness.insert()` guardaba cada ítem pero
nunca recalculaba `pedido.totalPagar`; el backend confiaba ciegamente en el
monto que enviaba el cliente al crear el pedido, lo que podía generar
discrepancias de cobro.

**Cambios:**
- `PedidoItemBusiness`: nuevo método privado `recalcularTotal()` que suma
  `cantidad * precioUnitarioFinal` de todos los ítems del pedido y actualiza
  `totalPagar` en MySQL. Se invoca automáticamente después de `insert()`.
- Nuevo método `eliminar(idItem)` + endpoint `DELETE /pedidoItem/{idItem}`:
  permite quitar un ítem del carrito ya enviado y recalcula el total.
- *Nota sobre el modelo de datos:* la tabla `acompanamiento` (toppings/salsas)
  no tiene columna de precio en el diccionario de datos del documento, por lo
  que los adicionales no agregan costo en este esquema; el total siempre se
  deriva de `producto.precioBase * cantidad` por ítem, ahora garantizado por
  el backend en cada operación sobre el carrito.

## RNF09 — Escalabilidad (100 pedidos simultáneos)
Es una prueba de carga con JMeter, no un cambio de código. Con los cambios
anteriores el endpoint `POST /pedidoItem/insert/{idPedido}` sigue siendo una
operación corta (insert + un recálculo con `SELECT` + `UPDATE`), compatible con
el pool de conexiones HikariCP ya configurado. Queda pendiente ejecutar la
prueba JMeter descrita en la Sprint Backlog y documentar el resultado en
`testing/`.

## Archivos modificados
- `Backend/.../entity/Pedido.java`
- `Backend/.../business/PedidoBusiness.java`
- `Backend/.../business/PedidoItemBusiness.java`
- `Backend/.../business/EmpleadoBusiness.java`
- `Backend/.../controller/PedidoController.java`
- `Backend/.../controller/PedidoItemController.java`
- `Backend/.../controller/EmpleadoController.java`
- `Backend/.../dto/DtoPedido.java`, `DtoPedidoDetalle.java`
- `Backend/SecurityConfig.java`
- `BaseDatos/datos base/dbpolaris2025.sql` (actualizado)
- `BaseDatos/datos base/migracion_sprint4_auditoria.sql` (nuevo — para BD ya existentes)
- `appproyectoig2025/.../service/pedido-service.ts`
- `appproyectoig2025/.../component/panel-empleado/panel-empleado.ts` / `.html` / `.css`

## Antes de desplegar
1. Si la base de datos ya existe, ejecutar
   `BaseDatos/datos base/migracion_sprint4_auditoria.sql`.
2. Si es una instalación nueva, usar el `dbpolaris2025.sql` actualizado (ya
   incluye los nuevos estados y el hash BCrypt).
3. Recompilar el backend (`mvn clean install`) — no requiere dependencias
   nuevas, `spring-boot-starter-security` ya estaba en el `pom.xml`.
