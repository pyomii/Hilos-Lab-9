package lab_9.hilos;

import lab_9.modelo.CentroLogistico;
import lab_9.modelo.ControlSimulacion;
import lab_9.modelo.EstadoPaquete;
import lab_9.modelo.Paquete;
import lab_9.modelo.Trabajador;

public class HiloEmpaquetador extends Thread implements Trabajador {

    private final String nombre;
    private final CentroLogistico centro;
    private final ControlSimulacion control;

    private volatile Paquete paqueteActual;

    public HiloEmpaquetador(String nombre, CentroLogistico centro, ControlSimulacion control) {
        super(nombre);
        this.nombre = nombre;
        this.centro = centro;
        this.control = control;
    }

    @Override
    public void run() {
        try {
            while (control.estaActivo()) {
                Paquete paquete = centro.getClasificacion().tomarPrioritario();
                if (paquete == null) {
                    break;
                }

                paqueteActual = paquete;
                paquete.cambiarEstado(EstadoPaquete.EMPAQUETANDO);
                centro.getRegistro().registrar(paquete.getCodigo()
                        + " tomado por " + nombre + " para empaquetar");

                long tiempo = tiempoEmpaquetado(paquete.getPeso());
                control.esperarTiempo(tiempo);
                if (!control.estaActivo()) {
                    break;
                }

                paquete.cambiarEstado(EstadoPaquete.EMPAQUETADO);
                boolean agregado = centro.getEmpaquetado().agregar(paquete);
                if (agregado) {
                    centro.getRegistro().registrar(paquete.getCodigo()
                            + " empaquetado (" + (tiempo / 1000) + " s, "
                            + paquete.getPeso() + " kg)");
                    centro.getEstadisticas().registrarEmpaquetado(paquete.getCodigo());
                }
                paqueteActual = null;
            }
        } catch (RuntimeException e) {
            centro.getRegistro().registrar("ERROR en " + getName() + ": " + e.getMessage());
            paqueteActual = null;
        }
    }

    private long tiempoEmpaquetado(double peso) {
        if (peso <= 2.0) {
            return 1000;
        }
        if (peso <= 5.0) {
            return 2000;
        }
        return 3000;
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public Paquete getPaqueteActual() {
        return paqueteActual;
    }
}
