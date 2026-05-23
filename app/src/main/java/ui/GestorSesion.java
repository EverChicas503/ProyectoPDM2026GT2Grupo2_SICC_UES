package ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;

public class GestorSesion {
    private static final String NOMBRE_PREFERENCIAS = "sicc_session";
    private final SharedPreferences preferencias;

    public GestorSesion(Context context) {
        preferencias = context.getSharedPreferences(NOMBRE_PREFERENCIAS, Context.MODE_PRIVATE);
    }

    public void guardar(Cursor cursor) {
        preferencias.edit()
                .putString("idUsuario", obtener(cursor, "idUsuario"))
                .putString("nombreRol", obtener(cursor, "nombreRol"))
                .putString("idUnidad", obtener(cursor, "idUnidad"))
                .putString("nombre", obtener(cursor, "nombre") + " " + obtener(cursor, "apellido"))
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

    public String obtenerIdUnidad() {
        return preferencias.getString("idUnidad", "");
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
