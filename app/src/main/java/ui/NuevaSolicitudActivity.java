package ui;

import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import ues.sicc.R;

public class NuevaSolicitudActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }

        LinearLayout diseno = screen(R.layout.activity_nueva_solicitud, "Nueva solicitud");
        diseno.addView(sectionLabel("Capacitaciones requeridas por tu unidad"));
        Cursor cursor = baseDatos.listarCapacitacionesPorUnidad(sesion.obtenerIdUnidad());
        if (!cursor.moveToFirst()) {
            diseno.addView(text("No hay capacitaciones asociadas a tu unidad.", 15, Typeface.NORMAL));
        } else {
            do {
                final String idCapacitacion = col(cursor, "idCap");
                diseno.addView(card(col(cursor, "tematica") + " | $" + money(cursor.getDouble(cursor.getColumnIndex("precio"))),
                        col(cursor, "descripcion") +
                                "\nPonente: " + col(cursor, "ponente") +
                                "\nEmpresa: " + col(cursor, "empresaResponsable") +
                                "\nLugar: " + col(cursor, "lugar") +
                                "\nFecha: " + col(cursor, "fecha"),
                        "Solicitar", new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Toast.makeText(NuevaSolicitudActivity.this,
                                        baseDatos.crearSolicitud(sesion.obtenerIdUsuario(), idCapacitacion), Toast.LENGTH_LONG).show();
                                openActivity(MisSolicitudesActivity.class);
                            }
                        }));
            } while (cursor.moveToNext());
        }
        cursor.close();
    }
}
