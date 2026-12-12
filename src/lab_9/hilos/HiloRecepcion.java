package lab_9.hilos;

import lab_9.modelo.CentroLogistico;
import lab_9.modelo.ControlSimulacion;
import lab_9.modelo.GeneradorPaquetes;
import lab_9.modelo.Paquete;

public class HiloRecepcion extends Thread {

    private static final int LOTE_INICIAL = 5;
    private static final long ESPERA_MINIMA_MS = 300;
    private static final long ESPERA_MAXIMA_MS = 800;

    private final CentroLogistico centro;
    private final ControlSimulacion control;
    private final GeneradorPaquetes generador;

    public HiloRecepcion(CentroLogistico centro, ControlSimulacion control) {
        super("Recepcion");
        this.centro = centro;
        this.control = control;
        this.generador = new GeneradorPaquetes();
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < LOTE_INICIAL && control.estaActivo(); i++) {
                recibirPaquete();
                control.esperarTiempo(250);
            }

            while (control.estaActivo()) {
                long espera = ESPERA_MINIMA_MS
                        + (long) (Math.random() * (ESPERA_MAXIMA_MS - ESPERA_MINIMA_MS));
                control.esperarTiempo(espera);
                if (!control.estaActivo()) {
                    break;
                }
                recibirPaquete();
            }
        } catch (RuntimeException e) {
            centro.getRegistro().registrar("ERROR en " + getName() + ": " + e.getMessage());
        }
    }

    private void recibirPaquete() {
        Paquete paquete = generador.generar();
        boolean agregado = centro.getRecepcion().agregar(paquete);
        if (agregado) {
            centro.getEstadisticas().registrarGenerado(paquete.getCodigo());
            centro.getRegistro().registrar(paquete.getCodigo()
                    + " recibido — " + paquete.getCliente()
                    + " (" + paquete.getCiudad()
                    + ", " + paquete.getPeso() + " kg, "
                    + paquete.getPrioridad().getEtiqueta() + ")");
        }
    }
}
