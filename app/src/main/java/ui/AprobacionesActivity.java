package ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import ues.sicc.R;

public class AprobacionesActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }
        render();
    }

    private void render() {
        LinearLayout diseno = screen(R.layout.activity_aprobaciones, "Aprobaciones");
        Cursor cursor = baseDatos.listarSolicitudesUnidad(sesion.obtenerIdUnidad());
        if (!cursor.moveToFirst()) {
            diseno.addView(text("No hay solicitudes en tu unidad.", 15, Typeface.NORMAL));
        } else {
            do {
                final String idSolicitud = col(cursor, "idSol");
                String estado = col(cursor, "estado");
                LinearLayout elemento = panel();
                elemento.addView(text(idSolicitud + " - " + col(cursor, "tematica"), 17, Typeface.BOLD));
                elemento.addView(statusChip(estado));
                elemento.addView(text("Solicitante: " + col(cursor, "solicitante") +
                        "\nFecha: " + col(cursor, "fecha") +
                        "\nCosto: $" + money(cursor.getDouble(cursor.getColumnIndex("precio"))), 14, Typeface.NORMAL));
                if (ContratoSicc.ESTADO_PENDIENTE.equals(estado)) {
                    LinearLayout fila = horizontal();
                    fila.addView(button("Aprobar", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            decisionDialog(idSolicitud, true);
                        }
                    }));
                    fila.addView(button("Rechazar", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            decisionDialog(idSolicitud, false);
                        }
                    }));
                    elemento.addView(fila);
                }
                diseno.addView(elemento);
            } while (cursor.moveToNext());
        }
        cursor.close();
    }

    private void decisionDialog(final String idSolicitud, final boolean aprobada) {
        final EditText observacion = input("Observacion");
        new AlertDialog.Builder(this)
                .setTitle(aprobada ? "Aprobar solicitud" : "Rechazar solicitud")
                .setView(observacion)
                .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Toast.makeText(AprobacionesActivity.this,
                                baseDatos.decidirSolicitud(idSolicitud, sesion.obtenerIdUsuario(), aprobada, observacion.getText().toString()),
                                Toast.LENGTH_LONG).show();
                        render();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
