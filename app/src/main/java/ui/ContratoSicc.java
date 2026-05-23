package ui;

public final class ContratoSicc {
    private ContratoSicc() {
    }

    public static final String ROL_SOLICITANTE = "SOLICITANTE";
    public static final String ROL_DOCENTE = "DOCENTE";
    public static final String ROL_ADMINISTRATIVO = "ADMINISTRATIVO";
    public static final String ROL_JEFE_AREA = "JEFE_AREA";
    public static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";

    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_APROBADA = "Aprobada";
    public static final String ESTADO_RECHAZADA = "Rechazada";
    public static final String ESTADO_CANCELADA = "Cancelada";

    public static final int MENU_NUEVA_SOLICITUD = 1;
    public static final int MENU_MIS_SOLICITUDES = 2;
    public static final int MENU_APROBACIONES = 3;
    public static final int MENU_USUARIOS = 4;
    public static final int MENU_UNIDADES = 5;
    public static final int MENU_CAPACITACIONES = 6;
    public static final int MENU_NECESIDADES = 7;
    public static final int MENU_REPORTES = 8;
}
