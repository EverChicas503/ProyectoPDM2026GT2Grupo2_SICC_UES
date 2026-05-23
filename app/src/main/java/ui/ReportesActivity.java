package ui;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import ues.sicc.R;

public class ReportesActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }
        LinearLayout diseno = screen(R.layout.activity_reportes, "Reportes");
        diseno.addView(button("Solicitudes por usuario/unidad", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showReportList("Reporte de solicitudes", baseDatos.reporteSolicitudes("", null));
            }
        }));
        diseno.addView(button("Solicitudes pendientes", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showReportList("Solicitudes pendientes", baseDatos.reporteSolicitudes("WHERE s.estado=?",
                        new String[]{ContratoSicc.ESTADO_PENDIENTE}));
            }
        }));
        diseno.addView(button("Capacitaciones aprobadas", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showReportList("Capacitaciones realizadas", baseDatos.reporteSolicitudes("WHERE s.estado=?",
                        new String[]{ContratoSicc.ESTADO_APROBADA}));
            }
        }));
        diseno.addView(button("Uso de presupuesto por usuario", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showBudgetReport();
            }
        }));
    }

    private void showReportList(String titulo, Cursor cursor) {
        LinearLayout diseno = screen(R.layout.activity_reportes, titulo);
        if (!cursor.moveToFirst()) {
            diseno.addView(text("No hay datos para mostrar.", 15, android.graphics.Typeface.NORMAL));
        } else {
            do {
                diseno.addView(card(col(cursor, "idSol") + " - " + col(cursor, "estado"),
                        "Usuario: " + col(cursor, "usuario") +
                                "\nUnidad: " + col(cursor, "nombreUnidad") +
                                "\nCapacitacion: " + col(cursor, "tematica") +
                                "\nFecha: " + col(cursor, "fecha") +
                                "\nCosto: $" + money(cursor.getDouble(cursor.getColumnIndex("precio"))),
                        null, null));
            } while (cursor.moveToNext());
        }
        cursor.close();
    }

    private void showBudgetReport() {
        LinearLayout diseno = screen(R.layout.activity_reportes, "Presupuesto por usuario");
        Cursor cursor = baseDatos.reportePresupuestoPorUsuario();
        while (cursor.moveToNext()) {
            diseno.addView(card(col(cursor, "usuario"),
                    "Unidad: " + col(cursor, "nombreUnidad") +
                            "\nUsado: $" + money(cursor.getDouble(cursor.getColumnIndex("usado"))) +
                            "\nLimite anual: $1000.00",
                    null, null));
        }
        cursor.close();
    }
}
