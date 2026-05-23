package ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;

import ues.sicc.R;

public class UsuariosActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }
        render();
    }

    private void render() {
        LinearLayout diseno = screen(R.layout.activity_usuarios, "Usuarios");
        diseno.addView(button("Nuevo usuario", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                userDialog(null);
            }
        }));

        Cursor cursor = baseDatos.listarUsuarios();
        while (cursor.moveToNext()) {
            final String id = col(cursor, "idUsuario");
            final boolean activo = cursor.getInt(cursor.getColumnIndex("activo")) == 1;
            LinearLayout elemento = panel();
            elemento.addView(text(id + " - " + col(cursor, "nombre") + " " + col(cursor, "apellido"), 17, Typeface.BOLD));
            elemento.addView(text("Correo: " + col(cursor, "correo") +
                    "\nTelefono: " + col(cursor, "telefono") +
                    "\nRol: " + col(cursor, "nombreRol") +
                    "\nUnidad: " + col(cursor, "nombreUnidad") +
                    "\nEstado: " + (activo ? "Activo" : "Inactivo"), 14, Typeface.NORMAL));
            LinearLayout fila = horizontal();
            fila.addView(button("Editar", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    userDialog(id);
                }
            }));
            fila.addView(button(activo ? "Desactivar" : "Activar", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    baseDatos.actualizarUsuarioActivo(id, !activo);
                    render();
                }
            }));
            elemento.addView(fila);
            diseno.addView(elemento);
        }
        cursor.close();
    }

    private void userDialog(final String id) {
        final LinearLayout formulario = baseLayout();
        final EditText campoId = input("ID usuario automatico");
        campoId.setEnabled(false);
        final EditText nombre = input("Nombre");
        final EditText apellido = input("Apellido");
        final EditText correo = input("Correo");
        final EditText telefono = input("Telefono");
        final EditText contrasena = input(id == null ? "Contrasena" : "Nueva contrasena opcional");
        final CheckBox activo = new CheckBox(this);
        activo.setText("Usuario activo");
        activo.setChecked(true);
        final Spinner rol = spinnerFrom(baseDatos.listarRoles(), "nombreRol", "nombreRol");
        final Spinner unidad = spinnerFrom(baseDatos.listarUnidades(), "idUnidad", "nombreUnidad");

        if (id != null) {
            Cursor cursor = baseDatos.obtenerUsuario(id);
            if (cursor.moveToFirst()) {
                campoId.setText(col(cursor, "idUsuario"));
                campoId.setEnabled(false);
                nombre.setText(col(cursor, "nombre"));
                apellido.setText(col(cursor, "apellido"));
                correo.setText(col(cursor, "correo"));
                telefono.setText(col(cursor, "telefono"));
                activo.setChecked(cursor.getInt(cursor.getColumnIndex("activo")) == 1);
                selectSpinner(rol, col(cursor, "nombreRol"));
                selectSpinner(unidad, col(cursor, "idUnidad"));
            }
            cursor.close();
        }

        //formulario.addView(campoId);
        formulario.addView(nombre);
        formulario.addView(apellido);
        formulario.addView(correo);
        formulario.addView(telefono);
        formulario.addView(contrasena);
        formulario.addView(sectionLabel("Rol"));
        formulario.addView(rol);
        formulario.addView(sectionLabel("Unidad administrativa"));
        formulario.addView(unidad);
        formulario.addView(activo);

        new AlertDialog.Builder(this)
                .setTitle(id == null ? "Nuevo usuario" : "Editar usuario")
                .setView(formulario)
                .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        baseDatos.guardarUsuario(campoId.getText().toString().trim(), selectedId(rol), selectedId(unidad),
                                nombre.getText().toString().trim(), apellido.getText().toString().trim(),
                                contrasena.getText().toString(), telefono.getText().toString().trim(),
                                correo.getText().toString().trim(), activo.isChecked() ? 1 : 0);
                        render();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
