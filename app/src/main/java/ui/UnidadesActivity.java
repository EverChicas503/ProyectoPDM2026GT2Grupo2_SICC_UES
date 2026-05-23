package ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import ues.sicc.R;

public class UnidadesActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }
        render();
    }

    private void render() {
        LinearLayout diseno = screen(R.layout.activity_unidades, "Unidades administrativas");
        diseno.addView(button("Nueva unidad", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                unitDialog(null);
            }
        }));
        Cursor cursor = baseDatos.listarUnidades();
        while (cursor.moveToNext()) {
            final String id = col(cursor, "idUnidad");
            diseno.addView(card(id + " - " + col(cursor, "nombreUnidad"),
                    "Direccion: " + col(cursor, "direccion") + "\nJefe: " + col(cursor, "jefe"),
                    "Editar", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            unitDialog(id);
                        }
                    }));
        }
        cursor.close();
    }

    private void unitDialog(final String id) {
        final LinearLayout formulario = baseLayout();
        final EditText campoId = input("ID unidad automatico");
        campoId.setEnabled(false);
        final EditText nombre = input("Nombre unidad");
        final EditText direccion = input("Direccion");
        final EditText jefe = input("ID numerico del jefe, opcional");

        if (id != null) {
            Cursor cursor = baseDatos.listarUnidades();
            while (cursor.moveToNext()) {
                if (id.equals(col(cursor, "idUnidad"))) {
                    campoId.setText(col(cursor, "idUnidad"));
                    campoId.setEnabled(false);
                    nombre.setText(col(cursor, "nombreUnidad"));
                    direccion.setText(col(cursor, "direccion"));
                    jefe.setText(col(cursor, "idJefe"));
                    break;
                }
            }
            cursor.close();
        }

        //formulario.addView(campoId);
        formulario.addView(nombre);
        formulario.addView(direccion);
        formulario.addView(jefe);
        new AlertDialog.Builder(this)
                .setTitle(id == null ? "Nueva unidad" : "Editar unidad")
                .setView(formulario)
                .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        baseDatos.guardarUnidad(campoId.getText().toString().trim(), nombre.getText().toString().trim(),
                                direccion.getText().toString().trim(), jefe.getText().toString().trim());
                        render();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
