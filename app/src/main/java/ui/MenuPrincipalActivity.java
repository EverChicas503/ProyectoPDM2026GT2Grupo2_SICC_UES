package ui;

import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import sv.parqueosv.R;

// Ever Miguel Chicas Hernandez CH13006
// Oscar Roberto Vides Mendez
// Proyecto de innovacion - Programacion para dispositivos moviles
public class MenuPrincipalActivity extends ActividadBase {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }

        LinearLayout diseno = screen(R.layout.activity_menu_principal, "Menu principal");
        Cursor cursor = baseDatos.obtenerMenuPorRol(sesion.obtenerRol());
        while (cursor.moveToNext()) {
            final int opcion = cursor.getInt(cursor.getColumnIndex("idOpcion"));
            final Class<?> destino = activityForOption(opcion);
            diseno.addView(menuTile(opcion, col(cursor, "nombreDisplay"), col(cursor, "descripcion"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (baseDatos.puedeAcceder(sesion.obtenerRol(), opcion)) {
                                openActivity(destino);
                            } else {
                                Toast.makeText(MenuPrincipalActivity.this, "Acceso no autorizado.", Toast.LENGTH_LONG).show();
                            }
                        }
                    }));
        }
        cursor.close();
    }

    private LinearLayout menuTile(int opcion, String titulo, String descripcion, View.OnClickListener escucha) {
        LinearLayout tile = panel();
        tile.setClickable(true);
        tile.setOnClickListener(escucha);
        LinearLayout fila = horizontal();
        TextView insignia = text(String.valueOf(opcion), 16, Typeface.BOLD);
        insignia.setTextColor(android.graphics.Color.WHITE);
        insignia.setGravity(android.view.Gravity.CENTER);
        insignia.setBackground(shape(opcion % 2 == 0 ? COLOR_PRIMARIO_CLARO : COLOR_ACENTO, COLOR_PRIMARIO, 8));
        LinearLayout.LayoutParams parametrosInsignia = new LinearLayout.LayoutParams(dp(44), dp(44));
        parametrosInsignia.setMargins(0, 0, dp(14), 0);
        insignia.setLayoutParams(parametrosInsignia);
        fila.addView(insignia);
        LinearLayout textoModulo = new LinearLayout(this);
        textoModulo.setOrientation(LinearLayout.VERTICAL);
        textoModulo.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        textoModulo.addView(text(titulo, 18, Typeface.BOLD));
        TextView resumen = text(descripcion, 13, Typeface.NORMAL);
        resumen.setTextColor(COLOR_SECUNDARIO);
        textoModulo.addView(resumen);
        fila.addView(textoModulo);
        tile.addView(fila);
        return tile;
    }
}
