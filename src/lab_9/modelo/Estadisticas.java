package lab_9.modelo;

public class Estadisticas {

    private int generados;
    private int almacenados;
    private int clasificados;
    private int empaquetados;
    private int expedidos;
    private int entregados;
    private int devueltos;

    private long sumaTiemposMs;
    private int muestrasTiempo;

    private String ultimoRecibido;
    private String ultimoAlmacenado;
    private String ultimoClasificado;
    private String ultimoEmpaquetado;
    private String ultimoExpedido;
    private String ultimoEntregado;
    private String ultimoDevuelto;

    public Estadisticas() {
        ultimoRecibido = "—";
        ultimoAlmacenado = "—";
        ultimoClasificado = "—";
        ultimoEmpaquetado = "—";
        ultimoExpedido = "—";
        ultimoEntregado = "—";
        ultimoDevuelto = "—";
    }

    public synchronized void registrarGenerado(String codigo) {
        generados++;
        ultimoRecibido = codigo;
    }

    public synchronized void registrarAlmacenado(String codigo) {
        almacenados++;
        ultimoAlmacenado = codigo;
    }

    public synchronized void registrarClasificado(String codigo) {
        clasificados++;
        ultimoClasificado = codigo;
    }

    public synchronized void registrarEmpaquetado(String codigo) {
        empaquetados++;
        ultimoEmpaquetado = codigo;
    }

    public synchronized void registrarExpedido(String codigo) {
        expedidos++;
        ultimoExpedido = codigo;
    }

    public synchronized void registrarEntrega(String codigo, long tiempoMs) {
        entregados++;
        ultimoEntregado = codigo;
        if (tiempoMs > 0) {
            sumaTiemposMs += tiempoMs;
            muestrasTiempo++;
        }
    }

    public synchronized void registrarDevuelto(String codigo) {
        devueltos++;
        ultimoDevuelto = codigo;
    }

    public synchronized int getGenerados() {
        return generados;
    }

    public synchronized int getAlmacenados() {
        return almacenados;
    }

    public synchronized int getClasificados() {
        return clasificados;
    }

    public synchronized int getEmpaquetados() {
        return empaquetados;
    }

    public synchronized int getExpedidos() {
        return expedidos;
    }

    public synchronized int getEntregados() {
        return entregados;
    }

    public synchronized int getDevueltos() {
        return devueltos;
    }

    public synchronized String getUltimoRecibido() {
        return ultimoRecibido;
    }

    public synchronized String getUltimoAlmacenado() {
        return ultimoAlmacenado;
    }

    public synchronized String getUltimoClasificado() {
        return ultimoClasificado;
    }

    public synchronized String getUltimoEmpaquetado() {
        return ultimoEmpaquetado;
    }

    public synchronized String getUltimoExpedido() {
        return ultimoExpedido;
    }

    public synchronized String getUltimoEntregado() {
        return ultimoEntregado;
    }

    public synchronized String getUltimoDevuelto() {
        return ultimoDevuelto;
    }

    public synchronized int getPendientes() {
        int pendientes = generados - entregados - devueltos;
        return Math.max(0, pendientes);
    }

    public synchronized int getEnProceso() {
        return getPendientes();
    }

    public synchronized double getTiempoPromedioSegundos() {
        if (muestrasTiempo == 0) {
            return 0.0;
        }
        return (sumaTiemposMs / (double) muestrasTiempo) / 1000.0;
    }
}
