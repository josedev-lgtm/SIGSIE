# Estructura de base de datos compatible

La aplicación se conecta a la base existente `sigsie` y no crea, elimina ni altera tablas automáticamente.

Tablas y columnas utilizadas:

- `cliente`: `id_cliente`, `nombre`, `documento`, `telefono`, `correo`, `direccion`, `tipo_cliente`.
- `tecnico`: `id_tecnico`, `nombre`, `documento`, `telefono`, `correo`, `especialidad`, `estado`.
- `servicio_electrico`: `id_servicio`, `nombre_servicio`, `descripcion`, `tipo_instalacion`, `valor_estimado`, `estado`.
- `solicitud_servicio`: `id_solicitud`, `fecha_solicitud`, `descripcion_problema`, `direccion_servicio`, `estado_solicitud`, `id_cliente`, `id_tecnico`, `id_servicio`.
- `reporte_servicio`: `id_reporte`, `fecha_reporte`, `descripcion_trabajo`, `materiales_utilizados`, `observaciones`, `resultado`, `id_solicitud`.

**Seguridad:** no importes aquí un respaldo que contenga `DROP TABLE` sobre tu base de trabajo. La aplicación usa `spring.sql.init.mode=never`.
