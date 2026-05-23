package ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Spinner;

import ues.sicc.R;

public class NecesidadesActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }
        render();
    }

    private void render() {
        LinearLayout diseno = screen(R.layout.activity_necesidades, "Necesidades por unidad");
        diseno.addView(button("Agregar relacion", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requirementDialog();
            }
        }));

        Cursor unidades = baseDatos.listarUnidades();
        while (unidades.moveToNext()) {
            final String idUnidad = col(unidades, "idUnidad");
            diseno.addView(text(idUnidad + " - " + col(unidades, "nombreUnidad"), 17, Typeface.BOLD));
            Cursor capacitaciones = baseDatos.listarCapacitacionesPorUnidad(idUnidad);
            if (!capacitaciones.moveToFirst()) {
                diseno.addView(text("Sin capacitaciones requeridas.", 14, Typeface.NORMAL));
            } else {
                do {
                    final String idCapacitacion = col(capacitaciones, "idCap");
                    diseno.addView(card(idCapacitacion + " - " + col(capacitaciones, "tematica"),
                            "Fecha requerida: " + col(capacitaciones, "fechaRequerimiento"),
                            "Quitar", new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    baseDatos.eliminarRequerimiento(idUnidad, idCapacitacion);
                                    render();
                                }
                            }));
                } while (capacitaciones.moveToNext());
            }
            capacitaciones.close();
        }
        unidades.close();
    }

    private void requirementDialog() {
        final LinearLayout formulario = baseLayout();
        final Spinner unidades = spinnerFrom(baseDatos.listarUnidades(), "idUnidad", "nombreUnidad");
        final Spinner capacitaciones = spinnerFrom(baseDatos.listarCapacitaciones(), "idCap", "tematica");
        formulario.addView(sectionLabel("Unidad administrativa"));
        formulario.addView(unidades);
        formulario.addView(sectionLabel("Capacitacion"));
        formulario.addView(capacitaciones);
        new AlertDialog.Builder(this)
                .setTitle("Agregar necesidad")
                .setView(formulario)
                .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        baseDatos.insertarRequerimiento(baseDatos.getWritableDatabase(), selectedId(unidades), selectedId(capacitaciones),
                                BaseDatosSicc.fechaActual());
                        render();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
