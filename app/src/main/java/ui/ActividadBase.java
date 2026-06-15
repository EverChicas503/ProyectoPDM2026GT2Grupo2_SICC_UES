package ui;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import sv.parqueosv.R;

// Ever Miguel Chicas Hernandez CH13006
// Oscar Roberto Vides Mendez
// Proyecto de innovacion - Programacion para dispositivos moviles
public abstract class ActividadBase extends Activity {
    private static final int TIEMPO_INACTIVIDAD_MS = 10 * 60 * 1000;
    protected static final int COLOR_PRIMARIO = Color.rgb(44, 51, 59);
    protected static final int COLOR_PRIMARIO_CLARO = Color.rgb(74, 85, 99);
    protected static final int COLOR_ACENTO = Color.rgb(38, 166, 154);
    protected static final int COLOR_ALERTA = Color.rgb(183, 78, 64);
    protected static final int COLOR_DORADO = Color.rgb(196, 150, 62);
    protected static final int COLOR_FONDO = Color.rgb(239, 242, 245);
    protected static final int COLOR_TEXTO = Color.rgb(30, 38, 47);
    protected static final int COLOR_SECUNDARIO = Color.rgb(91, 102, 114);
    protected static final int COLOR_BORDE = Color.rgb(213, 219, 226);
    protected static final String API_SYNC_URL = "http://192.168.1.23:8080/parqueo_api/sync.php";

    protected BaseDatosParqueoSv baseDatos;
    protected GestorSesion sesion;
    private Handler manejador = new Handler();

    private final Runnable cierreAutomatico = new Runnable() {
        @Override
        public void run() {
            if (sesion != null && sesion.estaAutenticado()) {
                Toast.makeText(ActividadBase.this, "Sesion cerrada por inactividad.", Toast.LENGTH_LONG).show();
                logout();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseDatos = new BaseDatosParqueoSv(this);
        sesion = new GestorSesion(this);
        baseDatos.getWritableDatabase();
    }

    @Override
    protected void onResume() {
        super.onResume();
        resetTimeout();
    }

    @Override
    protected void onPause() {
        super.onPause();
        manejador.removeCallbacks(cierreAutomatico);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        resetTimeout();
        return super.dispatchTouchEvent(ev);
    }

    protected boolean requireSession() {
        if (!sesion.estaAutenticado()) {
            startActivity(new Intent(this, AccesoActivity.class));
            finish();
            return false;
        }
        return true;
    }

    protected void resetTimeout() {
        manejador.removeCallbacks(cierreAutomatico);
        if (sesion != null && sesion.estaAutenticado()) {
            manejador.postDelayed(cierreAutomatico, TIEMPO_INACTIVIDAD_MS);
        }
    }

    protected LinearLayout screen(int layoutId, String titulo) {
        setContentView(layoutId);
        TextView vistaTitulo = (TextView) findViewById(R.id.txtTitulo);
        TextView vistaSubtitulo = (TextView) findViewById(R.id.txtSubtitulo);
        Button botonMenu = (Button) findViewById(R.id.btnMenu);
        Button botonSalir = (Button) findViewById(R.id.btnSalir);
        LinearLayout contenedor = (LinearLayout) findViewById(R.id.contenedorContenido);

        if (vistaTitulo != null) {
            vistaTitulo.setText(titulo);
        }
        if (vistaSubtitulo != null) {
            vistaSubtitulo.setText(sesion.obtenerNombre() + " | " + sesion.obtenerRol());
        }
        if (botonMenu != null) {
            botonMenu.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openActivity(MenuPrincipalActivity.class);
                }
            });
        }
        if (botonSalir != null) {
            botonSalir.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    logout();
                }
            });
        }
        if (contenedor != null) {
            contenedor.removeAllViews();
        }
        return contenedor;
    }

    protected LinearLayout baseLayout() {
        LinearLayout diseno = new LinearLayout(this);
        diseno.setOrientation(LinearLayout.VERTICAL);
        diseno.setPadding(dp(16), dp(16), dp(16), dp(20));
        diseno.setBackgroundColor(COLOR_FONDO);
        return diseno;
    }

    protected TextView text(String valor, int sp, int style) {
        TextView view = new TextView(this);
        view.setText(valor == null || valor.length() == 0 ? "-" : valor);
        view.setTextSize(sp);
        view.setTypeface(Typeface.DEFAULT, style);
        view.setTextColor(COLOR_TEXTO);
        view.setLineSpacing(dp(2), 1.0f);
        view.setPadding(0, dp(6), 0, dp(6));
        return view;
    }

    protected TextView sectionLabel(String valor) {
        TextView view = text(valor, 13, Typeface.BOLD);
        view.setTextColor(COLOR_PRIMARIO);
        view.setAllCaps(true);
        view.setPadding(0, dp(14), 0, dp(8));
        return view;
    }

    protected EditText input(String hint) {
        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setSingleLine(false);
        editText.setTextColor(COLOR_TEXTO);
        editText.setTextSize(15);
        editText.setHintTextColor(COLOR_SECUNDARIO);
        editText.setPadding(dp(14), dp(10), dp(14), dp(10));
        editText.setBackground(shape(Color.WHITE, COLOR_BORDE, 8));
        LinearLayout.LayoutParams parametros = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        parametros.setMargins(0, dp(6), 0, dp(8));
        editText.setLayoutParams(parametros);
        return editText;
    }

    protected Button button(String etiqueta, View.OnClickListener escucha) {
        Button button = new Button(this);
        button.setText(etiqueta);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setTextSize(14);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setMinHeight(dp(44));
        button.setPadding(dp(14), 0, dp(14), 0);
        button.setBackground(shape(COLOR_PRIMARIO, COLOR_PRIMARIO, 6));
        button.setOnClickListener(escucha);
        LinearLayout.LayoutParams parametros = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        parametros.setMargins(dp(4), dp(6), dp(8), dp(6));
        button.setLayoutParams(parametros);
        return button;
    }

    protected LinearLayout horizontal() {
        LinearLayout fila = new LinearLayout(this);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setGravity(Gravity.CENTER_VERTICAL);
        fila.setPadding(0, dp(4), 0, dp(4));
        return fila;
    }

    protected LinearLayout panel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(16));
        panel.setBackground(shape(Color.WHITE, COLOR_BORDE, 8));
        panel.setElevation(dp(2));
        LinearLayout.LayoutParams parametros = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        parametros.setMargins(0, dp(8), 0, dp(10));
        panel.setLayoutParams(parametros);
        return panel;
    }

    protected LinearLayout card(String titulo, String cuerpo, String accion, View.OnClickListener escucha) {
        LinearLayout panel = panel();
        panel.addView(text(titulo, 17, Typeface.BOLD));
        TextView bodyView = text(cuerpo, 14, Typeface.NORMAL);
        bodyView.setTextColor(COLOR_SECUNDARIO);
        panel.addView(bodyView);
        if (accion != null && escucha != null) {
            panel.addView(button(accion, escucha));
        }
        return panel;
    }

    protected TextView statusChip(String estado) {
        TextView etiquetaEstado = new TextView(this);
        etiquetaEstado.setText(estado);
        etiquetaEstado.setTextSize(12);
        etiquetaEstado.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        etiquetaEstado.setTextColor(Color.WHITE);
        etiquetaEstado.setGravity(Gravity.CENTER);
        int colorEstado = COLOR_SECUNDARIO;
        if (ContratoSv.PARQUEO_DISPONIBLE.equals(estado) || ContratoSv.RESERVA_ACTIVA.equals(estado)) {
            colorEstado = COLOR_ACENTO;
        } else if (ContratoSv.PARQUEO_EN_USO.equals(estado)) {
            colorEstado = COLOR_DORADO;
        } else if (ContratoSv.PARQUEO_NO_DISPONIBLE.equals(estado) || ContratoSv.RESERVA_CANCELADA.equals(estado)) {
            colorEstado = COLOR_ALERTA;
        } else if (ContratoSv.RESERVA_FINALIZADA.equals(estado)) {
            colorEstado = COLOR_PRIMARIO_CLARO;
        }
        etiquetaEstado.setBackground(shape(colorEstado, colorEstado, 8));
        etiquetaEstado.setPadding(dp(10), dp(4), dp(10), dp(4));
        LinearLayout.LayoutParams parametros = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        parametros.setMargins(0, dp(4), 0, dp(8));
        etiquetaEstado.setLayoutParams(parametros);
        return etiquetaEstado;
    }

    protected Spinner spinnerFrom(Cursor cursor, String columnaId, String columnaEtiqueta) {
        ArrayList<String> identificadores = new ArrayList<>();
        ArrayList<String> etiquetas = new ArrayList<>();
        while (cursor.moveToNext()) {
            identificadores.add(col(cursor, columnaId));
            etiquetas.add(col(cursor, columnaId) + " - " + col(cursor, columnaEtiqueta));
        }
        cursor.close();
        Spinner selector = new Spinner(this);
        selector.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, etiquetas));
        selector.setTag(identificadores);
        selector.setBackground(shape(Color.WHITE, COLOR_BORDE, 8));
        selector.setPadding(dp(10), dp(6), dp(10), dp(6));
        return selector;
    }

    protected Spinner spinnerWithValues(String[] valores) {
        ArrayList<String> ids = new ArrayList<>();
        ArrayList<String> etiquetas = new ArrayList<>();
        for (String valor : valores) {
            ids.add(valor);
            etiquetas.add(valor);
        }
        Spinner selector = new Spinner(this);
        selector.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, etiquetas));
        selector.setTag(ids);
        selector.setBackground(shape(Color.WHITE, COLOR_BORDE, 8));
        selector.setPadding(dp(10), dp(6), dp(10), dp(6));
        return selector;
    }

    @SuppressWarnings("unchecked")
    protected String selectedId(Spinner selector) {
        ArrayList<String> identificadores = (ArrayList<String>) selector.getTag();
        if (identificadores == null || identificadores.size() == 0) {
            return "";
        }
        return identificadores.get(selector.getSelectedItemPosition());
    }

    @SuppressWarnings("unchecked")
    protected void selectSpinner(Spinner selector, String id) {
        ArrayList<String> identificadores = (ArrayList<String>) selector.getTag();
        if (identificadores == null) {
            return;
        }
        for (int i = 0; i < identificadores.size(); i++) {
            if (identificadores.get(i).equals(id)) {
                selector.setSelection(i);
                return;
            }
        }
    }

    protected String col(Cursor cursor, String nombre) {
        int indice = cursor.getColumnIndex(nombre);
        if (indice < 0 || cursor.isNull(indice)) {
            return "";
        }
        return cursor.getString(indice);
    }

    protected String money(double valor) {
        return String.format(Locale.US, "%.2f", valor);
    }

    protected double parseMoney(String valor) {
        try {
            return Double.parseDouble(valor);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    protected double parseDouble(String valor) {
        try {
            return Double.parseDouble(valor);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    protected void abrirRuta(double latitud, double longitud) {
        Uri uri = Uri.parse("google.navigation:q=" + latitud + "," + longitud);
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        intent.setPackage("com.google.android.apps.maps");
        if (intent.resolveActivity(getPackageManager()) == null) {
            intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("geo:" + latitud + "," + longitud + "?q=" + latitud + "," + longitud));
        }
        startActivity(intent);
    }

    protected void openActivity(Class<?> actividad) {
        startActivity(new Intent(this, actividad));
    }

    protected void logout() {
        sesion.limpiar();
        Intent intencion = new Intent(this, AccesoActivity.class);
        intencion.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intencion);
    }

    protected Class<?> activityForOption(int opcion) {
        switch (opcion) {
            case ContratoSv.MENU_BUSCAR_PARQUEO:
                return BuscarParqueoActivity.class;
            case ContratoSv.MENU_MIS_RESERVAS:
                return MisReservasActivity.class;
            case ContratoSv.MENU_DISPONIBILIDAD:
                return DisponibilidadActivity.class;
            case ContratoSv.MENU_USUARIOS:
                return UsuariosActivity.class;
            case ContratoSv.MENU_ESTABLECIMIENTOS:
                return EstablecimientosActivity.class;
            case ContratoSv.MENU_PARQUEOS:
                return ParqueosActivity.class;
            case ContratoSv.MENU_MAPA_CERCANO:
                return MapaCercanoActivity.class;
            case ContratoSv.MENU_REPORTES:
                return ReportesActivity.class;
            default:
                return MenuPrincipalActivity.class;
        }
    }

    protected GradientDrawable shape(int relleno, int borde, int radioDp) {
        GradientDrawable dibujable = new GradientDrawable();
        dibujable.setColor(relleno);
        dibujable.setCornerRadius(dp(radioDp));
        dibujable.setStroke(dp(1), borde);
        return dibujable;
    }

    protected int dp(int valor) {
        return (int) (valor * getResources().getDisplayMetrics().density + 0.5f);
    }

    protected boolean hayInternet() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkInfo net = cm.getActiveNetworkInfo();
        return net != null && net.isConnectedOrConnecting();
    }

    protected void sincronizarEnLinea(final String accion, final Map<String, String> parametros) {
        if (!hayInternet()) {
            Toast.makeText(this, "Sin internet. Cambios guardados solo localmente.", Toast.LENGTH_LONG).show();
            return;
        }
        StringRequest peticion = new StringRequest(Request.Method.POST, API_SYNC_URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Toast.makeText(ActividadBase.this, "Nube: " + response, Toast.LENGTH_SHORT).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        String mensaje = "No se pudo sincronizar con la nube";
                        if (error.networkResponse != null) {
                            mensaje += " (" + error.networkResponse.statusCode + ")";
                        }
                        Toast.makeText(ActividadBase.this, mensaje, Toast.LENGTH_SHORT).show();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> datos = new HashMap<>();
                datos.put("accion", accion);
                if (parametros != null) {
                    datos.putAll(parametros);
                }
                return datos;
            }
        };
        Volley.newRequestQueue(this).add(peticion);
    }

    protected Map<String, String> params() {
        return new HashMap<>();
    }
}
