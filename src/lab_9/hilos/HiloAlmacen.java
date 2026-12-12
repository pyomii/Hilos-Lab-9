package lab_9.hilos;

import lab_9.modelo.CentroLogistico;
import lab_9.modelo.ControlSimulacion;
import lab_9.modelo.EstadoPaquete;
import lab_9.modelo.Paquete;
import lab_9.modelo.Trabajador;

public class HiloAlmacen extends Thread implements Trabajador {

    private final CentroLogistico centro;
    private final ControlSimulacion control;

    private volatile Paquete paqueteActual;

    public HiloAlmacen(CentroLogistico centro, ControlSimulacion control) {
        super("Almacen");
        this.centro = centro;
        this.control = control;
    }

    @Override
    public void run() {
        try {
            while (control.estaActivo()) {
                Paquete paquete = centro.getRecepcion().tomar();
                if (paquete == null) {
                    break;
                }

                paqueteActual = paquete;
                control.esperarTiempo(400 + (long) (Math.random() * 500));
                if (!control.estaActivo()) {
                    break;
                }

                paquete.cambiarEstado(EstadoPaquete.ALMACENADO);
                boolean agregado = centro.getAlmacen().agregar(paquete);
                if (agregado) {
                    centro.getRegistro().registrar(paquete.getCodigo() + " almacenado");
                    centro.getEstadisticas().registrarAlmacenado(paquete.getCodigo());
                }
                paqueteActual = null;
            }
        } catch (RuntimeException e) {
            centro.getRegistro().registrar("ERROR en " + getName() + ": " + e.getMessage());
            paqueteActual = null;
        }
    }

    @Override
    public String getNombre() {
        return "Almacén";
    }

    @Override
    public Paquete getPaqueteActual() {
        return paqueteActual;
    }
}
