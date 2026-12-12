package lab_9.hilos;

import lab_9.modelo.CentroLogistico;
import lab_9.modelo.ControlSimulacion;
import lab_9.modelo.EstadoPaquete;
import lab_9.modelo.Paquete;
import lab_9.modelo.Ruta;
import lab_9.modelo.Trabajador;

public class HiloClasificador extends Thread implements Trabajador {

    private final String nombre;
    private final CentroLogistico centro;
    private final ControlSimulacion control;

    private volatile Paquete paqueteActual;

    public HiloClasificador(String nombre, CentroLogistico centro, ControlSimulacion control) {
        super(nombre);
        this.nombre = nombre;
        this.centro = centro;
        this.control = control;
    }

    @Override
    public void run() {
        try {
            while (control.estaActivo()) {
                Paquete paquete = centro.getAlmacen().tomarPrioritario();
                if (paquete == null) {
                    break;
                }

                paqueteActual = paquete;
                paquete.cambiarEstado(EstadoPaquete.CLASIFICANDO);
                centro.getRegistro().registrar(paquete.getCodigo()
                        + " tomado por " + nombre);

                control.esperarTiempo(600 + (long) (Math.random() * 800));
                if (!control.estaActivo()) {
                    break;
                }

                Ruta ruta = Ruta.porCiudad(paquete.getCiudad());
                paquete.setRuta(ruta.getCodigo());
                paquete.cambiarEstado(EstadoPaquete.CLASIFICADO);

                boolean agregado = centro.getClasificacion().agregar(paquete);
                if (agregado) {
                    centro.getRegistro().registrar(paquete.getCodigo()
                            + " clasificado → " + ruta.getNombre()
                            + " (" + paquete.getCiudad() + ")");
                    centro.getEstadisticas().registrarClasificado(paquete.getCodigo());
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
        return nombre;
    }

    @Override
    public Paquete getPaqueteActual() {
        return paqueteActual;
    }
}
