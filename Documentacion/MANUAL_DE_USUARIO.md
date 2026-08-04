# Manual de Usuario — Sistema Polaris

**Polarís Café & Waffles** es un sistema web para gestionar pedidos de una cafetería.
Permite al **cliente** armar su pedido, al **empleado** atender los pedidos en cocina
(cambiar estados y cancelar pedidos) y al **administrador** gestionar empleados y ver
las estadísticas de ventas.

---

## 1. Cómo acceder al sistema

### 1.1 Requisitos

- Frontend (Angular): `http://localhost:4200`
- Backend (Spring Boot): `http://localhost:8080`
- Base de datos MySQL: `dbpolaris2025`

Para poner en marcha el proyecto:

```bash
# 1) Backend (desde la carpeta Backend)
mvn spring-boot:run

# 2) Frontend (desde la carpeta appproyectoig2025)
ng serve
```

Luego abre el navegador en `http://localhost:4200`.

### 1.2 Usuarios de prueba

| Rol         | Usuario | Contraseña |
|-------------|---------|------------|
| Administrador | `admin`  | `123456` |
| Empleado    | `Pedro`  | `123456` |

> Nota: las contraseñas están cifradas con BCrypt en la base de datos.
> Si la base de datos ya existía, ejecutar `BaseDatos/datos base/migracion_sprint4_auditoria.sql`.

---

## 2. Roles del sistema

| Rol           | ¿Qué puede hacer? |
|---------------|-------------------|
| **Cliente**   | Explorar el menú, agregar productos al carrito, confirmar el pedido y seguir su estado en tiempo real. No necesita iniciar sesión. |
| **Empleado**  | Ver los pedidos activos, ver el detalle de cada pedido, avanzar su estado (Espera → Preparación → Listo → Entregado) y cancelar pedidos con motivo. |
| **Administrador** | Todo lo del empleado, más: registrar nuevos empleados y consultar las estadísticas de ventas del local. |

---

## 3. Vista del cliente (usuario final)

El cliente entra al sistema desde `http://localhost:4200` **sin iniciar sesión**.

![Inicio - Categorías del menú](capturas/01-inicio.png)

### 3.1 Navegar por las categorías

1. Al entrar se muestra la portada con las **categorías** del menú (Jugos, Cafés, Frappes, Waffles, etc.).
2. Haz clic en una categoría para ver sus productos.

![Lista de productos de una categoría](capturas/02-productos.png)

### 3.2 Agregar productos al carrito

1. En la lista de productos, haz clic en el producto que deseas.
2. En el caso de los **Waffles**, se abrirá una ventana para personalizar tu waffle:
   - Selecciona las **salsas** (chocolate, manjar, miel…).
   - Selecciona los **toppings** (fresa, plátano, helado, oreo…).
   - Respeta el máximo de salsas/toppings permitidos; el sistema te avisa si te excedes.
3. Confirma la selección y el producto se añadirá al carrito.

![Personalización de un waffle (salsas y toppings)](capturas/03-waffle-extras.png)

### 3.3 Revisar el carrito

- En el carrito puedes:
  - **Sumar o restar** la cantidad de cada producto (`+` / `−`).
  - **Eliminar** un producto con el botón de basura.
  - Ver el **total a pagar** en soles (S/.).

![Carrito de compras](capturas/04-carrito.png)

### 3.4 Finalizar el pedido

Pulsa **"Comprar ahora"** y completa el formulario:

1. **Nombre del cliente**: ingresa tu nombre completo.
2. **Destino de entrega**:
   - **Para llevar (LLEVAR)**: el pedido se recoge en mostrador.
   - **Mesa (MESA)**: elige el número de mesa (las ocupadas aparecen deshabilitadas).
3. **Método de pago**:
   - **Efectivo**: se indica que pases a la caja principal.
   - **Yape**: aparece el número de Yape a pagar (984 045 034).
4. Pulsa **"CONFIRMAR PEDIDO POLARIS"**.

![Finalizar pedido - datos del cliente, destino y método de pago](capturas/05-checkout.png)

### 3.5 Seguir el estado del pedido en tiempo real

Después de confirmar, el sistema te lleva a la pantalla **"Estado de tu pedido"**, que
se actualiza automáticamente cada 5 segundos:

| Estado | Mensaje que ve el cliente |
|--------|---------------------------|
| En espera | "Tu pedido está en cola de espera" |
| En preparación | "Nuestros baristas están trabajando en tu pedido" |
| Listo | "Puedes pasar a recogerlo en mostrador" |

![Estado del pedido: en espera](capturas/06-estado-espera.png)

![Estado del pedido: en preparación](capturas/07-estado-preparacion.png)

![Estado del pedido: listo](capturas/08-estado-listo.png)

Cuando el pedido esté **listo**, acércate al mostrador a recogerlo.

---

## 4. Vista del empleado

### 4.1 Iniciar sesión

1. Ve a `http://localhost:4200/login`.
2. Ingresa tu usuario y contraseña (por ejemplo, `Pedro` / `123456`).
3. Pulsa **Iniciar Sesión**. Si las credenciales son incorrectas, verás el mensaje
   "Credenciales incorrectas".

![Pantalla de inicio de sesión](capturas/09-login.png)

### 4.2 Panel de pedidos activos

Al entrar verás la pantalla **"Pedidos Activos"** con una tarjeta por cada pedido.
Cada tarjeta muestra:

- **Estado** del pedido (ESPERA / PREPARACION / LISTO / ENTREGADO / CANCELADO).
- **Cliente** y **hora** en que se realizó.
- **Total** a pagar y **método de pago**.
- **Mesa** asignada (si el pedido es para mesa).

Si no hay pedidos pendientes, se muestra "¡Todo al día!".

![Panel de pedidos del empleado](capturas/10-panel-empleado.png)

### 4.3 Ver el detalle de un pedido

1. Pulsa el botón **"Ver Detalle"** de la tarjeta.
2. Se abre una ventana modal con:
   - Datos del cliente, hora, método de pago y mesa.
   - **Productos** del pedido (nombre, cantidad y precio).
   - **Total a pagar**.
   - Zona para **cambiar el estado** y botón **"Cancelar pedido"**.

![Detalle de un pedido](capturas/11-detalle-pedido.png)

### 4.4 Cambiar el estado de un pedido

El ciclo de vida de un pedido es **obligatorio** y no se pueden saltar pasos:

```
ESPERA → PREPARACION → LISTO → ENTREGADO
```

Existen dos formas de cambiarlo:

- **Acciones rápidas** (en la tarjeta): botón ▶ para pasar a **Preparación** y botón
  ✔ para marcar como **Listo**.
- **En el modal de detalle**: botones "Espera", "Preparando", "Listo" y "Entregado".

Reglas importantes:

- Solo se permite la transición **siguiente** (por ejemplo, de ESPERA solo se puede
  ir a PREPARACION). Si intentas saltar un paso, el sistema mostrará un error.
- Una vez **ENTREGADO** o **CANCELADO**, el pedido ya no se puede modificar.

> Al marcar un pedido como **LISTO**, el cliente verá en su pantalla "¡Pedido listo!".
> Después de entregarlo al cliente, márcalo como **ENTREGADO**.

### 4.5 Cancelar un pedido

1. Abre el detalle del pedido.
2. Pulsa **"Cancelar pedido"**.
3. Escribe el **motivo de la cancelación** (campo obligatorio).
4. Confirma. El pedido pasará a estado **CANCELADO** y el motivo quedará registrado
   y visible en el detalle.

No se puede cancelar un pedido que ya está **ENTREGADO** o **CANCELADO**.

![Pedido cancelado con motivo registrado](capturas/12-pedido-cancelado.png)

---

## 5. Vista del administrador

### 5.1 Iniciar sesión

Ingresa en `http://localhost:4200/login` con el usuario `admin` y la contraseña
`123456`.

### 5.2 Gestión de pedidos

El administrador también puede atender pedidos desde el panel **"Pedidos Activos"**,
con las mismas funciones que el empleado (ver detalle, cambiar estados y cancelar).

![Panel de pedidos del administrador](capturas/13-panel-admin.png)

### 5.3 Registrar nuevos empleados

El administrador puede dar de alta nuevos empleados desde el backend
(`POST /empleado/insert`). Cada empleado se registra con nombre y contraseña, la cual
se guarda **cifrada con BCrypt**. Los nuevos empleados podrán iniciar sesión con sus
propias credenciales.

### 5.4 Consultar estadísticas de ventas

En el **Dashboard** (ruta `/estadistica`) el administrador puede ver:

- **Ventas de la semana**: gráfico de barras con el total vendido por día (S/.).
- **Producto estrella**: ranking de los productos más vendidos en un rango de fechas
  (por defecto, los últimos 7 días).

![Dashboard de estadísticas de ventas](capturas/14-estadisticas.png)

---

## 6. Glosario de estados del pedido

| Estado | Significado | ¿Puede seguir avanzando? |
|--------|-------------|--------------------------|
| **ESPERA** | Pedido recién creado, en cola. | Sí → PREPARACION |
| **PREPARACION** | El personal está preparando el pedido. | Sí → LISTO |
| **LISTO** | Pedido terminado, listo para entregar. | Sí → ENTREGADO |
| **ENTREGADO** | Pedido entregado al cliente. | No |
| **CANCELADO** | Pedido cancelado (con motivo). | No |

---

## 7. Preguntas frecuentes

**¿Por qué no puedo cambiar un pedido de ESPERA a LISTO?**
Porque el sistema solo permite transiciones consecutivas (ESPERA → PREPARACION → LISTO).
Primero debes marcar el pedido como "Preparación".

**¿El motivo de cancelación es obligatorio?**
Sí. El sistema rechaza la cancelación si el motivo está vacío.

**¿Puedo cancelar un pedido ya entregado?**
No. Los pedidos ENTREGADO y CANCELADO no se pueden modificar.

**¿Cuánto dura la sesión iniciada?**
El token de acceso tiene una validez de 1 hora. Al expirar, vuelve a iniciar sesión.

**¿Los adicionales (salsas/toppings) aumentan el precio?**
En el esquema actual los adicionales no agregan costo; el total se calcula con
`precio del producto × cantidad`, y el backend lo recalcula automáticamente en cada
operación del carrito.
