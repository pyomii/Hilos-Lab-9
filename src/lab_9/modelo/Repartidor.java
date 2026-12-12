package lab_9.modelo;

import lab_9.estructuras.ListaEnlazada;

public class Repartidor {

    private final int identificador;
    private final String nombre;
    private final int capacidad;
    private final Ruta ruta;
    private final ListaEnlazada<Paquete> carga;

    private EstadoRepartidor estado;
    private int paquetesEntregados;

    public Repartidor(int identificador, String nombre, int capacidad, Ruta ruta) {
        this.identificador = identificador;
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.ruta = ruta;
        this.carga = new ListaEnlazada<>();
        this.estado = EstadoRepartidor.DISPONIBLE;
        this.paquetesEntregados = 0;
    }

    public synchronized void cargar(Paquete paquete) {
        if (carga.tamanio() >= capacidad) {
            throw new IllegalStateException(nombre + " ya esta lleno ("
                    + capacidad + " paquetes)");
        }
        carga.agregar(paquete);
    }

    public synchronized void descargar(Paquete paquete) {
        carga.eliminar(paquete);
    }

    public synchronized ListaEnlazada<Paquete> copiaCarga() {
        ListaEnlazada<Paquete> copia = new ListaEnlazada<>();
        for (Paquete paquete : carga) {
            copia.agregar(paquete);
        }
        return copia;
    }

    public synchronized int getCantidadCarga() {
        return carga.tamanio();
    }

    public synchronized boolean estaLleno() {
        return carga.tamanio() >= capacidad;
    }

    public synchronized EstadoRepartidor getEstado() {
        return estado;
    }

    public synchronized void setEstado(EstadoRepartidor estado) {
        this.estado = estado;
    }

    public synchronized int getPaquetesEntregados() {
        return paquetesEntregados;
    }

    public synchronized void incrementarEntregados() {
        paquetesEntregados++;
    }

    public int getIdentificador() {
        return identificador;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public Ruta getRuta() {
        return ruta;
    }
}
