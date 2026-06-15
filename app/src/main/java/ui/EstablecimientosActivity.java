package ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import java.util.Map;

import sv.parqueosv.R;

// Ever Miguel Chicas Hernandez CH13006
// Oscar Roberto Vides Mendez
// Proyecto de innovacion - Programacion para dispositivos moviles
public class EstablecimientosActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }
        render();
    }

    private void render() {
        LinearLayout diseno = screen(R.layout.activity_establecimientos, "Establecimientos");
        diseno.addView(button("Nuevo establecimiento", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                establishmentDialog(null);
            }
        }));
        Cursor cursor = baseDatos.listarEstablecimientos();
        while (cursor.moveToNext()) {
            final String id = col(cursor, "idEstablecimiento");
            final double latitud = cursor.getDouble(cursor.getColumnIndex("latitud"));
            final double longitud = cursor.getDouble(cursor.getColumnIndex("longitud"));
            LinearLayout elemento = card(id + " - " + col(cursor, "nombre"),
                    "Direccion: " + col(cursor, "direccion") +
                            "\nTelefono: " + col(cursor, "telefono") +
                            "\nCorreo: " + col(cursor, "correo") +
                            "\nCoordenadas: " + latitud + ", " + longitud,
                    null, null);
            LinearLayout fila = horizontal();
            fila.addView(button("Editar", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    establishmentDialog(id);
                }
            }));
            fila.addView(button("Ruta", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    abrirRuta(latitud, longitud);
                }
            }));
            fila.addView(button("Eliminar", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmarEliminarEstablecimiento(id);
                }
            }));
            elemento.addView(fila);
            diseno.addView(elemento);
        }
        cursor.close();
    }

    private void establishmentDialog(final String id) {
        final LinearLayout formulario = baseLayout();
        final EditText campoId = input("ID establecimiento automatico");
        campoId.setEnabled(false);
        final EditText nombre = input("Nombre del establecimiento");
        final EditText direccion = input("Direccion fisica");
        final EditText telefono = input("Telefono");
        final EditText correo = input("Correo");
        final EditText latitud = input("Latitud");
        latitud.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
        final EditText longitud = input("Longitud");
        longitud.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);

        if (id != null) {
            Cursor cursor = baseDatos.obtenerEstablecimiento(id);
            if (cursor.moveToFirst()) {
                campoId.setText(col(cursor, "idEstablecimiento"));
                nombre.setText(col(cursor, "nombre"));
                direccion.setText(col(cursor, "direccion"));
                telefono.setText(col(cursor, "telefono"));
                correo.setText(col(cursor, "correo"));
                latitud.setText(col(cursor, "latitud"));
                longitud.setText(col(cursor, "longitud"));
            }
            cursor.close();
        }

        formulario.addView(nombre);
        formulario.addView(direccion);
        formulario.addView(telefono);
        formulario.addView(correo);
        formulario.addView(latitud);
        formulario.addView(longitud);
        new AlertDialog.Builder(this)
                .setTitle(id == null ? "Nuevo establecimiento" : "Editar establecimiento")
                .setView(formulario)
                .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String txtId = campoId.getText().toString().trim();
                        boolean esNuevo = txtId.length() == 0;
                        String txtNombre = nombre.getText().toString().trim();
                        String txtDireccion = direccion.getText().toString().trim();
                        String txtTelefono = telefono.getText().toString().trim();
                        String txtCorreo = correo.getText().toString().trim();
                        double dblLatitud = parseDouble(latitud.getText().toString());
                        double dblLongitud = parseDouble(longitud.getText().toString());
                        long resultado = baseDatos.guardarEstablecimiento(txtId, txtNombre, txtDireccion,
                                txtTelefono, txtCorreo, dblLatitud, dblLongitud);
                        if (resultado != -1) {
                            if (esNuevo) {
                                txtId = String.valueOf(resultado);
                            }
                            Map<String, String> parametros = params();
                            parametros.put("idEstablecimiento", txtId);
                            parametros.put("nombre", txtNombre);
                            parametros.put("direccion", txtDireccion);
                            parametros.put("telefono", txtTelefono);
                            parametros.put("correo", txtCorreo);
                            parametros.put("latitud", String.valueOf(dblLatitud));
                            parametros.put("longitud", String.valueOf(dblLongitud));
                            sincronizarEnLinea("guardar_establecimiento", parametros);
                        }
                        render();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmarEliminarEstablecimiento(final String id) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar establecimiento")
                .setMessage("Tambien se eliminaran sus parqueos y reservas asociadas.")
                .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (baseDatos.eliminarEstablecimiento(id) > 0) {
                            Map<String, String> parametros = params();
                            parametros.put("idEstablecimiento", id);
                            sincronizarEnLinea("eliminar_establecimiento", parametros);
                            render();
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
