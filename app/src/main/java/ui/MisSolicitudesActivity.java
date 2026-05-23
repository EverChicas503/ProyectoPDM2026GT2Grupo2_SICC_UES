package ui;

import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import ues.sicc.R;

public class MisSolicitudesActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }
        render();
    }

    private void render() {
        LinearLayout diseno = screen(R.layout.activity_mis_solicitudes, "Mis solicitudes");
        Cursor cursor = baseDatos.listarSolicitudesUsuario(sesion.obtenerIdUsuario());
        if (!cursor.moveToFirst()) {
            diseno.addView(text("Aun no tienes solicitudes registradas.", 15, Typeface.NORMAL));
        } else {
            do {
                final String idSolicitud = col(cursor, "idSol");
                String estado = col(cursor, "estado");
                LinearLayout elemento = panel();
                elemento.addView(text(idSolicitud + " - " + col(cursor, "tematica"), 17, Typeface.BOLD));
                elemento.addView(statusChip(estado));
                elemento.addView(text("Fecha: " + col(cursor, "fecha") +
                        "\nCosto: $" + money(cursor.getDouble(cursor.getColumnIndex("precio"))) +
                        "\nAprobador: " + col(cursor, "aprobador") +
                        "\nDecision: " + col(cursor, "fechaDecision") +
                        "\nObservacion: " + col(cursor, "observacion"), 14, Typeface.NORMAL));
                if (ContratoSicc.ESTADO_PENDIENTE.equals(estado)) {
                    elemento.addView(button("Cancelar", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            Toast.makeText(MisSolicitudesActivity.this,
                                    baseDatos.cancelarSolicitud(idSolicitud, sesion.obtenerIdUsuario()), Toast.LENGTH_LONG).show();
                            render();
                        }
                    }));
                }
                diseno.addView(elemento);
            } while (cursor.moveToNext());
        }
        cursor.close();
    }
}
