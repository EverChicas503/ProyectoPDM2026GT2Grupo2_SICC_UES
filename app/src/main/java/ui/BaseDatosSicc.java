package ui;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BaseDatosSicc extends SQLiteOpenHelper {
    public static final String NOMBRE_BASE_DATOS = "sicc_ues.db";
    public static final int VERSION_BASE_DATOS = 2;

    public BaseDatosSicc(Context context) {
        super(context, NOMBRE_BASE_DATOS, null, VERSION_BASE_DATOS);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        crearTablas(db);
        insertarDatosIniciales(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("PRAGMA foreign_keys=OFF");
        db.execSQL("DROP TABLE IF EXISTS solicitud");
        db.execSQL("DROP TABLE IF EXISTS requerimiento_capacitacion_unidad");
        db.execSQL("DROP TABLE IF EXISTS capacitacion");
        db.execSQL("DROP TABLE IF EXISTS usuario");
        db.execSQL("DROP TABLE IF EXISTS unidadAdministrativa");
        db.execSQL("DROP TABLE IF EXISTS rol_opcionMenu");
        db.execSQL("DROP TABLE IF EXISTS opcionMenu");
        db.execSQL("DROP TABLE IF EXISTS rol");
        onCreate(db);
        db.execSQL("PRAGMA foreign_keys=ON");
    }

    private void crearTablas(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE rol (" +
                "idRol INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombreRol TEXT(15) NOT NULL UNIQUE, " +
                "descripcion TEXT(50) NOT NULL)");

        db.execSQL("CREATE TABLE opcionMenu (" +
                "idOpcion INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombreDisplay TEXT(20) NOT NULL, " +
                "descripcion TEXT(30) NOT NULL)");

        db.execSQL("CREATE TABLE rol_opcionMenu (" +
                "idRolOpcionMenu INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombreRol TEXT(15) NOT NULL, " +
                "idOpcion INTEGER NOT NULL, " +
                "UNIQUE(nombreRol, idOpcion), " +
                "FOREIGN KEY(nombreRol) REFERENCES rol(nombreRol), " +
                "FOREIGN KEY(idOpcion) REFERENCES opcionMenu(idOpcion))");

        db.execSQL("CREATE TABLE unidadAdministrativa (" +
                "idUnidad INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombreUnidad TEXT(25) NOT NULL, " +
                "direccion TEXT(100) NOT NULL, " +
                "idJefe INTEGER, " +
                "FOREIGN KEY(idJefe) REFERENCES usuario(idUsuario))");

        db.execSQL("CREATE TABLE usuario (" +
                "idUsuario INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombreRol TEXT(15) NOT NULL, " +
                "idUnidad INTEGER NOT NULL, " +
                "nombre TEXT(20) NOT NULL, " +
                "apellido TEXT(20) NOT NULL, " +
                "contrasena TEXT(64) NOT NULL, " +
                "telefono TEXT(12) NOT NULL, " +
                "correo TEXT(25) NOT NULL UNIQUE, " +
                "activo INTEGER NOT NULL DEFAULT 1, " +
                "FOREIGN KEY(nombreRol) REFERENCES rol(nombreRol), " +
                "FOREIGN KEY(idUnidad) REFERENCES unidadAdministrativa(idUnidad))");

        db.execSQL("CREATE TABLE capacitacion (" +
                "idCap INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "tematica TEXT(20) NOT NULL, " +
                "ponente TEXT(20) NOT NULL, " +
                "empresaResponsable TEXT(20) NOT NULL, " +
                "lugar TEXT(30) NOT NULL, " +
                "fecha TEXT NOT NULL, " +
                "descripcion TEXT(150) NOT NULL, " +
                "precio REAL NOT NULL)");

        db.execSQL("CREATE TABLE requerimiento_capacitacion_unidad (" +
                "idRequerimiento INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "idUnidad INTEGER NOT NULL, " +
                "idCap INTEGER NOT NULL, " +
                "fechaRequerimiento TEXT NOT NULL, " +
                "UNIQUE(idUnidad, idCap), " +
                "FOREIGN KEY(idUnidad) REFERENCES unidadAdministrativa(idUnidad), " +
                "FOREIGN KEY(idCap) REFERENCES capacitacion(idCap))");

        db.execSQL("CREATE TABLE solicitud (" +
                "idSol INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "idUsuario INTEGER NOT NULL, " +
                "idAprobador INTEGER, " +
                "idCap INTEGER NOT NULL, " +
                "estado TEXT(10) NOT NULL, " +
                "fecha TEXT NOT NULL, " +
                "fechaDecision TEXT, " +
                "observacion TEXT, " +
                "FOREIGN KEY(idUsuario) REFERENCES usuario(idUsuario), " +
                "FOREIGN KEY(idAprobador) REFERENCES usuario(idUsuario), " +
                "FOREIGN KEY(idCap) REFERENCES capacitacion(idCap))");
    }

    private void insertarDatosIniciales(SQLiteDatabase db) {
        insertarRol(db, ContratoSicc.ROL_SOLICITANTE, "Crea y consulta solicitudes");
        insertarRol(db, ContratoSicc.ROL_DOCENTE, "Docente solicitante");
        insertarRol(db, ContratoSicc.ROL_ADMINISTRATIVO, "Administrativo solicitante");
        insertarRol(db, ContratoSicc.ROL_JEFE_AREA, "Aprueba solicitudes de unidad");
        insertarRol(db, ContratoSicc.ROL_ADMINISTRADOR, "Control total del sistema");

        insertarMenu(db, 1, "Nueva solicitud", "Crear solicitud");
        insertarMenu(db, 2, "Mis solicitudes", "Historial personal");
        insertarMenu(db, 3, "Aprobaciones", "Solicitudes de unidad");
        insertarMenu(db, 4, "Usuarios", "Gestionar usuarios");
        insertarMenu(db, 5, "Unidades", "Gestionar unidades");
        insertarMenu(db, 6, "Capacitaciones", "Gestionar cursos");
        insertarMenu(db, 7, "Necesidades", "Capacitaciones por unidad");
        insertarMenu(db, 8, "Reportes", "Consultas gerenciales");

        permitir(db, ContratoSicc.ROL_SOLICITANTE, 1);
        permitir(db, ContratoSicc.ROL_SOLICITANTE, 2);
        permitir(db, ContratoSicc.ROL_DOCENTE, 1);
        permitir(db, ContratoSicc.ROL_DOCENTE, 2);
        permitir(db, ContratoSicc.ROL_ADMINISTRATIVO, 1);
        permitir(db, ContratoSicc.ROL_ADMINISTRATIVO, 2);
        permitir(db, ContratoSicc.ROL_JEFE_AREA, 1);
        permitir(db, ContratoSicc.ROL_JEFE_AREA, 2);
        permitir(db, ContratoSicc.ROL_JEFE_AREA, 3);
        permitir(db, ContratoSicc.ROL_JEFE_AREA, 8);
        for (int opcion = 1; opcion <= 8; opcion++) {
            permitir(db, ContratoSicc.ROL_ADMINISTRADOR, opcion);
        }

        insertarUnidad(db, 1, "Administracion Central", "Ciudad Universitaria", null);
        insertarUnidad(db, 2, "Unidad Academica", "Facultad Multidisciplinaria", null);
        insertarUnidad(db, 3, "Tecnologia", "Campus UES", null);

        insertarUsuario(db, 1, ContratoSicc.ROL_ADMINISTRADOR, 1, "Admin", "UES", "Admin123",
                "2222-0001", "admin@ues.edu.sv", 1);
        insertarUsuario(db, 2, ContratoSicc.ROL_JEFE_AREA, 2, "Jefatura", "Academica", "Jefe123",
                "2222-0002", "jefe@ues.edu.sv", 1);
        insertarUsuario(db, 3, ContratoSicc.ROL_DOCENTE, 2, "Docente", "Demo", "User123",
                "2222-0003", "solicitante@ues.edu.sv", 1);
        insertarUsuario(db, 4, ContratoSicc.ROL_ADMINISTRATIVO, 3, "Administrativo", "Demo", "Administra123",
                "2222-0004", "administrativo@ues.edu.sv", 1);

        ContentValues jefe = new ContentValues();
        jefe.put("idJefe", 2);
        db.update("unidadAdministrativa", jefe, "idUnidad=?", new String[]{"2"});

        insertarCapacitacion(db, 1, "Android", "Ing. Lopez", "UES", "Lab 1", "2026-06-10",
                "Desarrollo movil Android con SQLite.", 250.00);
        insertarCapacitacion(db, 2, "Seguridad", "Lic. Ramos", "SecureSV", "Auditorio", "2026-07-15",
                "Buenas practicas de seguridad institucional.", 300.00);
        insertarCapacitacion(db, 3, "Gestion", "MSc. Perez", "INSAFORP", "Virtual", "2026-08-20",
                "Gestion de procesos administrativos.", 180.00);
        insertarCapacitacion(db, 4, "Datos", "Dra. Molina", "DataLab", "Lab TIC", "2026-09-05",
                "Analisis de datos para toma de decisiones.", 400.00);

        insertarRequerimiento(db, "2", "1", fechaActual());
        insertarRequerimiento(db, "2", "2", fechaActual());
        insertarRequerimiento(db, "3", "1", fechaActual());
        insertarRequerimiento(db, "3", "4", fechaActual());
    }

    private void insertarRol(SQLiteDatabase db, String rol, String descripcion) {
        ContentValues valores = new ContentValues();
        valores.put("nombreRol", rol);
        valores.put("descripcion", descripcion);
        db.insert("rol", null, valores);
    }

    private void insertarMenu(SQLiteDatabase db, int id, String nombre, String descripcion) {
        ContentValues valores = new ContentValues();
        valores.put("idOpcion", id);
        valores.put("nombreDisplay", nombre);
        valores.put("descripcion", descripcion);
        db.insert("opcionMenu", null, valores);
    }

    private void permitir(SQLiteDatabase db, String rol, int opcion) {
        ContentValues valores = new ContentValues();
        valores.put("nombreRol", rol);
        valores.put("idOpcion", opcion);
        db.insert("rol_opcionMenu", null, valores);
    }

    private long insertarUnidad(SQLiteDatabase db, int id, String nombre, String direccion, Integer idJefe) {
        ContentValues valores = new ContentValues();
        valores.put("idUnidad", id);
        valores.put("nombreUnidad", nombre);
        valores.put("direccion", direccion);
        if (idJefe != null) {
            valores.put("idJefe", idJefe);
        }
        return db.insert("unidadAdministrativa", null, valores);
    }

    private long insertarUsuario(SQLiteDatabase db, int id, String rol, int idUnidad, String nombre, String apellido,
                                 String contrasena, String telefono, String correo, int activo) {
        ContentValues valores = new ContentValues();
        valores.put("idUsuario", id);
        valores.put("nombreRol", rol);
        valores.put("idUnidad", idUnidad);
        valores.put("nombre", nombre);
        valores.put("apellido", apellido);
        valores.put("contrasena", sha256(contrasena));
        valores.put("telefono", telefono);
        valores.put("correo", correo);
        valores.put("activo", activo);
        return db.insert("usuario", null, valores);
    }

    private long insertarCapacitacion(SQLiteDatabase db, int id, String tematica, String ponente, String empresa,
                                      String lugar, String fecha, String descripcion, double precio) {
        ContentValues valores = new ContentValues();
        valores.put("idCap", id);
        valores.put("tematica", tematica);
        valores.put("ponente", ponente);
        valores.put("empresaResponsable", empresa);
        valores.put("lugar", lugar);
        valores.put("fecha", fecha);
        valores.put("descripcion", descripcion);
        valores.put("precio", precio);
        return db.insert("capacitacion", null, valores);
    }

    public long insertarRequerimiento(SQLiteDatabase db, String idUnidad, String idCapacitacion, String fecha) {
        ContentValues valores = new ContentValues();
        valores.put("idUnidad", entero(idUnidad));
        valores.put("idCap", entero(idCapacitacion));
        valores.put("fechaRequerimiento", fecha);
        return db.insertWithOnConflict("requerimiento_capacitacion_unidad", null, valores, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public Cursor autenticar(String correo, String contrasena) {
        return getReadableDatabase().rawQuery(
                "SELECT u.*, r.descripcion AS rolDescripcion, ua.nombreUnidad " +
                        "FROM usuario u " +
                        "JOIN rol r ON r.nombreRol = u.nombreRol " +
                        "JOIN unidadAdministrativa ua ON ua.idUnidad = u.idUnidad " +
                        "WHERE u.correo=? AND u.contrasena=? AND u.activo=1",
                new String[]{correo, sha256(contrasena)});
    }

    public Cursor obtenerUsuario(String idUsuario) {
        return getReadableDatabase().rawQuery(
                "SELECT u.*, ua.nombreUnidad FROM usuario u " +
                        "JOIN unidadAdministrativa ua ON ua.idUnidad = u.idUnidad WHERE u.idUsuario=?",
                new String[]{idUsuario});
    }

    public Cursor obtenerMenuPorRol(String rol) {
        return getReadableDatabase().rawQuery(
                "SELECT om.* FROM opcionMenu om " +
                        "JOIN rol_opcionMenu rom ON rom.idOpcion = om.idOpcion " +
                        "WHERE rom.nombreRol=? ORDER BY om.idOpcion",
                new String[]{rol});
    }

    public boolean puedeAcceder(String rol, int opcion) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT 1 FROM rol_opcionMenu WHERE nombreRol=? AND idOpcion=?",
                new String[]{rol, String.valueOf(opcion)});
        boolean permitido = cursor.moveToFirst();
        cursor.close();
        return permitido;
    }

    public String crearSolicitud(String idUsuario, String idCapacitacion) {
        SQLiteDatabase db = getWritableDatabase();
        String fecha = fechaActual();
        String validacion = validarSolicitud(db, idUsuario, idCapacitacion, fecha);
        if (validacion != null) {
            return validacion;
        }

        ContentValues valores = new ContentValues();
        valores.put("idUsuario", entero(idUsuario));
        valores.put("idCap", entero(idCapacitacion));
        valores.put("estado", ContratoSicc.ESTADO_PENDIENTE);
        valores.put("fecha", fecha);
        long resultado = db.insert("solicitud", null, valores);
        return resultado > 0 ? "Solicitud registrada correctamente." : "No se pudo registrar la solicitud.";
    }

    private String validarSolicitud(SQLiteDatabase db, String idUsuario, String idCapacitacion, String fecha) {
        String anio = fecha.substring(0, 4);
        String mes = fecha.substring(0, 7);

        if (contar(db, "SELECT COUNT(*) FROM solicitud WHERE idUsuario=? AND substr(fecha,1,7)=? " +
                "AND estado IN (?,?)", new String[]{idUsuario, mes, ContratoSicc.ESTADO_PENDIENTE,
                ContratoSicc.ESTADO_APROBADA}) >= 1) {
            return "Regla incumplida: solo se permite una solicitud por mes.";
        }

        if (contar(db, "SELECT COUNT(*) FROM solicitud WHERE idUsuario=? AND substr(fecha,1,4)=? " +
                "AND estado IN (?,?)", new String[]{idUsuario, anio, ContratoSicc.ESTADO_PENDIENTE,
                ContratoSicc.ESTADO_APROBADA}) >= 4) {
            return "Regla incumplida: solo se permiten cuatro solicitudes por ano.";
        }

        if (contar(db, "SELECT COUNT(*) FROM solicitud WHERE idUsuario=? AND idCap=? AND substr(fecha,1,7)=? " +
                "AND estado IN (?,?)", new String[]{idUsuario, idCapacitacion, mes, ContratoSicc.ESTADO_PENDIENTE,
                ContratoSicc.ESTADO_APROBADA}) > 0) {
            return "Regla incumplida: ya existe una solicitud para esta capacitacion en el periodo.";
        }

        double total = sumar(db, "SELECT COALESCE(SUM(c.precio),0) FROM solicitud s " +
                "JOIN capacitacion c ON c.idCap=s.idCap WHERE s.idUsuario=? AND substr(s.fecha,1,4)=? " +
                "AND s.estado IN (?,?)", new String[]{idUsuario, anio, ContratoSicc.ESTADO_PENDIENTE,
                ContratoSicc.ESTADO_APROBADA});
        double solicitado = sumar(db, "SELECT precio FROM capacitacion WHERE idCap=?", new String[]{idCapacitacion});
        if (total + solicitado > 1000.0) {
            return "Regla incumplida: el costo anual por usuario no puede superar $1000.";
        }

        return null;
    }

    public String decidirSolicitud(String idSolicitud, String idAprobador, boolean aprobada, String observacion) {
        ContentValues valores = new ContentValues();
        valores.put("estado", aprobada ? ContratoSicc.ESTADO_APROBADA : ContratoSicc.ESTADO_RECHAZADA);
        valores.put("idAprobador", entero(idAprobador));
        valores.put("fechaDecision", fechaActual());
        valores.put("observacion", observacion);
        int actualizadas = getWritableDatabase().update("solicitud", valores, "idSol=? AND estado=?",
                new String[]{idSolicitud, ContratoSicc.ESTADO_PENDIENTE});
        return actualizadas > 0 ? "Solicitud actualizada." : "La solicitud ya no esta pendiente.";
    }

    public String cancelarSolicitud(String idSolicitud, String idUsuario) {
        ContentValues valores = new ContentValues();
        valores.put("estado", ContratoSicc.ESTADO_CANCELADA);
        int actualizadas = getWritableDatabase().update("solicitud", valores, "idSol=? AND idUsuario=? AND estado=?",
                new String[]{idSolicitud, idUsuario, ContratoSicc.ESTADO_PENDIENTE});
        return actualizadas > 0 ? "Solicitud cancelada." : "Solo se pueden cancelar solicitudes pendientes propias.";
    }

    public Cursor listarSolicitudesUsuario(String idUsuario) {
        return getReadableDatabase().rawQuery(
                "SELECT s.idSol, s.fecha, s.estado, s.fechaDecision, s.observacion, c.tematica, c.precio, " +
                        "COALESCE(a.nombre || ' ' || a.apellido, '') AS aprobador " +
                        "FROM solicitud s JOIN capacitacion c ON c.idCap=s.idCap " +
                        "LEFT JOIN usuario a ON a.idUsuario=s.idAprobador " +
                        "WHERE s.idUsuario=? ORDER BY s.fecha DESC",
                new String[]{idUsuario});
    }

    public Cursor listarSolicitudesUnidad(String idUnidad) {
        return getReadableDatabase().rawQuery(
                "SELECT s.idSol, s.fecha, s.estado, u.nombre || ' ' || u.apellido AS solicitante, " +
                        "c.tematica, c.precio FROM solicitud s " +
                        "JOIN usuario u ON u.idUsuario=s.idUsuario " +
                        "JOIN capacitacion c ON c.idCap=s.idCap " +
                        "WHERE u.idUnidad=? ORDER BY s.fecha DESC",
                new String[]{idUnidad});
    }

    public Cursor listarUsuarios() {
        return getReadableDatabase().rawQuery(
                "SELECT u.*, ua.nombreUnidad FROM usuario u JOIN unidadAdministrativa ua ON ua.idUnidad=u.idUnidad " +
                        "ORDER BY u.nombre", null);
    }

    public Cursor listarRoles() {
        return getReadableDatabase().rawQuery("SELECT * FROM rol ORDER BY nombreRol", null);
    }

    public Cursor listarUnidades() {
        return getReadableDatabase().rawQuery(
                "SELECT ua.*, COALESCE(u.nombre || ' ' || u.apellido, 'Sin jefe') AS jefe " +
                        "FROM unidadAdministrativa ua LEFT JOIN usuario u ON u.idUsuario=ua.idJefe " +
                        "ORDER BY ua.nombreUnidad", null);
    }

    public Cursor listarCapacitaciones() {
        return getReadableDatabase().rawQuery("SELECT * FROM capacitacion ORDER BY fecha", null);
    }

    public Cursor listarCapacitacionesPorUnidad(String idUnidad) {
        return getReadableDatabase().rawQuery(
                "SELECT c.*, r.fechaRequerimiento FROM capacitacion c " +
                        "JOIN requerimiento_capacitacion_unidad r ON r.idCap=c.idCap " +
                        "WHERE r.idUnidad=? ORDER BY c.fecha",
                new String[]{idUnidad});
    }

    public Cursor reporteSolicitudes(String whereSql, String[] argumentos) {
        return getReadableDatabase().rawQuery(
                "SELECT s.idSol, s.fecha, s.estado, u.nombre || ' ' || u.apellido AS usuario, " +
                        "ua.nombreUnidad, c.tematica, c.precio FROM solicitud s " +
                        "JOIN usuario u ON u.idUsuario=s.idUsuario " +
                        "JOIN unidadAdministrativa ua ON ua.idUnidad=u.idUnidad " +
                        "JOIN capacitacion c ON c.idCap=s.idCap " +
                        whereSql + " ORDER BY s.fecha DESC", argumentos);
    }

    public Cursor reportePresupuestoPorUsuario() {
        return getReadableDatabase().rawQuery(
                "SELECT u.nombre || ' ' || u.apellido AS usuario, ua.nombreUnidad, " +
                        "COALESCE(SUM(CASE WHEN s.estado IN ('Pendiente','Aprobada') THEN c.precio ELSE 0 END),0) AS usado " +
                        "FROM usuario u JOIN unidadAdministrativa ua ON ua.idUnidad=u.idUnidad " +
                        "LEFT JOIN solicitud s ON s.idUsuario=u.idUsuario " +
                        "LEFT JOIN capacitacion c ON c.idCap=s.idCap GROUP BY u.idUsuario ORDER BY usado DESC", null);
    }

    public int actualizarUsuarioActivo(String idUsuario, boolean activo) {
        ContentValues valores = new ContentValues();
        valores.put("activo", activo ? 1 : 0);
        return getWritableDatabase().update("usuario", valores, "idUsuario=?", new String[]{idUsuario});
    }

    public long guardarUsuario(String id, String rol, String unidad, String nombre, String apellido,
                               String contrasena, String telefono, String correo, int activo) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("nombreRol", rol);
        valores.put("idUnidad", entero(unidad));
        valores.put("nombre", nombre);
        valores.put("apellido", apellido);
        valores.put("telefono", telefono);
        valores.put("correo", correo);
        valores.put("activo", activo);
        if (contrasena != null && contrasena.trim().length() > 0) {
            valores.put("contrasena", sha256(contrasena));
        } else {
            valores.put("contrasena", contrasenaActualOTemporal(db, id));
        }
        if (id != null && id.trim().length() > 0 && existe(db, "usuario", "idUsuario", id)) {
            return db.update("usuario", valores, "idUsuario=?", new String[]{id});
        }
        return db.insert("usuario", null, valores);
    }

    public long guardarUnidad(String id, String nombre, String direccion, String idJefe) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("nombreUnidad", nombre);
        valores.put("direccion", direccion);
        if (idJefe == null || idJefe.trim().length() == 0) {
            valores.putNull("idJefe");
        } else {
            valores.put("idJefe", entero(idJefe));
        }
        if (id != null && id.trim().length() > 0 && existe(db, "unidadAdministrativa", "idUnidad", id)) {
            return db.update("unidadAdministrativa", valores, "idUnidad=?", new String[]{id});
        }
        return db.insert("unidadAdministrativa", null, valores);
    }

    public long guardarCapacitacion(String id, String tematica, String ponente, String empresa,
                                    String lugar, String fecha, String descripcion, double precio) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("tematica", tematica);
        valores.put("ponente", ponente);
        valores.put("empresaResponsable", empresa);
        valores.put("lugar", lugar);
        valores.put("fecha", fecha);
        valores.put("descripcion", descripcion);
        valores.put("precio", precio);
        if (id != null && id.trim().length() > 0 && existe(db, "capacitacion", "idCap", id)) {
            return db.update("capacitacion", valores, "idCap=?", new String[]{id});
        }
        return db.insert("capacitacion", null, valores);
    }

    public int eliminarCapacitacion(String id) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("requerimiento_capacitacion_unidad", "idCap=?", new String[]{id});
            int eliminadas = db.delete("capacitacion", "idCap=?", new String[]{id});
            db.setTransactionSuccessful();
            return eliminadas;
        } catch (Exception e) {
            return 0;
        } finally {
            db.endTransaction();
        }
    }

    public int eliminarRequerimiento(String idUnidad, String idCapacitacion) {
        return getWritableDatabase().delete("requerimiento_capacitacion_unidad", "idUnidad=? AND idCap=?",
                new String[]{idUnidad, idCapacitacion});
    }

    private String contrasenaActualOTemporal(SQLiteDatabase db, String idUsuario) {
        if (idUsuario != null && idUsuario.trim().length() > 0) {
            Cursor cursor = db.rawQuery("SELECT contrasena FROM usuario WHERE idUsuario=?", new String[]{idUsuario});
            if (cursor.moveToFirst()) {
                String valor = cursor.getString(0);
                cursor.close();
                return valor;
            }
            cursor.close();
        }
        return sha256("Temporal123");
    }

    private int entero(String valor) {
        try {
            return Integer.parseInt(valor);
        } catch (Exception e) {
            return 0;
        }
    }

    private int contar(SQLiteDatabase db, String sql, String[] argumentos) {
        Cursor cursor = db.rawQuery(sql, argumentos);
        int valor = cursor.moveToFirst() ? cursor.getInt(0) : 0;
        cursor.close();
        return valor;
    }

    private double sumar(SQLiteDatabase db, String sql, String[] argumentos) {
        Cursor cursor = db.rawQuery(sql, argumentos);
        double valor = cursor.moveToFirst() ? cursor.getDouble(0) : 0.0;
        cursor.close();
        return valor;
    }

    private boolean existe(SQLiteDatabase db, String tabla, String columna, String id) {
        Cursor cursor = db.rawQuery("SELECT 1 FROM " + tabla + " WHERE " + columna + "=? LIMIT 1", new String[]{id});
        boolean valor = cursor.moveToFirst();
        cursor.close();
        return valor;
    }

    public static String fechaActual() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String sha256(String valor) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(valor.getBytes("UTF-8"));
            StringBuilder resultado = new StringBuilder();
            for (byte b : bytes) {
                resultado.append(String.format(Locale.US, "%02x", b));
            }
            return resultado.toString();
        } catch (Exception e) {
            return valor;
        }
    }
}
