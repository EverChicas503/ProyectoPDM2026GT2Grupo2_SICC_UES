package ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import ues.sicc.R;

public class CapacitacionesActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }
        render();
    }

    private void render() {
        LinearLayout diseno = screen(R.layout.activity_capacitaciones, "Capacitaciones");
        diseno.addView(button("Nueva capacitacion", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                trainingDialog(null);
            }
        }));
        Cursor cursor = baseDatos.listarCapacitaciones();
        while (cursor.moveToNext()) {
            final String id = col(cursor, "idCap");
            LinearLayout elemento = panel();
            elemento.addView(text(id + " - " + col(cursor, "tematica"), 17, Typeface.BOLD));
            elemento.addView(text("Descripcion: " + col(cursor, "descripcion") +
                    "\nPonente: " + col(cursor, "ponente") +
                    "\nEmpresa: " + col(cursor, "empresaResponsable") +
                    "\nLugar: " + col(cursor, "lugar") +
                    "\nFecha: " + col(cursor, "fecha") +
                    "\nCosto: $" + money(cursor.getDouble(cursor.getColumnIndex("precio"))), 14, Typeface.NORMAL));
            LinearLayout fila = horizontal();
            fila.addView(button("Editar", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    trainingDialog(id);
                }
            }));
            fila.addView(button("Eliminar", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    baseDatos.eliminarCapacitacion(id);
                    render();
                }
            }));
            elemento.addView(fila);
            diseno.addView(elemento);
        }
        cursor.close();
    }

    private void trainingDialog(final String id) {
        final LinearLayout formulario = baseLayout();
        final EditText campoId = input("ID capacitacion automatico");
        campoId.setEnabled(false);
        final EditText tematica = input("Tematica");
        final EditText ponente = input("Ponente");
        final EditText empresa = input("Empresa responsable");
        final EditText lugar = input("Lugar");
        final EditText fecha = input("Fecha yyyy-MM-dd");
        final EditText precio = input("Costo");
        precio.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        final EditText descripcion = input("Descripcion");

        if (id != null) {
            Cursor cursor = baseDatos.listarCapacitaciones();
            while (cursor.moveToNext()) {
                if (id.equals(col(cursor, "idCap"))) {
                    campoId.setText(col(cursor, "idCap"));
                    campoId.setEnabled(false);
                    tematica.setText(col(cursor, "tematica"));
                    ponente.setText(col(cursor, "ponente"));
                    empresa.setText(col(cursor, "empresaResponsable"));
                    lugar.setText(col(cursor, "lugar"));
                    fecha.setText(col(cursor, "fecha"));
                    precio.setText(String.valueOf(cursor.getDouble(cursor.getColumnIndex("precio"))));
                    descripcion.setText(col(cursor, "descripcion"));
                    break;
                }
            }
            cursor.close();
        }

        //formulario.addView(campoId);
        formulario.addView(tematica);
        formulario.addView(ponente);
        formulario.addView(empresa);
        formulario.addView(lugar);
        formulario.addView(fecha);
        formulario.addView(precio);
        formulario.addView(descripcion);
        new AlertDialog.Builder(this)
                .setTitle(id == null ? "Nueva capacitacion" : "Editar capacitacion")
                .setView(formulario)
                .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        baseDatos.guardarCapacitacion(campoId.getText().toString().trim(), tematica.getText().toString().trim(),
                                ponente.getText().toString().trim(), empresa.getText().toString().trim(),
                                lugar.getText().toString().trim(), fecha.getText().toString().trim(),
                                descripcion.getText().toString().trim(), parseMoney(precio.getText().toString()));
                        render();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
