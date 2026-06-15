package ui;

import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.util.Map;

import sv.parqueosv.R;

// Ever Miguel Chicas Hernandez CH13006
// Oscar Roberto Vides Mendez
// Proyecto de innovacion - Programacion para dispositivos moviles
public class MisReservasActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }
        render();
    }

    private void render() {
        LinearLayout diseno = screen(R.layout.activity_mis_reservas, "Mis reservas");
        Cursor cursor = baseDatos.listarReservasUsuario(sesion.obtenerIdUsuario());
        if (!cursor.moveToFirst()) {
            diseno.addView(text("Aun no tienes reservas registradas.", 15, Typeface.NORMAL));
        } else {
            do {
                final String idReserva = col(cursor, "idReserva");
                final String idParqueo = col(cursor, "idParqueo");
                String estado = col(cursor, "estadoReserva");
                final double latitud = cursor.getDouble(cursor.getColumnIndex("latitud"));
                final double longitud = cursor.getDouble(cursor.getColumnIndex("longitud"));
                LinearLayout elemento = panel();
                elemento.addView(text("Reserva #" + idReserva + " - " + col(cursor, "establecimiento"), 17, Typeface.BOLD));
                elemento.addView(statusChip(estado));
                elemento.addView(text("Parqueo: " + col(cursor, "parqueo") +
                        "\nFecha/hora: " + col(cursor, "fechaHora") +
                        "\nPrecio fijo por hora/fraccion: $" + money(cursor.getDouble(cursor.getColumnIndex("precio"))) +
                        "\nDireccion: " + col(cursor, "direccion"), 14, Typeface.NORMAL));
                if (ContratoSv.RESERVA_ACTIVA.equals(estado)) {
                    String contenidoQr = "PARK-SV|RESERVA:" + idReserva + "|USUARIO:" + sesion.obtenerIdUsuario();
                    ImageView qr = new ImageView(this);
                    qr.setImageBitmap(generarQr(contenidoQr));
                    qr.setAdjustViewBounds(true);
                    qr.setPadding(0, dp(8), 0, dp(8));
                    elemento.addView(qr);
                    elemento.addView(text("Codigo de validacion: " + contenidoQr, 13, Typeface.BOLD));
                    LinearLayout fila = horizontal();
                    fila.addView(button("Ruta", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            abrirRuta(latitud, longitud);
                        }
                    }));
                    fila.addView(button("Cancelar", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            String resultado = baseDatos.cancelarReserva(idReserva, sesion.obtenerIdUsuario());
                            Toast.makeText(MisReservasActivity.this, resultado, Toast.LENGTH_LONG).show();
                            if (resultado.startsWith("Reserva cancelada")) {
                                sincronizarEstadoReserva(idReserva, idParqueo, ContratoSv.RESERVA_CANCELADA);
                            }
                            render();
                        }
                    }));
                    fila.addView(button("Finalizar", new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            String resultado = baseDatos.finalizarReserva(idReserva);
                            Toast.makeText(MisReservasActivity.this, resultado, Toast.LENGTH_LONG).show();
                            if (resultado.startsWith("Ingreso validado")) {
                                sincronizarEstadoReserva(idReserva, idParqueo, ContratoSv.RESERVA_FINALIZADA);
                            }
                            render();
                        }
                    }));
                    elemento.addView(fila);
                }
                diseno.addView(elemento);
            } while (cursor.moveToNext());
        }
        cursor.close();
    }

    private Bitmap generarQr(String contenido) {
        int tamano = dp(232);
        Bitmap bitmap = Bitmap.createBitmap(tamano, tamano, Bitmap.Config.ARGB_8888);
        try {
            BitMatrix matriz = new QRCodeWriter().encode(contenido, BarcodeFormat.QR_CODE, tamano, tamano);
            for (int y = 0; y < tamano; y++) {
                for (int x = 0; x < tamano; x++) {
                    bitmap.setPixel(x, y, matriz.get(x, y) ? COLOR_PRIMARIO : Color.WHITE);
                }
            }
        } catch (WriterException e) {
            bitmap.eraseColor(Color.WHITE);
        }
        return bitmap;
    }

    private void sincronizarEstadoReserva(String idReserva, String idParqueo, String estadoReserva) {
        Map<String, String> parametros = params();
        parametros.put("idReserva", idReserva);
        parametros.put("estadoReserva", estadoReserva);
        sincronizarEnLinea("estado_reserva", parametros);

        Map<String, String> estadoParqueo = params();
        estadoParqueo.put("idParqueo", idParqueo);
        estadoParqueo.put("estado", ContratoSv.PARQUEO_DISPONIBLE);
        sincronizarEnLinea("estado_parqueo", estadoParqueo);
    }
}
