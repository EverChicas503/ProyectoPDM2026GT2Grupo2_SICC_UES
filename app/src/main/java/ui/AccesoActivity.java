package ui;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import sv.parqueosv.R;

// Ever Miguel Chicas Hernandez CH13006
// Oscar Roberto Vides Mendez
// Proyecto de innovacion - Programacion para dispositivos moviles
public class AccesoActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (sesion.estaAutenticado()) {
            startActivity(new Intent(this, MenuPrincipalActivity.class));
            finish();
            return;
        }
        buildScreen();
    }

    private void buildScreen() {
        setContentView(R.layout.activity_acceso);
        TextView titulo = (TextView) findViewById(R.id.txtTituloAcceso);
        TextView subtitulo = (TextView) findViewById(R.id.txtSubtituloAcceso);
        titulo.setText("ParqueoSV");
        subtitulo.setText("Gestion de parqueos inteligentes");

        final EditText correo = (EditText) findViewById(R.id.campoCorreo);
        correo.setText("admin@parqueosv.com");
        final EditText contrasena = (EditText) findViewById(R.id.campoContrasena);
        contrasena.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        contrasena.setText("Admin123");
        findViewById(R.id.btnIngresar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Cursor cursor = baseDatos.autenticar(correo.getText().toString().trim(), contrasena.getText().toString());
                if (cursor.moveToFirst()) {
                    sesion.guardar(cursor);
                    cursor.close();
                    startActivity(new Intent(AccesoActivity.this, MenuPrincipalActivity.class));
                    finish();
                } else {
                    cursor.close();
                    Toast.makeText(AccesoActivity.this, "Credenciales invalidas o usuario inactivo.", Toast.LENGTH_LONG).show();
                }
            }
        });

        TextView credenciales = (TextView) findViewById(R.id.txtCredenciales);
        credenciales.setText("Credenciales de prueba\n\n" +
                "Administrador: admin@parqueosv.com / Admin123\n" +
                "Gerente: gerente@parqueosv.com / Gerente123\n" +
                "Tecnico: tecnico@parqueosv.com / Tecnico123\n" +
                "Usuario: usuario@parqueosv.com / User123\n\n" +
                "SQLite local | Reservas | QR visual | Ruta con Google Maps");
    }
}
