package lab_9.hilos;

import lab_9.estructuras.ListaEnlazada;
import lab_9.modelo.CentroLogistico;
import lab_9.modelo.ControlSimulacion;
import lab_9.modelo.Repartidor;
import lab_9.modelo.Ruta;

public class Simulacion {

    private static final long ESPERA_MAXIMA_CARGA_MS = 15000;

    private final CentroLogistico centro;
    private final ControlSimulacion control;

    private final ListaEnlazada<Thread> hilos;
    private final HiloAlmacen almacen;
    private final ListaEnlazada<HiloClasificador> clasificadores;
    private final ListaEnlazada<HiloEmpaquetador> empaquetadores;
    private final ListaEnlazada<HiloRepartidor> repartidores;

    private boolean iniciada;

    public Simulacion() {
        this.control = new ControlSimulacion();
        this.centro = new CentroLogistico(control);
        this.hilos = new ListaEnlazada<>();
        this.clasificadores = new ListaEnlazada<>();
        this.empaquetadores = new ListaEnlazada<>();
        this.repartidores = new ListaEnlazada<>();
        this.iniciada = false;

        agregarHilo(new HiloRecepcion(centro, control));
        almacen = new HiloAlmacen(centro, control);
        agregarHilo(almacen);

        for (int i = 1; i <= 3; i++) {
            HiloClasificador clasificador =
                    new HiloClasificador("Clasificador-" + i, centro, control);
            clasificadores.agregar(clasificador);
            agregarHilo(clasificador);
        }

        for (int i = 1; i <= 2; i++) {
            HiloEmpaquetador empaquetador =
                    new HiloEmpaquetador("Empaquetador-" + i, centro, control);
            empaquetadores.agregar(empaquetador);
            agregarHilo(empaquetador);
        }

        agregarHilo(new HiloExpedicion(centro, control));

        Ruta[] rutas = Ruta.todas();
        int[] capacidades = {5, 4, 6, 5};
        for (int i = 0; i < rutas.length; i++) {
            Repartidor repartidor = new Repartidor(i + 1,
                    "Repartidor-" + (i + 1), capacidades[i], rutas[i]);
            HiloRepartidor hilo = new HiloRepartidor(repartidor, centro, control,
                    ESPERA_MAXIMA_CARGA_MS);
            repartidores.agregar(hilo);
            agregarHilo(hilo);
        }
    }

    private void agregarHilo(Thread hilo) {
        hilos.agregar(hilo);
    }

    public void iniciar() {
        if (iniciada) {
            return;
        }
        iniciada = true;
        centro.getRegistro().registrar("=== Simulación iniciada ("
                + hilos.tamanio() + " hilos) ===");
        for (Thread hilo : hilos) {
            hilo.start();
        }
    }

    public void pausar() {
        if (!estaActiva()) {
            return;
        }
        control.pausar();
        centro.despertarTodas();
        centro.getRegistro().registrar("=== Simulación pausada ===");
    }

    public void reanudar() {
        if (!estaActiva()) {
            return;
        }
        control.reanudar();
        centro.despertarTodas();
        centro.getRegistro().registrar("=== Simulación reanudada ===");
    }

    public void detener() {
        if (!iniciada && !control.estaActivo()) {
            return;
        }
        control.detener();
        centro.despertarTodas();
        centro.getRegistro().registrar("=== Simulación detenida ===");
        iniciada = false;

        Thread cierre = new Thread(new Runnable() {
            @Override
            public void run() {
                for (Thread hilo : hilos) {
                    try {
                        hilo.join(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        }, "Cierre");
        cierre.setDaemon(true);
        cierre.start();
    }

    public boolean estaActiva() {
        return iniciada && control.estaActivo();
    }

    public boolean estaPausada() {
        return iniciada && control.estaPausado();
    }

    public CentroLogistico getCentro() {
        return centro;
    }

    public ListaEnlazada<HiloClasificador> getClasificadores() {
        return clasificadores;
    }

    public HiloAlmacen getAlmacen() {
        return almacen;
    }

    public ListaEnlazada<HiloEmpaquetador> getEmpaquetadores() {
        return empaquetadores;
    }

    public ListaEnlazada<HiloRepartidor> getRepartidores() {
        return repartidores;
    }
}
