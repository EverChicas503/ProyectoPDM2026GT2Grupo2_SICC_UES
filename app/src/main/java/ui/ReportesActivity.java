package ui;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import sv.parqueosv.R;

// Ever Miguel Chicas Hernandez CH13006
// Oscar Roberto Vides Mendez
// Proyecto de innovacion - Programacion para dispositivos moviles
public class ReportesActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }
        LinearLayout diseno = screen(R.layout.activity_reportes, "Reportes");
        diseno.addView(button("Reservas registradas", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showReservationReport();
            }
        }));
        diseno.addView(button("Ocupacion por establecimiento", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showOccupancyReport();
            }
        }));
    }

    private void showReservationReport() {
        LinearLayout diseno = screen(R.layout.activity_reportes, "Reservas registradas");
        Cursor cursor = baseDatos.listarReservas();
        if (!cursor.moveToFirst()) {
            diseno.addView(text("No hay reservas registradas.", 15, android.graphics.Typeface.NORMAL));
        } else {
            do {
                LinearLayout elemento = panel();
                elemento.addView(text("Reserva #" + col(cursor, "idReserva") + " - " + col(cursor, "estadoReserva"),
                        17, android.graphics.Typeface.BOLD));
                elemento.addView(statusChip(col(cursor, "estadoReserva")));
                elemento.addView(text("Usuario: " + col(cursor, "usuario") +
                        "\nEstablecimiento: " + col(cursor, "establecimiento") +
                        "\nParqueo: " + col(cursor, "parqueo") +
                        "\nFecha/hora: " + col(cursor, "fechaHora") +
                        "\nPrecio: $" + money(cursor.getDouble(cursor.getColumnIndex("precio"))), 14,
                        android.graphics.Typeface.NORMAL));
                diseno.addView(elemento);
            } while (cursor.moveToNext());
        }
        cursor.close();
    }

    private void showOccupancyReport() {
        LinearLayout diseno = screen(R.layout.activity_reportes, "Ocupacion");
        Cursor cursor = baseDatos.reporteOcupacionPorEstablecimiento();
        while (cursor.moveToNext()) {
            diseno.addView(card(col(cursor, "establecimiento"),
                    "Total de espacios: " + col(cursor, "total") +
                            "\nDisponibles: " + col(cursor, "disponibles") +
                            "\nEn uso: " + col(cursor, "enUso") +
                            "\nNo disponibles: " + col(cursor, "noDisponibles"),
                    null, null));
        }
        cursor.close();
    }
}
