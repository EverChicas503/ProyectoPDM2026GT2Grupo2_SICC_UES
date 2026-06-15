package ui;

// Ever Miguel Chicas Hernandez CH13006
// Oscar Roberto Vides Mendez
// Proyecto de innovacion - Programacion para dispositivos moviles
public final class ContratoSv {
    private ContratoSv() {
    }

    public static final String ROL_ADMINISTRADOR = "Administrador";
    public static final String ROL_GERENTE = "Gerente";
    public static final String ROL_TECNICO = "Tecnico";
    public static final String ROL_USUARIO = "Usuario";

    public static final String PARQUEO_DISPONIBLE = "Disponible";
    public static final String PARQUEO_NO_DISPONIBLE = "No disponible";
    public static final String PARQUEO_EN_USO = "En uso";

    public static final String RESERVA_ACTIVA = "Activa";
    public static final String RESERVA_FINALIZADA = "Finalizada";
    public static final String RESERVA_CANCELADA = "Cancelada";

    public static final int MENU_BUSCAR_PARQUEO = 1;
    public static final int MENU_MIS_RESERVAS = 2;
    public static final int MENU_DISPONIBILIDAD = 3;
    public static final int MENU_USUARIOS = 4;
    public static final int MENU_ESTABLECIMIENTOS = 5;
    public static final int MENU_PARQUEOS = 6;
    public static final int MENU_MAPA_CERCANO = 7;
    public static final int MENU_REPORTES = 8;
}
