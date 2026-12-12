package lab_9.modelo;

import lab_9.estructuras.ListaEnlazada;

public class ColaPaquetes {

    private final String nombre;
    private final int capacidad;
    private final ControlSimulacion control;
    private final ListaEnlazada<Paquete> elementos;

    public ColaPaquetes(String nombre, int capacidad, ControlSimulacion control) {
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.control = control;
        this.elementos = new ListaEnlazada<>();
    }

    public synchronized boolean agregar(Paquete paquete) {
        while (control.estaActivo()) {
            if (control.estaPausado()) {
                esperar();
                continue;
            }
            if (elementos.tamanio() < capacidad) {
                elementos.agregar(paquete);
                notifyAll();
                return true;
            }
            esperar();
        }
        return false;
    }

    public synchronized Paquete tomar() {
        while (control.estaActivo()) {
            if (control.estaPausado()) {
                esperar();
                continue;
            }
            if (!elementos.esVacia()) {
                Paquete paquete = elementos.eliminarPrimero();
                notifyAll();
                return paquete;
            }
            esperar();
        }
        return null;
    }

    public synchronized Paquete tomarPrioritario() {
        while (control.estaActivo()) {
            if (control.estaPausado()) {
                esperar();
                continue;
            }
            int indice = indiceMejorPrioridad(null);
            if (indice >= 0) {
                Paquete paquete = elementos.eliminarEn(indice);
                notifyAll();
                return paquete;
            }
            esperar();
        }
        return null;
    }

    public synchronized Paquete tomarParaRuta(String codigoRuta) {
        while (control.estaActivo()) {
            if (control.estaPausado()) {
                esperar();
                continue;
            }
            int indice = indiceMejorPrioridad(codigoRuta);
            if (indice >= 0) {
                Paquete paquete = elementos.eliminarEn(indice);
                notifyAll();
                return paquete;
            }
            esperar();
        }
        return null;
    }

    public synchronized Paquete tomarParaRutaSiHay(String codigoRuta) {
        if (!control.estaActivo() || control.estaPausado()) {
            return null;
        }
        int indice = indiceMejorPrioridad(codigoRuta);
        if (indice < 0) {
            return null;
        }
        Paquete paquete = elementos.eliminarEn(indice);
        notifyAll();
        return paquete;
    }

    public synchronized boolean eliminar(Paquete paquete) {
        boolean eliminado = elementos.eliminar(paquete);
        if (eliminado) {
            notifyAll();
        }
        return eliminado;
    }

    public synchronized ListaEnlazada<Paquete> instantanea() {
        ListaEnlazada<Paquete> copia = new ListaEnlazada<>();
        for (Paquete paquete : elementos) {
            copia.agregar(paquete);
        }
        return copia;
    }

    public synchronized int tamanio() {
        return elementos.tamanio();
    }

    public synchronized boolean estaVacia() {
        return elementos.esVacia();
    }

    public synchronized void limpiar() {
        elementos.limpiar();
        notifyAll();
    }

    public synchronized void despertar() {
        notifyAll();
    }

    public int getCapacidad() {
        return capacidad;
    }

    public String getNombre() {
        return nombre;
    }

    private int indiceMejorPrioridad(String codigoRuta) {
        int mejorIndice = -1;
        int mejorNivel = Integer.MAX_VALUE;
        int indice = 0;
        for (Paquete paquete : elementos) {
            if (codigoRuta == null || codigoRuta.equals(paquete.getRuta())) {
                int nivel = paquete.getPrioridad().getNivel();
                if (nivel < mejorNivel) {
                    mejorNivel = nivel;
                    mejorIndice = indice;
                }
            }
            indice++;
        }
        return mejorIndice;
    }

    private void esperar() {
        try {
            wait();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
