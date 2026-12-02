# CanchaYa

Sistema web para reservar y cobrar canchas sintéticas. Evita los horarios cruzados, registra cada pago y da a cada rol solo los permisos que necesita.

Proyecto académico de Programación en Java (Universitaria Tecnológica de Santander), desarrollado con Scrum y Desarrollo Dirigido por Especificaciones (SDD).

## Qué hace

**Terminado**
- Página de inicio (landing) y creación de cuentas de cliente.
- Inicio de sesión con 5 roles: Administrador, Recepcionista, Cliente, Mantenimiento y Auditor. Cada rol ve un menú distinto.
- Canchas: crear, activar, desactivar y eliminar (solo si no tienen historial de reservas).
- Tarifas por hora en 4 jornadas: lunes a viernes de día y de noche, sábado y domingo de día y de noche.
- Disponibilidad por cancha y por fecha, con calendario.
- Reservas sin traslapes: aunque dos personas pidan el mismo horario a la vez, solo una lo consigue.
- Abonos y pagos: el cliente abona entre el 30 % y el total, y puede pagar todo. El saldo lo registra la recepción cuando lo recibe en la cancha.
- Si el abono no llega en 2 horas, el horario se libera solo.
- Cancelación de reservas, que deja el horario libre.
- Cada cliente ve únicamente sus propias reservas.
- Mantenimiento: bloquea horarios de una cancha con su motivo, y esos horarios no se pueden reservar.
- Auditor y Administrador: consultan la bitácora de operaciones, que registra quién hizo qué y cuándo, incluidos los accesos denegados.

**Pendiente (Sprint 3)**
- Crear usuarios desde el Administrador y recuperar contraseña.
- Penalización por cancelación tardía y su exoneración por el Administrador.
- Alertas y reportes de ocupación e ingresos.
- Pruebas automatizadas y despliegue.

## Tecnologías
Java 21, Spring Boot, Spring Data JPA, Spring Security, Thymeleaf, Bootstrap y MySQL.

## Cómo ejecutarlo
1. Instalar JDK 21 y MySQL (por ejemplo, con XAMPP) y dejar MySQL encendido.
2. Abrir el proyecto en Spring Tools: File > Import > Maven > Existing Maven Projects.
3. Ejecutar `CanchayaApplication` (Run As > Spring Boot App).
4. Abrir http://localhost:8081

La base `canchaya_db` y sus tablas se crean solas al arrancar.

## Usuarios de prueba (datos ficticios)
Contraseña de todos: `Prueba123`

| Nombre | Rol | Correo |
|---|---|---|
| Carlos Mendoza | Administrador | admin@canchaya.test |
| Laura Rojas | Recepcionista | recepcion@canchaya.test |
| Miguel Diaz | Cliente | miiguelin2006@gmail.com |
| Andrés Quintero | Mantenimiento | mantenimiento@canchaya.test |
| Valentina Ortiz | Auditor | auditor@canchaya.test |

Estos usuarios se crean solo en el perfil `dev`. Cualquier persona puede crear su propia cuenta de cliente en `/registro`.

## Qué puede hacer cada rol
| Rol | Permisos |
|---|---|
| Administrador | Crea y elimina canchas, define tarifas, supervisa y cancela reservas, y consulta la bitácora |
| Recepcionista | Reserva a nombre de un cliente, registra el saldo recibido y cancela reservas |
| Cliente | Reserva, abona, paga todo, cancela y ve solo sus reservas |
| Mantenimiento | Bloquea y desbloquea horarios por mantenimiento y consulta la agenda |
| Auditor | Consulta la bitácora de operaciones |

## Base de datos
Siete tablas: `usuario`, `cancha`, `tarifa`, `reserva`, `pago`, `bloqueo` y `bitacora`.

Una reserva activa guarda una clave única con la cancha, la fecha y la hora. La base de datos rechaza una segunda reserva con la misma clave, y así evita la doble reserva. Cuando la reserva se cancela o se libera, la clave se borra y el horario vuelve a estar disponible.

## Estructura del código
| Paquete | Contenido |
|---|---|
| `com.canchaya.controller` | Reciben las peticiones y devuelven las pantallas |
| `com.canchaya.service` | Reglas de negocio |
| `com.canchaya.repository` | Acceso a la base de datos |
| `com.canchaya.domain` | Entidades (Usuario, Cancha, Tarifa, Reserva, Pago, Bloqueo y Bitacora) |
| `com.canchaya.security` | Spring Security: login, roles, contraseñas cifradas y auditoría de ingresos |
| `com.canchaya.config` | Menú por rol, auditoría de operaciones y datos de prueba |

## Configuración
| Perfil | Uso | Archivo |
|---|---|---|
| `dev` (por defecto) | Desarrollo en el computador | `application-dev.properties` |
| `prod` | Despliegue | `application-prod.properties` |

Variables de entorno: `DB_URL`, `DB_USER`, `DB_PASS`, `PORT` y `SPRING_PROFILES_ACTIVE`.
En `dev` los valores por defecto son `root` y clave vacía. En `prod` ninguna clave se escribe en el código.

## Documentación
La constitución, la especificación, el plan técnico y las tareas están en la carpeta `specs/001-canchaya`.

## Capturas de pantalla

### Landing
![Landing](docs/img/01-landing.png)

### Inicio de sesión
![Inicio de sesión](docs/img/02-login.png)

### Panel de inicio
![Panel de inicio](docs/img/03-inicio.png)

### Canchas y tarifas
![Canchas y tarifas](docs/img/04-disponibilidad.png)

### Mantenimiento
![Disponibilidad](docs/img/05-mantenimiento.png)

### Bitácora
![Bitácora](docs/img/06-bitacora.png)


## Equipo
- Miguel Angel Diaz Ortega
- Nicolas Chanaga Jaimes

Docente (Product Owner): Julián Barney Jaimes Rincón
