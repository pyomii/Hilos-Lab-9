package lab_9.modelo;

public class Paquete {

    private final String codigo;
    private final String cliente;
    private final String direccion;
    private final String ciudad;
    private final double peso;
    private final Prioridad prioridad;
    private final long horaCreacion;

    private EstadoPaquete estado;
    private String ruta;
    private int intentos;
    private long horaEntrega;

    public Paquete(String codigo, String cliente, String direccion, String ciudad,
                   double peso, Prioridad prioridad) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.peso = peso;
        this.prioridad = prioridad;
        this.estado = EstadoPaquete.RECIBIDO;
        this.ruta = null;
        this.intentos = 0;
        this.horaEntrega = 0;
        this.horaCreacion = System.currentTimeMillis();
    }

    public synchronized void cambiarEstado(EstadoPaquete nuevo) {
        if (!estado.puedeTransicionarA(nuevo)) {
            throw new IllegalStateException("Transicion invalida para " + codigo
                    + ": " + estado + " -> " + nuevo);
        }
        estado = nuevo;
    }

    public synchronized EstadoPaquete getEstado() {
        return estado;
    }

    public synchronized String getRuta() {
        return ruta;
    }

    public synchronized void setRuta(String ruta) {
        this.ruta = ruta;
    }

    public synchronized int getIntentos() {
        return intentos;
    }

    public synchronized int incrementarIntento() {
        intentos++;
        return intentos;
    }

    public synchronized long getHoraEntrega() {
        return horaEntrega;
    }

    public synchronized void marcarEntrega() {
        horaEntrega = System.currentTimeMillis();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getCliente() {
        return cliente;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getCiudad() {
        return ciudad;
    }

    public double getPeso() {
        return peso;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public long getHoraCreacion() {
        return horaCreacion;
    }

    public String getEtiqueta() {
        return codigo + "  " + prioridad.getEtiqueta();
    }

    @Override
    public String toString() {
        return codigo;
    }
}
