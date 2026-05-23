package ui;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import org.w3c.dom.Text;

import ues.sicc.R;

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
        final EditText correo = (EditText) findViewById(R.id.campoCorreo);
        correo.setText("admin@ues.edu.sv");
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
                "Administrador: admin@ues.edu.sv / Admin123\n" +
                "Jefe de area: jefe@ues.edu.sv / Jefe123\n" +
                "Docente: solicitante@ues.edu.sv / User123\n" +
                "Administrativo: administrativo@ues.edu.sv / Administra123\n\n" +
                "API 25 | SQLite local | Roles y permisos");
    }
}
