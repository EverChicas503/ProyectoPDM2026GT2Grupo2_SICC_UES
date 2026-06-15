package ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;

// Ever Miguel Chicas Hernandez CH13006
// Oscar Roberto Vides Mendez
// Proyecto de innovacion - Programacion para dispositivos moviles
public class GestorSesion {
    private static final String NOMBRE_PREFERENCIAS = "parqueo_sv_session";
    private final SharedPreferences preferencias;

    public GestorSesion(Context context) {
        preferencias = context.getSharedPreferences(NOMBRE_PREFERENCIAS, Context.MODE_PRIVATE);
    }

    public void guardar(Cursor cursor) {
        preferencias.edit()
                .putString("idUsuario", obtener(cursor, "idUsuario"))
                .putString("nombreRol", obtener(cursor, "rol"))
                .putString("nombre", obtener(cursor, "nombre"))
                .apply();
    }

    public boolean estaAutenticado() {
        return obtenerIdUsuario().length() > 0;
    }

    public void limpiar() {
        preferencias.edit().clear().apply();
    }

    public String obtenerIdUsuario() {
        return preferencias.getString("idUsuario", "");
    }

    public String obtenerRol() {
        return preferencias.getString("nombreRol", "");
    }

    public String obtenerNombre() {
        return preferencias.getString("nombre", "");
    }

    private String obtener(Cursor cursor, String columna) {
        int indice = cursor.getColumnIndex(columna);
        if (indice < 0 || cursor.isNull(indice)) {
            return "";
        }
        return cursor.getString(indice);
    }
}
