package ui;

import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import sv.parqueosv.R;

// Ever Miguel Chicas Hernandez CH13006
// Oscar Roberto Vides Mendez
// Proyecto de innovacion - Programacion para dispositivos moviles
public class MapaCercanoActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }
        render();
    }

    private void render() {
        LinearLayout diseno = screen(R.layout.activity_mapa_cercano, "Mapa cercano");
        diseno.addView(text("Selecciona un establecimiento para abrir su ubicacion y trazar la ruta desde tu posicion actual.", 15, Typeface.NORMAL));
        Cursor cursor = baseDatos.listarEstablecimientos();
        while (cursor.moveToNext()) {
            final double latitud = cursor.getDouble(cursor.getColumnIndex("latitud"));
            final double longitud = cursor.getDouble(cursor.getColumnIndex("longitud"));
            diseno.addView(card(col(cursor, "nombre"),
                    "Direccion: " + col(cursor, "direccion") +
                            "\nTelefono: " + col(cursor, "telefono") +
                            "\nCoordenadas: " + latitud + ", " + longitud,
                    "Abrir ruta", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            abrirRuta(latitud, longitud);
                        }
                    }));
        }
        cursor.close();
    }
}
