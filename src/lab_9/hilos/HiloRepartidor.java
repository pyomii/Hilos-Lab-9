package lab_9.hilos;

import java.util.Random;
import lab_9.modelo.CentroLogistico;
import lab_9.modelo.ControlSimulacion;
import lab_9.modelo.EstadoPaquete;
import lab_9.modelo.EstadoRepartidor;
import lab_9.modelo.Paquete;
import lab_9.modelo.Repartidor;
import lab_9.estructuras.ListaEnlazada;

public class HiloRepartidor extends Thread {

    private static final int PROBABILIDAD_AUSENTE = 20;
    private static final long ESPERA_CARGA_POR_DEFECTO_MS = 15000;

    private final Repartidor repartidor;
    private final CentroLogistico centro;
    private final ControlSimulacion control;
    private final Random random;
    private final long esperaMaximaCargaMs;

    public HiloRepartidor(Repartidor repartidor, CentroLogistico centro, ControlSimulacion control) {
        this(repartidor, centro, control, ESPERA_CARGA_POR_DEFECTO_MS);
    }

    public HiloRepartidor(Repartidor repartidor, CentroLogistico centro,
                          ControlSimulacion control, long esperaMaximaCargaMs) {
        super(repartidor.getNombre());
        this.repartidor = repartidor;
        this.centro = centro;
        this.control = control;
        this.random = new Random();
        this.esperaMaximaCargaMs = esperaMaximaCargaMs;
    }

    @Override
    public void run() {
        try {
            while (control.estaActivo()) {
                repartidor.setEstado(EstadoRepartidor.DISPONIBLE);
                cargarVehiculo();
                if (!control.estaActivo()) {
                    break;
                }
                if (repartidor.getCantidadCarga() == 0) {
                    continue;
                }

                repartidor.setEstado(EstadoRepartidor.EN_RUTA);
                centro.getRegistro().registrar(repartidor.getNombre()
                        + " inicia " + repartidor.getRuta().getNombre()
                        + " con " + repartidor.getCantidadCarga() + " paquete(s)");

                entregarCarga();
                if (!control.estaActivo()) {
                    break;
                }

                repartidor.setEstado(EstadoRepartidor.REGRESANDO);
                control.esperarTiempo(800);
                centro.getRegistro().registrar(repartidor.getNombre()
                        + " regresa al centro");
            }
        } catch (RuntimeException e) {
            centro.getRegistro().registrar("ERROR en " + getName() + ": " + e.getMessage());
        } finally {
            repartidor.setEstado(EstadoRepartidor.FUERA_DE_SERVICIO);
        }
    }

    private void cargarVehiculo() {
        if (repartidor.estaLleno()) {
            return;
        }

        String codigoRuta = repartidor.getRuta().getCodigo();
        Paquete primero;
        if (repartidor.getCantidadCarga() == 0) {
            primero = centro.getExpedicion().tomarParaRuta(codigoRuta);
        } else {
            primero = centro.getExpedicion().tomarParaRutaSiHay(codigoRuta);
        }
        if (primero == null) {
            return;
        }

        cargarPaquete(primero);
        repartidor.setEstado(EstadoRepartidor.CARGANDO);

        long esperaSinPaquetes = 0;
        while (control.estaActivo() && !repartidor.estaLleno()) {
            Paquete siguiente = centro.getExpedicion().tomarParaRutaSiHay(codigoRuta);
            if (siguiente != null) {
                cargarPaquete(siguiente);
                esperaSinPaquetes = 0;
                continue;
            }
            if (esperaSinPaquetes >= esperaMaximaCargaMs) {
                break;
            }
            control.esperarTiempo(200);
            esperaSinPaquetes += 200;
        }
    }

    private void cargarPaquete(Paquete paquete) {
        paquete.cambiarEstado(EstadoPaquete.EN_REPARTO);
        repartidor.cargar(paquete);
        centro.getReparto().agregar(paquete);
        centro.getRegistro().registrar(paquete.getCodigo()
                + " asignado a " + repartidor.getNombre()
                + " (" + repartidor.getRuta().getNombre() + ")");
    }

    private void entregarCarga() {
        ListaEnlazada<Paquete> carga = repartidor.copiaCarga();
        for (Paquete paquete : carga) {
            if (!control.estaActivo()) {
                return;
            }

            if (paquete.getEstado() == EstadoPaquete.NUEVO_INTENTO) {
                paquete.cambiarEstado(EstadoPaquete.EN_REPARTO);
            }

            repartidor.setEstado(EstadoRepartidor.ENTREGANDO);
            control.esperarTiempo(700 + random.nextInt(800));
            if (!control.estaActivo()) {
                return;
            }

            boolean clienteAusente = random.nextInt(100) < PROBABILIDAD_AUSENTE;
            if (clienteAusente) {
                registrarIntentoFallido(paquete);
            } else {
                registrarEntrega(paquete);
            }
        }

        if (control.estaActivo()) {
            repartidor.setEstado(EstadoRepartidor.EN_RUTA);
        }
    }

    private void registrarEntrega(Paquete paquete) {
        paquete.cambiarEstado(EstadoPaquete.ENTREGADO);
        paquete.marcarEntrega();

        repartidor.descargar(paquete);
        centro.getReparto().eliminar(paquete);
        centro.getEntregados().agregar(paquete);
        repartidor.incrementarEntregados();

        long tiempoMs = paquete.getHoraEntrega() - paquete.getHoraCreacion();
        centro.getEstadisticas().registrarEntrega(paquete.getCodigo(), tiempoMs);
        centro.getRegistro().registrar(paquete.getCodigo()
                + " entregado por " + repartidor.getNombre());
    }

    private void registrarIntentoFallido(Paquete paquete) {
        int intento = paquete.incrementarIntento();
        if (intento >= 3) {
            paquete.cambiarEstado(EstadoPaquete.NUEVO_INTENTO);
            paquete.cambiarEstado(EstadoPaquete.DEVUELTO);
            repartidor.descargar(paquete);
            centro.getReparto().eliminar(paquete);
            centro.getDevueltos().agregar(paquete);
            centro.getEstadisticas().registrarDevuelto(paquete.getCodigo());
            centro.getRegistro().registrar(paquete.getCodigo()
                    + " devuelto tras 3 intentos fallidos");
        } else {
            paquete.cambiarEstado(EstadoPaquete.NUEVO_INTENTO);
            centro.getRegistro().registrar(paquete.getCodigo()
                    + " cliente ausente — nuevo intento " + intento + "/3");
        }
    }

    public Repartidor getRepartidor() {
        return repartidor;
    }
}
