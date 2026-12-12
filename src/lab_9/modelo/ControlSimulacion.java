package lab_9.modelo;

public class ControlSimulacion {

    private boolean activo;
    private boolean pausado;

    public ControlSimulacion() {
        this.activo = true;
        this.pausado = false;
    }

    public synchronized boolean estaActivo() {
        return activo;
    }

    public synchronized boolean estaPausado() {
        return pausado;
    }

    public synchronized void pausar() {
        pausado = true;
    }

    public synchronized void reanudar() {
        pausado = false;
        notifyAll();
    }

    public synchronized void detener() {
        activo = false;
        pausado = false;
        notifyAll();
    }

    public synchronized void esperarSiPausado() {
        while (activo && pausado) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public void esperarTiempo(long milisegundos) {
        long restante = milisegundos;
        while (restante > 0 && estaActivo()) {
            esperarSiPausado();
            if (!estaActivo()) {
                return;
            }
            long paso = Math.min(restante, 100);
            try {
                Thread.sleep(paso);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            restante -= paso;
        }
    }
}
