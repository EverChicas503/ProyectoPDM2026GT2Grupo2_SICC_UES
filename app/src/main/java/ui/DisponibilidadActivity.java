package ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Spinner;

import java.util.Map;

import sv.parqueosv.R;

// Ever Miguel Chicas Hernandez CH13006
// Oscar Roberto Vides Mendez
// Proyecto de innovacion - Programacion para dispositivos moviles
public class DisponibilidadActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }
        render();
    }

    private void render() {
        LinearLayout diseno = screen(R.layout.activity_disponibilidad, "Disponibilidad");
        Cursor cursor = baseDatos.listarParqueos();
        if (!cursor.moveToFirst()) {
            diseno.addView(text("No hay parqueos registrados.", 15, Typeface.NORMAL));
        } else {
            do {
                final String idParqueo = col(cursor, "idParqueo");
                LinearLayout elemento = panel();
                elemento.addView(text(col(cursor, "establecimiento") + " | " + col(cursor, "nombre"), 17, Typeface.BOLD));
                elemento.addView(statusChip(col(cursor, "estado")));
                elemento.addView(text("Caracteristicas: " + col(cursor, "caracteristicas") +
                        "\nPrecio: $" + money(cursor.getDouble(cursor.getColumnIndex("precio"))), 14, Typeface.NORMAL));
                elemento.addView(button("Cambiar estado", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        estadoDialog(idParqueo);
                    }
                }));
                diseno.addView(elemento);
            } while (cursor.moveToNext());
        }
        cursor.close();
    }

    private void estadoDialog(final String idParqueo) {
        final LinearLayout formulario = baseLayout();
        final Spinner estado = spinnerWithValues(new String[]{
                ContratoSv.PARQUEO_DISPONIBLE,
                ContratoSv.PARQUEO_NO_DISPONIBLE,
                ContratoSv.PARQUEO_EN_USO
        });
        formulario.addView(sectionLabel("Nuevo estado"));
        formulario.addView(estado);
        new AlertDialog.Builder(this)
                .setTitle("Actualizar disponibilidad")
                .setView(formulario)
                .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String nuevoEstado = selectedId(estado);
                        if (baseDatos.actualizarEstadoParqueo(idParqueo, nuevoEstado) > 0) {
                            Map<String, String> parametros = params();
                            parametros.put("idParqueo", idParqueo);
                            parametros.put("estado", nuevoEstado);
                            sincronizarEnLinea("estado_parqueo", parametros);
                        }
                        render();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
