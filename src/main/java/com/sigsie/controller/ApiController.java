package com.sigsie.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ApiController {
 private final JdbcTemplate db;
 public ApiController(JdbcTemplate db){this.db=db;}

 private String s(Map<String,Object> m,String k){Object v=m.get(k);return v==null?"":v.toString().trim();}
 private int i(Map<String,Object> m,String k){try{return Integer.parseInt(s(m,k));}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El campo "+k+" debe ser numérico.");}}
 private BigDecimal money(Map<String,Object> m,String k){try{return new BigDecimal(s(m,k));}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El valor de "+k+" no es válido.");}}
 private void required(Map<String,Object> m,String... keys){for(String k:keys)if(s(m,k).isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El campo "+k+" es obligatorio.");}
 private void exists(String sql,int id,String entity){Integer n=db.queryForObject(sql,Integer.class,id);if(n==null||n==0)throw new ResponseStatusException(HttpStatus.NOT_FOUND,entity+" no encontrado.");}

 // CLIENTES
 @GetMapping("/clientes") public List<Map<String,Object>> clientes(){return db.queryForList("SELECT id_cliente,nombre,documento,telefono,correo,direccion,tipo_cliente FROM cliente ORDER BY id_cliente DESC");}
 @PostMapping("/clientes") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> crearCliente(@RequestBody Map<String,Object> m){
  required(m,"nombre","documento","telefono","correo","direccion","tipoCliente");
  db.update("INSERT INTO cliente(nombre,documento,telefono,correo,direccion,tipo_cliente) VALUES(?,?,?,?,?,?)",s(m,"nombre"),s(m,"documento"),s(m,"telefono"),s(m,"correo"),s(m,"direccion"),s(m,"tipoCliente"));
  return ultimo("cliente","id_cliente");
 }
 @PutMapping("/clientes/{id}") public Map<String,Object> editarCliente(@PathVariable int id,@RequestBody Map<String,Object> m){
  exists("SELECT COUNT(*) FROM cliente WHERE id_cliente=?",id,"Cliente");required(m,"nombre","documento","telefono","correo","direccion","tipoCliente");
  db.update("UPDATE cliente SET nombre=?,documento=?,telefono=?,correo=?,direccion=?,tipo_cliente=? WHERE id_cliente=?",s(m,"nombre"),s(m,"documento"),s(m,"telefono"),s(m,"correo"),s(m,"direccion"),s(m,"tipoCliente"),id);
  return Map.of("mensaje","Cliente actualizado");
 }
 @DeleteMapping("/clientes/{id}") public Map<String,String> borrarCliente(@PathVariable int id){
  try{int n=db.update("DELETE FROM cliente WHERE id_cliente=?",id);if(n==0)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Cliente no encontrado.");return Map.of("mensaje","Cliente eliminado.");}
  catch(org.springframework.dao.DataIntegrityViolationException e){throw new ResponseStatusException(HttpStatus.CONFLICT,"No se puede eliminar: el cliente tiene solicitudes relacionadas.");}
 }

 // TECNICOS
 @GetMapping("/tecnicos") public List<Map<String,Object>> tecnicos(){return db.queryForList("SELECT id_tecnico,nombre,documento,telefono,correo,especialidad,estado FROM tecnico ORDER BY id_tecnico DESC");}
 @PostMapping("/tecnicos") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> crearTecnico(@RequestBody Map<String,Object> m){
  required(m,"nombre","documento","telefono","correo","especialidad","estado");
  db.update("INSERT INTO tecnico(nombre,documento,telefono,correo,especialidad,estado) VALUES(?,?,?,?,?,?)",s(m,"nombre"),s(m,"documento"),s(m,"telefono"),s(m,"correo"),s(m,"especialidad"),s(m,"estado"));
  return ultimo("tecnico","id_tecnico");
 }
 @PutMapping("/tecnicos/{id}") public Map<String,String> editarTecnico(@PathVariable int id,@RequestBody Map<String,Object> m){
  exists("SELECT COUNT(*) FROM tecnico WHERE id_tecnico=?",id,"Técnico");required(m,"nombre","documento","telefono","correo","especialidad","estado");
  db.update("UPDATE tecnico SET nombre=?,documento=?,telefono=?,correo=?,especialidad=?,estado=? WHERE id_tecnico=?",s(m,"nombre"),s(m,"documento"),s(m,"telefono"),s(m,"correo"),s(m,"especialidad"),s(m,"estado"),id);
  return Map.of("mensaje","Técnico actualizado.");
 }
 @DeleteMapping("/tecnicos/{id}") public Map<String,String> borrarTecnico(@PathVariable int id){
  try{int n=db.update("DELETE FROM tecnico WHERE id_tecnico=?",id);if(n==0)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Técnico no encontrado.");return Map.of("mensaje","Técnico eliminado.");}
  catch(org.springframework.dao.DataIntegrityViolationException e){throw new ResponseStatusException(HttpStatus.CONFLICT,"No se puede eliminar: el técnico está asignado a solicitudes.");}
 }

 // SERVICIOS ELÉCTRICOS
 @GetMapping("/servicios") public List<Map<String,Object>> servicios(){return db.queryForList("SELECT id_servicio,nombre_servicio,descripcion,tipo_instalacion,valor_estimado,estado FROM servicio_electrico ORDER BY id_servicio DESC");}
 @PostMapping("/servicios") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> crearServicio(@RequestBody Map<String,Object> m){
  required(m,"nombreServicio","descripcion","tipoInstalacion","valorEstimado","estado");
  db.update("INSERT INTO servicio_electrico(nombre_servicio,descripcion,tipo_instalacion,valor_estimado,estado) VALUES(?,?,?,?,?)",s(m,"nombreServicio"),s(m,"descripcion"),s(m,"tipoInstalacion"),money(m,"valorEstimado"),s(m,"estado"));
  return ultimo("servicio_electrico","id_servicio");
 }
 @PutMapping("/servicios/{id}") public Map<String,String> editarServicio(@PathVariable int id,@RequestBody Map<String,Object> m){
  exists("SELECT COUNT(*) FROM servicio_electrico WHERE id_servicio=?",id,"Servicio");required(m,"nombreServicio","descripcion","tipoInstalacion","valorEstimado","estado");
  db.update("UPDATE servicio_electrico SET nombre_servicio=?,descripcion=?,tipo_instalacion=?,valor_estimado=?,estado=? WHERE id_servicio=?",s(m,"nombreServicio"),s(m,"descripcion"),s(m,"tipoInstalacion"),money(m,"valorEstimado"),s(m,"estado"),id);
  return Map.of("mensaje","Servicio actualizado.");
 }
 @DeleteMapping("/servicios/{id}") public Map<String,String> borrarServicio(@PathVariable int id){
  try{int n=db.update("DELETE FROM servicio_electrico WHERE id_servicio=?",id);if(n==0)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Servicio no encontrado.");return Map.of("mensaje","Servicio eliminado.");}
  catch(org.springframework.dao.DataIntegrityViolationException e){throw new ResponseStatusException(HttpStatus.CONFLICT,"No se puede eliminar: el servicio tiene solicitudes relacionadas.");}
 }

 // SOLICITUDES
 @GetMapping("/solicitudes") public List<Map<String,Object>> solicitudes(){return db.queryForList("""
  SELECT ss.id_solicitud,ss.fecha_solicitud,ss.descripcion_problema,ss.direccion_servicio,ss.estado_solicitud,
  c.nombre AS nombre_cliente,c.telefono,c.correo,se.nombre_servicio,se.tipo_instalacion,
  t.nombre AS nombre_tecnico
  FROM solicitud_servicio ss JOIN cliente c ON c.id_cliente=ss.id_cliente
  JOIN servicio_electrico se ON se.id_servicio=ss.id_servicio
  LEFT JOIN tecnico t ON t.id_tecnico=ss.id_tecnico ORDER BY ss.id_solicitud DESC
 """);}
 @PostMapping("/solicitudes") @ResponseStatus(HttpStatus.CREATED) @Transactional public Map<String,Object> crearSolicitud(@RequestBody Map<String,Object> m){
  required(m,"nombre","documento","telefono","correo","direccionCliente","tipoCliente","direccionServicio","descripcionProblema","idServicio");
  int servicio=i(m,"idServicio");exists("SELECT COUNT(*) FROM servicio_electrico WHERE id_servicio=? AND estado='Activo'",servicio,"Servicio activo");
  List<Integer> found=db.query("SELECT id_cliente FROM cliente WHERE documento=?", (rs,n)->rs.getInt(1),s(m,"documento"));
  int cliente;
  if(found.isEmpty()){db.update("INSERT INTO cliente(nombre,documento,telefono,correo,direccion,tipo_cliente) VALUES(?,?,?,?,?,?)",s(m,"nombre"),s(m,"documento"),s(m,"telefono"),s(m,"correo"),s(m,"direccionCliente"),s(m,"tipoCliente"));cliente=ultimoId();}
  else {cliente=found.get(0);db.update("UPDATE cliente SET nombre=?,telefono=?,correo=?,direccion=?,tipo_cliente=? WHERE id_cliente=?",s(m,"nombre"),s(m,"telefono"),s(m,"correo"),s(m,"direccionCliente"),s(m,"tipoCliente"),cliente);}
  db.update("INSERT INTO solicitud_servicio(fecha_solicitud,descripcion_problema,direccion_servicio,estado_solicitud,id_cliente,id_tecnico,id_servicio) VALUES(?,?,?,'Pendiente',?,NULL,?)",LocalDate.now(),s(m,"descripcionProblema"),s(m,"direccionServicio"),cliente,servicio);
  return Map.of("idSolicitud",ultimoId(),"mensaje","Solicitud registrada.");
 }
 @PutMapping("/solicitudes/{id}") public Map<String,String> actualizarSolicitud(@PathVariable int id,@RequestBody Map<String,Object> m){
  exists("SELECT COUNT(*) FROM solicitud_servicio WHERE id_solicitud=?",id,"Solicitud");
  required(m,"estadoSolicitud");
  String tecnico=s(m,"idTecnico");
  if("0".equals(tecnico)){
   db.update("UPDATE solicitud_servicio SET estado_solicitud=?,id_tecnico=NULL WHERE id_solicitud=?",s(m,"estadoSolicitud"),id);
  } else if(!tecnico.isBlank()){
   int tid=i(m,"idTecnico");
   exists("SELECT COUNT(*) FROM tecnico WHERE id_tecnico=? AND estado='Activo'",tid,"Técnico activo");
   db.update("UPDATE solicitud_servicio SET estado_solicitud=?,id_tecnico=? WHERE id_solicitud=?",s(m,"estadoSolicitud"),tid,id);
  } else {
   db.update("UPDATE solicitud_servicio SET estado_solicitud=? WHERE id_solicitud=?",s(m,"estadoSolicitud"),id);
  }
  return Map.of("mensaje","Solicitud actualizada.");
 }

 // REPORTES
 @GetMapping("/reportes") public List<Map<String,Object>> reportes(){return db.queryForList("""
  SELECT r.id_reporte,r.fecha_reporte,r.descripcion_trabajo,r.materiales_utilizados,r.observaciones,r.resultado,
  ss.id_solicitud,c.nombre AS nombre_cliente,se.nombre_servicio
  FROM reporte_servicio r JOIN solicitud_servicio ss ON ss.id_solicitud=r.id_solicitud
  JOIN cliente c ON c.id_cliente=ss.id_cliente JOIN servicio_electrico se ON se.id_servicio=ss.id_servicio
  ORDER BY r.id_reporte DESC
 """);}
 @PostMapping("/reportes") @ResponseStatus(HttpStatus.CREATED) @Transactional public Map<String,Object> crearReporte(@RequestBody Map<String,Object> m){
  required(m,"fechaReporte","descripcionTrabajo","materialesUtilizados","observaciones","resultado","idSolicitud");
  int sol=i(m,"idSolicitud");exists("SELECT COUNT(*) FROM solicitud_servicio WHERE id_solicitud=?",sol,"Solicitud");
  Integer already=db.queryForObject("SELECT COUNT(*) FROM reporte_servicio WHERE id_solicitud=?",Integer.class,sol);
  if(already!=null&&already>0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Esta solicitud ya tiene un reporte registrado.");
  LocalDate fecha;
  try { fecha=LocalDate.parse(s(m,"fechaReporte")); }
  catch (Exception ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"La fecha del reporte no tiene un formato válido."); }
  db.update("INSERT INTO reporte_servicio(fecha_reporte,descripcion_trabajo,materiales_utilizados,observaciones,resultado,id_solicitud) VALUES(?,?,?,?,?,?)",fecha,s(m,"descripcionTrabajo"),s(m,"materialesUtilizados"),s(m,"observaciones"),s(m,"resultado"),sol);
  db.update("UPDATE solicitud_servicio SET estado_solicitud='Finalizado' WHERE id_solicitud=?",sol);
  return Map.of("idReporte",ultimoId(),"mensaje","Reporte registrado y solicitud marcada como finalizada.");
 }

 private int ultimoId(){Integer id=db.queryForObject("SELECT LAST_INSERT_ID()",Integer.class);return id==null?0:id;}
 private Map<String,Object> ultimo(String tabla,String campo){return Map.of("mensaje","Registro guardado.");}
 @ExceptionHandler(EmptyResultDataAccessException.class) @ResponseStatus(HttpStatus.NOT_FOUND)
 public Map<String,String> noEncontrado(){return Map.of("error","Registro no encontrado.");}
}
