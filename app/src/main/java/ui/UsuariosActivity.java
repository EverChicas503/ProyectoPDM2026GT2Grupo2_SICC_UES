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
import android.widget.Toast; // Para mostrar avisos en pantalla

import java.util.Map;

import sv.parqueosv.R;

// Ever Miguel Chicas Hernandez CH13006
// Oscar Roberto Vides Mendez
// Proyecto de innovacion - Programacion para dispositivos moviles
public class UsuariosActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Verificando si el usuario inicio sesion, si no, lo manda para afuera
        if (!requireSession()) {
            return;
        }
        // Llamando al metodo que dibuja toda la interfaz
        render();
    }

    // Metodo principal para dibujar la lista de usuarios en pantalla
    private void render() {
        // Creando el contenedor principal con el titulo "Usuarios"
        LinearLayout diseno = screen(R.layout.activity_usuarios, "Usuarios");

        // Poniendo el boton para abrir el formulario de nuevo usuario
        diseno.addView(button("Nuevo usuario", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Abriendo la ventanita en modo "Nuevo" (pasando null)
                userDialog(null);
            }
        }));

        // Trayendo la lista de todos los usuarios de la base local SQLite
        Cursor cursor = baseDatos.listarUsuarios();
        // Recorriendo los registros encontrados uno por uno
        while (cursor.moveToNext()) {
            final String id = col(cursor, "idUsuario");
            // Revisando si el usuario esta activo (1) o no (0)
            int indexActivo = cursor.getColumnIndex("activo");
            final boolean activo = indexActivo != -1 && cursor.getInt(indexActivo) == 1;

            // Creando una tarjetita visual para este usuario
            LinearLayout elemento = panel();
            // Poniendo el ID y el nombre con letra negrita
            elemento.addView(text(id + " - " + col(cursor, "nombre"), 17, Typeface.BOLD));
            // Poniendo los demas datos en letras normales
            elemento.addView(text("Correo: " + col(cursor, "correo") +
                    "\nTelefono: " + col(cursor, "telefono") +
                    "\nRol: " + col(cursor, "rol") +
                    "\nEstado: " + (activo ? "Activo" : "Inactivo"), 14, Typeface.NORMAL));

            // Creando una fila horizontal para meter los botones
            LinearLayout fila = horizontal();
            // Boton para editar este usuario especifico
            fila.addView(button("Editar", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Abre la ventanita pasandole el ID para cargar sus datos
                    userDialog(id);
                }
            }));
            // Boton para cambiar el estado entre Activar o Desactivar
            fila.addView(button(activo ? "Desactivar" : "Activar", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Cambiando el estado en SQLite local
                    if (baseDatos.actualizarUsuarioActivo(id, !activo) > 0) {
                        Map<String, String> parametros = params();
                        parametros.put("idUsuario", id);
                        parametros.put("activo", !activo ? "1" : "0");
                        sincronizarEnLinea("estado_usuario", parametros);
                    }
                    // Volviendo a pintar la pantalla para ver el cambio
                    render();
                }
            }));
            fila.addView(button("Eliminar", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmarEliminarUsuario(id);
                }
            }));
            // Metiendo los botones a la tarjetita
            elemento.addView(fila);
            // Metiendo la tarjetita al diseño de la pantalla
            diseno.addView(elemento);
        }
        // Cerrando el cursor para liberar la memoria del telefono
        cursor.close();
    }

    // Ventanita flotante para agregar o editar un usuario
    private void userDialog(final String id) {
        // Creando el formulario base
        final LinearLayout formulario = baseLayout();

        // Definiendo las cajitas de texto que usara el usuario
        final EditText campoId = input("ID usuario automatico");
        campoId.setEnabled(false); // Bloqueado porque el ID se genera solo
        final EditText nombre = input("Nombre completo");
        final EditText correo = input("Correo");
        final EditText telefono = input("Telefono");
        final EditText contrasena = input(id == null ? "Contrasena" : "Nueva contrasena opcional");

        // Creando la casilla de activacion
        final CheckBox activo = new CheckBox(this);
        activo.setText("Usuario activo");
        activo.setChecked(true);

        // Creando el menu desplegable con los roles de la base de datos
        final Spinner rol = spinnerFrom(baseDatos.listarRoles(), "nombreRol", "nombreRol");

        // Si pasamos un ID significa que vamos a EDITAR un usuario existente
        if (id != null) {
            Cursor cursor = baseDatos.obtenerUsuario(id);
            // Si encontramos al usuario, llenamos las cajitas con sus datos actuales
            if (cursor.moveToFirst()) {
                campoId.setText(col(cursor, "idUsuario"));
                nombre.setText(col(cursor, "nombre"));
                correo.setText(col(cursor, "correo"));
                telefono.setText(col(cursor, "telefono"));
                int indexActivo = cursor.getColumnIndex("activo");
                activo.setChecked(indexActivo != -1 && cursor.getInt(indexActivo) == 1);
                selectSpinner(rol, col(cursor, "rol"));
            }
            cursor.close();
        }

        // Metiendo todas las cajitas y componentes adentro de la ventanita visual
        formulario.addView(nombre);
        formulario.addView(correo);
        formulario.addView(telefono);
        formulario.addView(contrasena);
        formulario.addView(sectionLabel("Rol"));
        formulario.addView(rol);
        formulario.addView(activo);

        // Creando y mostrando la alerta flotante
        new AlertDialog.Builder(this)
                .setTitle(id == null ? "Nuevo usuario" : "Editar usuario")
                .setView(formulario)
                .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Capturando los datos escritos y quitando espacios vacios finales (.trim)
                        String txtId = campoId.getText().toString().trim();
                        String txtNombre = nombre.getText().toString().trim();
                        String txtCorreo = correo.getText().toString().trim();
                        String txtContra = contrasena.getText().toString();
                        String txtRol = selectedId(rol);
                        String txtTelefono = telefono.getText().toString().trim();
                        int intActivo = activo.isChecked() ? 1 : 0;

                        // 1. GUARDADO LOCAL: Validando si se guardo en el SQLite del telefono
                        boolean esNuevo = txtId.length() == 0;
                        long resultadoLocal = baseDatos.guardarUsuario(txtId, txtNombre, txtCorreo, txtContra, txtRol, txtTelefono, intActivo);

                        if (resultadoLocal != -1) {
                            if (esNuevo) {
                                txtId = String.valueOf(resultadoLocal);
                            }
                            Toast.makeText(UsuariosActivity.this, "Usuario guardado localmente", Toast.LENGTH_SHORT).show();

                            Map<String, String> parametros = params();
                            parametros.put("idUsuario", txtId);
                            parametros.put("nombre", txtNombre);
                            parametros.put("correo", txtCorreo);
                            parametros.put("contrasena", txtContra);
                            parametros.put("rol", txtRol);
                            parametros.put("telefono", txtTelefono);
                            parametros.put("activo", String.valueOf(intActivo));
                            sincronizarEnLinea("guardar_usuario", parametros);

                            // Recargando la pantalla para ver al nuevo usuario en la lista
                            render();
                        } else {
                            Toast.makeText(UsuariosActivity.this, "Error: No se pudo conectar con la base de datos local", Toast.LENGTH_LONG).show();
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmarEliminarUsuario(final String id) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar usuario")
                .setMessage("Se eliminara el usuario localmente y se enviara la eliminacion a la nube.")
                .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (baseDatos.eliminarUsuario(id) > 0) {
                            Map<String, String> parametros = params();
                            parametros.put("idUsuario", id);
                            sincronizarEnLinea("eliminar_usuario", parametros);
                            render();
                        } else {
                            Toast.makeText(UsuariosActivity.this,
                                    "No se pudo eliminar. Puede tener reservas asociadas.", Toast.LENGTH_LONG).show();
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

}
