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
import android.widget.Spinner;

import java.util.Map;

import sv.parqueosv.R;

// Ever Miguel Chicas Hernandez CH13006
// Oscar Roberto Vides Mendez
// Proyecto de innovacion - Programacion para dispositivos moviles
public class ParqueosActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }
        render();
    }

    private void render() {
        LinearLayout diseno = screen(R.layout.activity_parqueos, "Parqueos");
        diseno.addView(button("Nuevo parqueo", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                parkingDialog(null);
            }
        }));
        Cursor cursor = baseDatos.listarParqueos();
        while (cursor.moveToNext()) {
            final String id = col(cursor, "idParqueo");
            LinearLayout elemento = panel();
            elemento.addView(text(id + " - " + col(cursor, "nombre"), 17, Typeface.BOLD));
            elemento.addView(statusChip(col(cursor, "estado")));
            elemento.addView(text("Establecimiento: " + col(cursor, "establecimiento") +
                    "\nCaracteristicas: " + col(cursor, "caracteristicas") +
                    "\nPrecio fijo por hora/fraccion: $" + money(cursor.getDouble(cursor.getColumnIndex("precio"))) +
                    "\nDireccion: " + col(cursor, "direccion"), 14, Typeface.NORMAL));
            LinearLayout fila = horizontal();
            fila.addView(button("Editar", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    parkingDialog(id);
                }
            }));
            fila.addView(button("Eliminar", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmarEliminarParqueo(id);
                }
            }));
            elemento.addView(fila);
            diseno.addView(elemento);
        }
        cursor.close();
    }

    private void parkingDialog(final String id) {
        final LinearLayout formulario = baseLayout();
        final EditText campoId = input("ID parqueo automatico");
        campoId.setEnabled(false);
        final EditText nombre = input("Nombre del parqueo");
        final EditText caracteristicas = input("Caracteristicas");
        final EditText precio = input("Precio fijo por hora/fraccion");
        precio.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        final Spinner establecimiento = spinnerFrom(baseDatos.listarEstablecimientos(), "idEstablecimiento", "nombre");
        final Spinner estado = spinnerWithValues(new String[]{
                ContratoSv.PARQUEO_DISPONIBLE,
                ContratoSv.PARQUEO_NO_DISPONIBLE,
                ContratoSv.PARQUEO_EN_USO
        });

        if (id != null) {
            Cursor cursor = baseDatos.obtenerParqueo(id);
            if (cursor.moveToFirst()) {
                campoId.setText(col(cursor, "idParqueo"));
                nombre.setText(col(cursor, "nombre"));
                caracteristicas.setText(col(cursor, "caracteristicas"));
                precio.setText(String.valueOf(cursor.getDouble(cursor.getColumnIndex("precio"))));
                selectSpinner(establecimiento, col(cursor, "idEstablecimiento"));
                selectSpinner(estado, col(cursor, "estado"));
            }
            cursor.close();
        }

        formulario.addView(nombre);
        formulario.addView(caracteristicas);
        formulario.addView(precio);
        formulario.addView(sectionLabel("Establecimiento"));
        formulario.addView(establecimiento);
        formulario.addView(sectionLabel("Estado"));
        formulario.addView(estado);
        new AlertDialog.Builder(this)
                .setTitle(id == null ? "Nuevo parqueo" : "Editar parqueo")
                .setView(formulario)
                .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String txtId = campoId.getText().toString().trim();
                        boolean esNuevo = txtId.length() == 0;
                        String txtEstablecimiento = selectedId(establecimiento);
                        String txtNombre = nombre.getText().toString().trim();
                        String txtCaracteristicas = caracteristicas.getText().toString().trim();
                        double dblPrecio = parseMoney(precio.getText().toString());
                        String txtEstado = selectedId(estado);
                        long resultado = baseDatos.guardarParqueo(txtId, txtEstablecimiento, txtNombre,
                                txtCaracteristicas, dblPrecio, txtEstado);
                        if (resultado != -1) {
                            if (esNuevo) {
                                txtId = String.valueOf(resultado);
                            }
                            Map<String, String> parametros = params();
                            parametros.put("idParqueo", txtId);
                            parametros.put("idEstablecimiento", txtEstablecimiento);
                            parametros.put("nombre", txtNombre);
                            parametros.put("caracteristicas", txtCaracteristicas);
                            parametros.put("precio", String.valueOf(dblPrecio));
                            parametros.put("estado", txtEstado);
                            sincronizarEnLinea("guardar_parqueo", parametros);
                        }
                        render();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmarEliminarParqueo(final String id) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar parqueo")
                .setMessage("Tambien se eliminaran reservas asociadas a este espacio.")
                .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (baseDatos.eliminarParqueo(id) > 0) {
                            Map<String, String> parametros = params();
                            parametros.put("idParqueo", id);
                            sincronizarEnLinea("eliminar_parqueo", parametros);
                            render();
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
