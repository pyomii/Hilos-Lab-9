package lab_9.hilos;

import lab_9.modelo.CentroLogistico;
import lab_9.modelo.ControlSimulacion;
import lab_9.modelo.EstadoPaquete;
import lab_9.modelo.Paquete;
import lab_9.modelo.Ruta;

public class HiloExpedicion extends Thread {

    private final CentroLogistico centro;
    private final ControlSimulacion control;

    public HiloExpedicion(CentroLogistico centro, ControlSimulacion control) {
        super("Expedicion");
        this.centro = centro;
        this.control = control;
    }

    @Override
    public void run() {
        try {
            while (control.estaActivo()) {
                Paquete paquete = centro.getEmpaquetado().tomar();
                if (paquete == null) {
                    break;
                }

                control.esperarTiempo(1200);
                if (!control.estaActivo()) {
                    break;
                }

                paquete.cambiarEstado(EstadoPaquete.EN_EXPEDICION);
                boolean agregado = centro.getExpedicion().agregar(paquete);
                if (agregado) {
                    centro.getRegistro().registrar(paquete.getCodigo()
                            + " en expedición ("
                            + Ruta.porCodigo(paquete.getRuta()).getNombre() + ")");
                    centro.getEstadisticas().registrarExpedido(paquete.getCodigo());
                }
            }
        } catch (RuntimeException e) {
            centro.getRegistro().registrar("ERROR en " + getName() + ": " + e.getMessage());
        }
    }
}
