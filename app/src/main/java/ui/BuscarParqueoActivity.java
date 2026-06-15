package ui;

import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.util.Map;

import sv.parqueosv.R;

// Ever Miguel Chicas Hernandez CH13006
// Oscar Roberto Vides Mendez
// Proyecto de innovacion - Programacion para dispositivos moviles
public class BuscarParqueoActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }
        render();
    }

    private void render() {
        LinearLayout diseno = screen(R.layout.activity_buscar_parqueo, "Buscar parqueo");
        diseno.addView(sectionLabel("Parqueos disponibles cercanos"));
        diseno.addView(text("Referencia de geolocalizacion: zona San Salvador. La ruta se traza con Maps desde la ubicacion actual del dispositivo.", 14, Typeface.NORMAL));
        Cursor cursor = baseDatos.listarParqueosDisponibles();
        if (!cursor.moveToFirst()) {
            diseno.addView(text("No hay parqueos disponibles en este momento.", 15, Typeface.NORMAL));
        } else {
            do {
                final String idParqueo = col(cursor, "idParqueo");
                final double latitud = cursor.getDouble(cursor.getColumnIndex("latitud"));
                final double longitud = cursor.getDouble(cursor.getColumnIndex("longitud"));
                LinearLayout elemento = panel();
                elemento.addView(text(col(cursor, "establecimiento") + " | " + col(cursor, "nombre"), 17, Typeface.BOLD));
                elemento.addView(statusChip(col(cursor, "estado")));
                elemento.addView(text("Caracteristicas: " + col(cursor, "caracteristicas") +
                        "\nPrecio fijo por hora/fraccion: $" + money(cursor.getDouble(cursor.getColumnIndex("precio"))) +
                        "\nDireccion: " + col(cursor, "direccion") +
                        "\nContacto: " + col(cursor, "telefono"), 14, Typeface.NORMAL));
                LinearLayout fila = horizontal();
                fila.addView(button("Reservar", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            long idReserva = baseDatos.crearReserva(sesion.obtenerIdUsuario(), idParqueo);
                            if (idReserva > 0) {
                                Toast.makeText(BuscarParqueoActivity.this,
                                        "Reserva activa #" + idReserva + ". El codigo QR queda disponible en Mis reservas.",
                                        Toast.LENGTH_LONG).show();
                                Map<String, String> parametros = params();
                                parametros.put("idReserva", String.valueOf(idReserva));
                                parametros.put("idUsuario", sesion.obtenerIdUsuario());
                                parametros.put("idParqueo", idParqueo);
                                parametros.put("fechaHora", BaseDatosParqueoSv.fechaHoraActual());
                                parametros.put("estadoReserva", ContratoSv.RESERVA_ACTIVA);
                                sincronizarEnLinea("guardar_reserva", parametros);
                                Map<String, String> estadoParqueo = params();
                                estadoParqueo.put("idParqueo", idParqueo);
                                estadoParqueo.put("estado", ContratoSv.PARQUEO_EN_USO);
                                sincronizarEnLinea("estado_parqueo", estadoParqueo);
                                openActivity(MisReservasActivity.class);
                            } else {
                                String mensaje = "No se pudo registrar la reserva.";
                                if (idReserva == -1) {
                                    mensaje = "El parqueo seleccionado no existe.";
                                } else if (idReserva == -2) {
                                    mensaje = "El parqueo ya no esta disponible.";
                                } else if (idReserva == -3) {
                                    mensaje = "Ya tienes una reserva activa. Finalizala o cancelala antes de crear otra.";
                                }
                                Toast.makeText(BuscarParqueoActivity.this, mensaje, Toast.LENGTH_LONG).show();
                            }
                        }
                    }));
                fila.addView(button("Ruta", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        abrirRuta(latitud, longitud);
                    }
                }));
                elemento.addView(fila);
                diseno.addView(elemento);
            } while (cursor.moveToNext());
        }
        cursor.close();
    }
}
