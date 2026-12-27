# SIGSIE reconstruido — GA7-220501096-AA2-EV01

Proyecto académico con Java 17, Spring Boot 3.4.2, JdbcTemplate (JDBC), MariaDB y frontend HTML/CSS/JavaScript.

## Importante: base de datos
Este proyecto está adaptado al respaldo real de SIGSIE con estas cinco tablas:
`cliente`, `tecnico`, `servicio_electrico`, `solicitud_servicio` y `reporte_servicio`.

**No ejecutes el archivo SQL anterior que venía dentro del ZIP original ni importes un dump que contenga `DROP TABLE` sobre tu base de trabajo.** Esta aplicación no crea, elimina ni modifica la estructura automáticamente (`spring.sql.init.mode=never`). Conecta a la base `sigsie` existente.

## Requisitos
- Java JDK 17 o superior.
- Maven 3.9 o superior.
- MariaDB 10.4 o MySQL compatible.
- Base de datos `sigsie` creada con las cinco tablas indicadas.

## Conexión
Por defecto:
- URL: `jdbc:mariadb://localhost:3306/sigsie`
- Usuario: `root`
- Contraseña: vacía.

Si tu instalación usa otra contraseña, configura `DB_PASSWORD` como variable de entorno antes de iniciar. También puedes cambiar `DB_URL` y `DB_USERNAME`. No compartas contraseñas.

## Ejecutar en Windows / VS Code
1. Haz una copia de seguridad de tu carpeta anterior.
2. Extrae el ZIP en una carpeta nueva, por ejemplo `Descargas\SIGSIE_RECONSTRUIDO`.
3. Inicia MariaDB desde XAMPP si allí lo tienes instalado.
4. Abre la carpeta extraída en VS Code.
5. Abre Terminal > Nueva terminal.
6. Ejecuta `mvn clean spring-boot:run`.
7. Cuando aparezca que Tomcat inició en el puerto 8080, abre `http://localhost:8080`.

No abras `index.html` directamente ni uses Live Server: Spring Boot sirve la página y la API.

## Correcciones de esta versión
- Se conserva el esquema real de cinco tablas y los nombres de columnas del respaldo.
- Se permite retirar la asignación de técnico de una solicitud desde el panel.
- Se valida el formato de fecha del reporte y se muestra el mensaje de error de la API.
- Los formularios de actualización y reportes indican cuando no hay registros disponibles.
- La fecha predeterminada del reporte se calcula en la fecha local del equipo.

## Funciones implementadas
- Clientes: consultar, registrar, editar y eliminar (respeta claves foráneas).
- Técnicos: consultar, registrar, editar y eliminar (respeta claves foráneas).
- Servicios eléctricos: consultar, registrar, editar y eliminar (respeta claves foráneas).
- Solicitudes: registrar desde el formulario público; consulta, asignación de técnico y actualización de estado.
- Reportes: consulta y registro de un reporte por solicitud; al guardar el reporte, la solicitud pasa a estado `Finalizado`.

## Endpoints
- `/api/clientes`
- `/api/tecnicos`
- `/api/servicios`
- `/api/solicitudes`
- `/api/reportes`

## Consideraciones
- La aplicación es una versión académica local; no incorpora autenticación ni control de permisos.
- El reporte es de creación y consulta; no se incluyó edición/eliminación de reportes porque la tabla tiene una relación única por solicitud.
- El formulario de solicitud crea el cliente si el documento no existe; si ya existe, actualiza sus datos y registra la solicitud.
- No se inventan columnas `codigo`, `tipo_servicio` ni `nombre_completo`: se utilizan los nombres reales del respaldo.


## Prueba inicial recomendada
1. Inicia MariaDB y confirma que la base `sigsie` existe.
2. Ejecuta `mvn clean spring-boot:run`.
3. Abre `http://localhost:8080`.
4. Verifica que el servicio residencial existente aparezca en el formulario.
5. Registra primero un cliente de prueba desde el formulario de solicitud; después revisa Clientes y Solicitudes.
6. Crea un técnico de prueba, asígnalo a la solicitud y registra el reporte al finalizar.

La compilación y las operaciones contra MariaDB deben comprobarse en tu equipo, porque este entorno no tiene Maven ni acceso a tu servidor MariaDB local. No se afirma que la aplicación haya sido ejecutada contra tu base real.
