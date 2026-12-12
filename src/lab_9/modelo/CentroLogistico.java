package lab_9.modelo;

public class CentroLogistico {

    public static final int CAPACIDAD_RECEPCION = 10;
    public static final int CAPACIDAD_ALMACEN = 20;
    public static final int CAPACIDAD_CLASIFICACION = 10;
    public static final int CAPACIDAD_EMPAQUETADO = 8;
    public static final int CAPACIDAD_EXPEDICION = 15;

    private final ColaPaquetes recepcion;
    private final ColaPaquetes almacen;
    private final ColaPaquetes clasificacion;
    private final ColaPaquetes empaquetado;
    private final ColaPaquetes expedicion;
    private final ColaPaquetes reparto;
    private final ColaPaquetes entregados;
    private final ColaPaquetes devueltos;

    private final Estadisticas estadisticas;
    private final RegistroEventos registro;

    public CentroLogistico(ControlSimulacion control) {
        recepcion = new ColaPaquetes("Recepción", CAPACIDAD_RECEPCION, control);
        almacen = new ColaPaquetes("Almacén", CAPACIDAD_ALMACEN, control);
        clasificacion = new ColaPaquetes("Clasificación", CAPACIDAD_CLASIFICACION, control);
        empaquetado = new ColaPaquetes("Empaquetado", CAPACIDAD_EMPAQUETADO, control);
        expedicion = new ColaPaquetes("Expedición", CAPACIDAD_EXPEDICION, control);

        reparto = new ColaPaquetes("Reparto", Integer.MAX_VALUE, control);
        entregados = new ColaPaquetes("Entregados", Integer.MAX_VALUE, control);
        devueltos = new ColaPaquetes("Devueltos", Integer.MAX_VALUE, control);

        estadisticas = new Estadisticas();
        registro = new RegistroEventos();
    }

    public void despertarTodas() {
        recepcion.despertar();
        almacen.despertar();
        clasificacion.despertar();
        empaquetado.despertar();
        expedicion.despertar();
        reparto.despertar();
        entregados.despertar();
        devueltos.despertar();
    }

    public int totalEnListas() {
        return recepcion.tamanio() + almacen.tamanio() + clasificacion.tamanio()
                + empaquetado.tamanio() + expedicion.tamanio() + reparto.tamanio();
    }

    public ColaPaquetes getRecepcion() {
        return recepcion;
    }

    public ColaPaquetes getAlmacen() {
        return almacen;
    }

    public ColaPaquetes getClasificacion() {
        return clasificacion;
    }

    public ColaPaquetes getEmpaquetado() {
        return empaquetado;
    }

    public ColaPaquetes getExpedicion() {
        return expedicion;
    }

    public ColaPaquetes getReparto() {
        return reparto;
    }

    public ColaPaquetes getEntregados() {
        return entregados;
    }

    public ColaPaquetes getDevueltos() {
        return devueltos;
    }

    public Estadisticas getEstadisticas() {
        return estadisticas;
    }

    public RegistroEventos getRegistro() {
        return registro;
    }
}
