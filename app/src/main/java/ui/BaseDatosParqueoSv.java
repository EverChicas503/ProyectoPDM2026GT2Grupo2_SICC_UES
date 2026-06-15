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

// Ever Miguel Chicas Hernandez CH13006
// Oscar Roberto Vides Mendez
// Proyecto de innovacion - Programacion para dispositivos moviles
public class BaseDatosParqueoSv extends SQLiteOpenHelper {
    public static final String NOMBRE_BASE_DATOS = "parqueo_sv.db";
    public static final int VERSION_BASE_DATOS = 2;

    public BaseDatosParqueoSv(Context context) {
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
        db.execSQL("DROP TABLE IF EXISTS reserva");
        db.execSQL("DROP TABLE IF EXISTS parqueo");
        db.execSQL("DROP TABLE IF EXISTS establecimiento");
        db.execSQL("DROP TABLE IF EXISTS usuario");
        db.execSQL("DROP TABLE IF EXISTS rol_opcionMenu");
        db.execSQL("DROP TABLE IF EXISTS opcionMenu");
        db.execSQL("DROP TABLE IF EXISTS rol");
        onCreate(db);
        db.execSQL("PRAGMA foreign_keys=ON");
    }

    private void crearTablas(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE rol (" +
                "nombreRol TEXT PRIMARY KEY, " +
                "descripcion TEXT NOT NULL)");

        db.execSQL("CREATE TABLE opcionMenu (" +
                "idOpcion INTEGER PRIMARY KEY, " +
                "nombreDisplay TEXT NOT NULL, " +
                "descripcion TEXT NOT NULL)");

        db.execSQL("CREATE TABLE rol_opcionMenu (" +
                "idRolOpcionMenu INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombreRol TEXT NOT NULL, " +
                "idOpcion INTEGER NOT NULL, " +
                "UNIQUE(nombreRol, idOpcion), " +
                "FOREIGN KEY(nombreRol) REFERENCES rol(nombreRol), " +
                "FOREIGN KEY(idOpcion) REFERENCES opcionMenu(idOpcion))");

        db.execSQL("CREATE TABLE usuario (" +
                "idUsuario INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "correo TEXT NOT NULL UNIQUE, " +
                "contrasena TEXT NOT NULL, " +
                "rol TEXT NOT NULL, " +
                "telefono TEXT, " +
                "activo INTEGER NOT NULL DEFAULT 1, " +
                "FOREIGN KEY(rol) REFERENCES rol(nombreRol))");

        db.execSQL("CREATE TABLE establecimiento (" +
                "idEstablecimiento INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "direccion TEXT NOT NULL, " +
                "telefono TEXT NOT NULL, " +
                "correo TEXT NOT NULL, " +
                "latitud REAL NOT NULL, " +
                "longitud REAL NOT NULL)");

        db.execSQL("CREATE TABLE parqueo (" +
                "idParqueo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "idEstablecimiento INTEGER NOT NULL, " +
                "nombre TEXT NOT NULL, " +
                "caracteristicas TEXT NOT NULL, " +
                "precio REAL NOT NULL, " +
                "estado TEXT NOT NULL, " +
                "FOREIGN KEY(idEstablecimiento) REFERENCES establecimiento(idEstablecimiento))");

        db.execSQL("CREATE TABLE reserva (" +
                "idReserva INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "idUsuario INTEGER NOT NULL, " +
                "idParqueo INTEGER NOT NULL, " +
                "fechaHora TEXT NOT NULL, " +
                "estadoReserva TEXT NOT NULL, " +
                "FOREIGN KEY(idUsuario) REFERENCES usuario(idUsuario), " +
                "FOREIGN KEY(idParqueo) REFERENCES parqueo(idParqueo))");
    }

    private void insertarDatosIniciales(SQLiteDatabase db) {
        insertarRol(db, ContratoSv.ROL_ADMINISTRADOR, "Control total del sistema");
        insertarRol(db, ContratoSv.ROL_GERENTE, "Gestiona establecimientos y parqueos");
        insertarRol(db, ContratoSv.ROL_TECNICO, "Actualiza disponibilidad de espacios");
        insertarRol(db, ContratoSv.ROL_USUARIO, "Reserva espacios de parqueo");

        insertarMenu(db, ContratoSv.MENU_BUSCAR_PARQUEO, "Buscar parqueo", "Disponibles cercanos y ruta");
        insertarMenu(db, ContratoSv.MENU_MIS_RESERVAS, "Mis reservas", "QR de ingreso e historial");
        insertarMenu(db, ContratoSv.MENU_DISPONIBILIDAD, "Disponibilidad", "Cambiar estado de espacios");
        insertarMenu(db, ContratoSv.MENU_USUARIOS, "Usuarios", "Administrar accesos");
        insertarMenu(db, ContratoSv.MENU_ESTABLECIMIENTOS, "Establecimientos", "Gestionar ubicaciones");
        insertarMenu(db, ContratoSv.MENU_PARQUEOS, "Parqueos", "Gestionar espacios y precios");
        insertarMenu(db, ContratoSv.MENU_MAPA_CERCANO, "Mapa cercano", "Abrir ubicaciones en Maps");
        insertarMenu(db, ContratoSv.MENU_REPORTES, "Reportes", "Reservas y ocupacion");

        for (int opcion = 1; opcion <= 8; opcion++) {
            permitir(db, ContratoSv.ROL_ADMINISTRADOR, opcion);
        }
        permitir(db, ContratoSv.ROL_GERENTE, ContratoSv.MENU_DISPONIBILIDAD);
        permitir(db, ContratoSv.ROL_GERENTE, ContratoSv.MENU_ESTABLECIMIENTOS);
        permitir(db, ContratoSv.ROL_GERENTE, ContratoSv.MENU_PARQUEOS);
        permitir(db, ContratoSv.ROL_GERENTE, ContratoSv.MENU_MAPA_CERCANO);
        permitir(db, ContratoSv.ROL_GERENTE, ContratoSv.MENU_REPORTES);
        permitir(db, ContratoSv.ROL_TECNICO, ContratoSv.MENU_DISPONIBILIDAD);
        permitir(db, ContratoSv.ROL_USUARIO, ContratoSv.MENU_BUSCAR_PARQUEO);
        permitir(db, ContratoSv.ROL_USUARIO, ContratoSv.MENU_MIS_RESERVAS);
        permitir(db, ContratoSv.ROL_USUARIO, ContratoSv.MENU_MAPA_CERCANO);

        insertarUsuario(db, 1, "Administrador ParqueoSV", "admin@parqueosv.com", "Admin123",
                ContratoSv.ROL_ADMINISTRADOR, "2222-0001", 1);
        insertarUsuario(db, 2, "Gerente Minerva", "gerente@parqueosv.com", "Gerente123",
                ContratoSv.ROL_GERENTE, "2222-0002", 1);
        insertarUsuario(db, 3, "Tecnico Operativo", "tecnico@parqueosv.com", "Tecnico123",
                ContratoSv.ROL_TECNICO, "2222-0004", 1);
        insertarUsuario(db, 4, "Usuario Demo", "usuario@parqueosv.com", "User123",
                ContratoSv.ROL_USUARIO, "2222-0003", 1);

        insertarEstablecimiento(db, 1, "Centro Comercial Minerva", "Boulevard de Los Heroes, San Salvador",
                "2244-1200", "minerva@parqueosv.com", 13.7047, -89.2241);
        insertarEstablecimiento(db, 2, "Parqueo UES Central", "Final 25 Avenida Norte, San Salvador",
                "2511-2000", "ues@parqueosv.com", 13.7189, -89.2035);
        insertarEstablecimiento(db, 3, "Plaza Escalon", "Paseo General Escalon, San Salvador",
                "2263-4400", "escalon@parqueosv.com", 13.7055, -89.2461);

        insertarParqueo(db, 1, 1, "Piso 1 - Espacio 05", "Techado, cerca de la entrada", 1.25,
                ContratoSv.PARQUEO_DISPONIBLE);
        insertarParqueo(db, 2, 1, "Piso 2 - Espacio 14", "Amplio, seguridad 24/7", 1.00,
                ContratoSv.PARQUEO_NO_DISPONIBLE);
        insertarParqueo(db, 3, 2, "Zona A - UES 03", "Al aire libre, cercano a biblioteca", 0.75,
                ContratoSv.PARQUEO_DISPONIBLE);
        insertarParqueo(db, 4, 2, "Zona B - UES 11", "Techado, acceso rapido", 1.10,
                ContratoSv.PARQUEO_EN_USO);
        insertarParqueo(db, 5, 3, "Nivel 3 - Espacio 22", "Ascensor cercano, iluminado", 1.50,
                ContratoSv.PARQUEO_DISPONIBLE);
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

    private long insertarUsuario(SQLiteDatabase db, int id, String nombre, String correo, String contrasena,
                                 String rol, String telefono, int activo) {
        ContentValues valores = new ContentValues();
        valores.put("idUsuario", id);
        valores.put("nombre", nombre);
        valores.put("correo", correo);
        valores.put("contrasena", sha256(contrasena));
        valores.put("rol", rol);
        valores.put("telefono", telefono);
        valores.put("activo", activo);
        return db.insert("usuario", null, valores);
    }

    private long insertarEstablecimiento(SQLiteDatabase db, int id, String nombre, String direccion, String telefono,
                                         String correo, double latitud, double longitud) {
        ContentValues valores = new ContentValues();
        valores.put("idEstablecimiento", id);
        valores.put("nombre", nombre);
        valores.put("direccion", direccion);
        valores.put("telefono", telefono);
        valores.put("correo", correo);
        valores.put("latitud", latitud);
        valores.put("longitud", longitud);
        return db.insert("establecimiento", null, valores);
    }

    private long insertarParqueo(SQLiteDatabase db, int id, int idEstablecimiento, String nombre, String caracteristicas,
                                 double precio, String estado) {
        ContentValues valores = new ContentValues();
        valores.put("idParqueo", id);
        valores.put("idEstablecimiento", idEstablecimiento);
        valores.put("nombre", nombre);
        valores.put("caracteristicas", caracteristicas);
        valores.put("precio", precio);
        valores.put("estado", estado);
        return db.insert("parqueo", null, valores);
    }

    public Cursor autenticar(String correo, String contrasena) {
        return getReadableDatabase().rawQuery(
                "SELECT u.*, u.rol AS nombreRol, '' AS idUnidad FROM usuario u " +
                        "WHERE u.correo=? AND u.contrasena=? AND u.activo=1",
                new String[]{correo, sha256(contrasena)});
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

    public Cursor listarRoles() {
        return getReadableDatabase().rawQuery("SELECT * FROM rol ORDER BY nombreRol", null);
    }

    public Cursor listarUsuarios() {
        return getReadableDatabase().rawQuery("SELECT * FROM usuario ORDER BY nombre", null);
    }

    public Cursor obtenerUsuario(String idUsuario) {
        return getReadableDatabase().rawQuery("SELECT * FROM usuario WHERE idUsuario=?", new String[]{idUsuario});
    }

    public int actualizarUsuarioActivo(String idUsuario, boolean activo) {
        ContentValues valores = new ContentValues();
        valores.put("activo", activo ? 1 : 0);
        return getWritableDatabase().update("usuario", valores, "idUsuario=?", new String[]{idUsuario});
    }

    public int eliminarUsuario(String idUsuario) {
        try {
            return getWritableDatabase().delete("usuario", "idUsuario=?", new String[]{idUsuario});
        } catch (Exception e) {
            return 0;
        }
    }

    public long guardarUsuario(String id, String nombre, String correo, String contrasena, String rol,
                               String telefono, int activo) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("nombre", nombre);
        valores.put("correo", correo);
        valores.put("rol", rol);
        valores.put("telefono", telefono);
        valores.put("activo", activo);
        valores.put("contrasena", contrasena != null && contrasena.trim().length() > 0
                ? sha256(contrasena) : contrasenaActualOTemporal(db, id));
        if (id != null && id.trim().length() > 0 && existe(db, "usuario", "idUsuario", id)) {
            return db.update("usuario", valores, "idUsuario=?", new String[]{id});
        }
        return db.insert("usuario", null, valores);
    }

    public Cursor listarEstablecimientos() {
        return getReadableDatabase().rawQuery("SELECT * FROM establecimiento ORDER BY nombre", null);
    }

    public Cursor obtenerEstablecimiento(String id) {
        return getReadableDatabase().rawQuery("SELECT * FROM establecimiento WHERE idEstablecimiento=?", new String[]{id});
    }

    public long guardarEstablecimiento(String id, String nombre, String direccion, String telefono, String correo,
                                       double latitud, double longitud) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("nombre", nombre);
        valores.put("direccion", direccion);
        valores.put("telefono", telefono);
        valores.put("correo", correo);
        valores.put("latitud", latitud);
        valores.put("longitud", longitud);
        if (id != null && id.trim().length() > 0 && existe(db, "establecimiento", "idEstablecimiento", id)) {
            return db.update("establecimiento", valores, "idEstablecimiento=?", new String[]{id});
        }
        return db.insert("establecimiento", null, valores);
    }

    public int eliminarEstablecimiento(String idEstablecimiento) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("reserva", "idParqueo IN (SELECT idParqueo FROM parqueo WHERE idEstablecimiento=?)",
                    new String[]{idEstablecimiento});
            db.delete("parqueo", "idEstablecimiento=?", new String[]{idEstablecimiento});
            int eliminados = db.delete("establecimiento", "idEstablecimiento=?", new String[]{idEstablecimiento});
            db.setTransactionSuccessful();
            return eliminados;
        } catch (Exception e) {
            return 0;
        } finally {
            db.endTransaction();
        }
    }

    public Cursor listarParqueos() {
        return getReadableDatabase().rawQuery(
                "SELECT p.*, e.nombre AS establecimiento, e.direccion, e.latitud, e.longitud " +
                        "FROM parqueo p JOIN establecimiento e ON e.idEstablecimiento=p.idEstablecimiento " +
                        "ORDER BY e.nombre, p.nombre", null);
    }

    public Cursor listarParqueosDisponibles() {
        return getReadableDatabase().rawQuery(
                "SELECT p.*, e.nombre AS establecimiento, e.direccion, e.telefono, e.correo, e.latitud, e.longitud, " +
                        "(ABS(e.latitud - 13.7060) + ABS(e.longitud + 89.2240)) AS distanciaOrden " +
                        "FROM parqueo p JOIN establecimiento e ON e.idEstablecimiento=p.idEstablecimiento " +
                        "WHERE p.estado=? ORDER BY distanciaOrden, e.nombre, p.nombre",
                new String[]{ContratoSv.PARQUEO_DISPONIBLE});
    }

    public Cursor obtenerParqueo(String id) {
        return getReadableDatabase().rawQuery(
                "SELECT p.*, e.nombre AS establecimiento, e.direccion, e.telefono, e.correo, e.latitud, e.longitud " +
                        "FROM parqueo p JOIN establecimiento e ON e.idEstablecimiento=p.idEstablecimiento " +
                        "WHERE p.idParqueo=?", new String[]{id});
    }

    public long guardarParqueo(String id, String idEstablecimiento, String nombre, String caracteristicas,
                               double precio, String estado) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("idEstablecimiento", entero(idEstablecimiento));
        valores.put("nombre", nombre);
        valores.put("caracteristicas", caracteristicas);
        valores.put("precio", precio);
        valores.put("estado", estado);
        if (id != null && id.trim().length() > 0 && existe(db, "parqueo", "idParqueo", id)) {
            return db.update("parqueo", valores, "idParqueo=?", new String[]{id});
        }
        return db.insert("parqueo", null, valores);
    }

    public int actualizarEstadoParqueo(String idParqueo, String estado) {
        ContentValues valores = new ContentValues();
        valores.put("estado", estado);
        return getWritableDatabase().update("parqueo", valores, "idParqueo=?", new String[]{idParqueo});
    }

    public int eliminarParqueo(String idParqueo) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("reserva", "idParqueo=?", new String[]{idParqueo});
            int eliminados = db.delete("parqueo", "idParqueo=?", new String[]{idParqueo});
            db.setTransactionSuccessful();
            return eliminados;
        } catch (Exception e) {
            return 0;
        } finally {
            db.endTransaction();
        }
    }

    public long crearReserva(String idUsuario, String idParqueo) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor parqueo = db.rawQuery("SELECT estado FROM parqueo WHERE idParqueo=?", new String[]{idParqueo});
        if (!parqueo.moveToFirst()) {
            parqueo.close();
            return -1;
        }
        String estado = parqueo.getString(0);
        parqueo.close();
        if (!ContratoSv.PARQUEO_DISPONIBLE.equals(estado)) {
            return -2;
        }
        if (contar(db, "SELECT COUNT(*) FROM reserva WHERE idUsuario=? AND estadoReserva=?",
                new String[]{idUsuario, ContratoSv.RESERVA_ACTIVA}) > 0) {
            return -3;
        }

        db.beginTransaction();
        try {
            ContentValues valores = new ContentValues();
            valores.put("idUsuario", entero(idUsuario));
            valores.put("idParqueo", entero(idParqueo));
            valores.put("fechaHora", fechaHoraActual());
            valores.put("estadoReserva", ContratoSv.RESERVA_ACTIVA);
            long idReserva = db.insert("reserva", null, valores);
            actualizarEstadoParqueo(idParqueo, ContratoSv.PARQUEO_EN_USO);
            db.setTransactionSuccessful();
            return idReserva;
        } finally {
            db.endTransaction();
        }
    }

    public Cursor listarReservasUsuario(String idUsuario) {
        return getReadableDatabase().rawQuery(
                "SELECT r.*, p.nombre AS parqueo, p.precio, p.caracteristicas, e.nombre AS establecimiento, " +
                        "e.direccion, e.latitud, e.longitud FROM reserva r " +
                        "JOIN parqueo p ON p.idParqueo=r.idParqueo " +
                        "JOIN establecimiento e ON e.idEstablecimiento=p.idEstablecimiento " +
                        "WHERE r.idUsuario=? ORDER BY r.fechaHora DESC", new String[]{idUsuario});
    }

    public Cursor listarReservas() {
        return getReadableDatabase().rawQuery(
                "SELECT r.*, u.nombre AS usuario, p.nombre AS parqueo, p.precio, e.nombre AS establecimiento " +
                        "FROM reserva r JOIN usuario u ON u.idUsuario=r.idUsuario " +
                        "JOIN parqueo p ON p.idParqueo=r.idParqueo " +
                        "JOIN establecimiento e ON e.idEstablecimiento=p.idEstablecimiento " +
                        "ORDER BY r.fechaHora DESC", null);
    }

    public String cancelarReserva(String idReserva, String idUsuario) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT idParqueo FROM reserva WHERE idReserva=? AND idUsuario=? AND estadoReserva=?",
                new String[]{idReserva, idUsuario, ContratoSv.RESERVA_ACTIVA});
        if (!cursor.moveToFirst()) {
            cursor.close();
            return "Solo se pueden cancelar reservas activas propias.";
        }
        String idParqueo = cursor.getString(0);
        cursor.close();
        ContentValues valores = new ContentValues();
        valores.put("estadoReserva", ContratoSv.RESERVA_CANCELADA);
        int actualizadas = getWritableDatabase().update("reserva", valores, "idReserva=?", new String[]{idReserva});
        actualizarEstadoParqueo(idParqueo, ContratoSv.PARQUEO_DISPONIBLE);
        return actualizadas > 0 ? "Reserva cancelada y parqueo liberado." : "No se pudo cancelar la reserva.";
    }

    public String finalizarReserva(String idReserva) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT idParqueo FROM reserva WHERE idReserva=? AND estadoReserva=?",
                new String[]{idReserva, ContratoSv.RESERVA_ACTIVA});
        if (!cursor.moveToFirst()) {
            cursor.close();
            return "La reserva no esta activa.";
        }
        String idParqueo = cursor.getString(0);
        cursor.close();
        ContentValues valores = new ContentValues();
        valores.put("estadoReserva", ContratoSv.RESERVA_FINALIZADA);
        int actualizadas = getWritableDatabase().update("reserva", valores, "idReserva=?", new String[]{idReserva});
        actualizarEstadoParqueo(idParqueo, ContratoSv.PARQUEO_DISPONIBLE);
        return actualizadas > 0 ? "Ingreso validado/reserva finalizada." : "No se pudo finalizar la reserva.";
    }

    public Cursor reporteOcupacionPorEstablecimiento() {
        return getReadableDatabase().rawQuery(
                "SELECT e.nombre AS establecimiento, COUNT(p.idParqueo) AS total, " +
                        "SUM(CASE WHEN p.estado='Disponible' THEN 1 ELSE 0 END) AS disponibles, " +
                        "SUM(CASE WHEN p.estado='En uso' THEN 1 ELSE 0 END) AS enUso, " +
                        "SUM(CASE WHEN p.estado='No disponible' THEN 1 ELSE 0 END) AS noDisponibles " +
                        "FROM establecimiento e LEFT JOIN parqueo p ON p.idEstablecimiento=e.idEstablecimiento " +
                        "GROUP BY e.idEstablecimiento ORDER BY e.nombre", null);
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

    private boolean existe(SQLiteDatabase db, String tabla, String columna, String id) {
        Cursor cursor = db.rawQuery("SELECT 1 FROM " + tabla + " WHERE " + columna + "=? LIMIT 1", new String[]{id});
        boolean valor = cursor.moveToFirst();
        cursor.close();
        return valor;
    }

    public static String fechaHoraActual() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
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
