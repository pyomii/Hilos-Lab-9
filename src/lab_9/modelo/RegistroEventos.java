package lab_9.modelo;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import lab_9.estructuras.ListaEnlazada;

public class RegistroEventos {

    private static final int MAXIMO_LINEAS = 1500;
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private final ListaEnlazada<String> lineas = new ListaEnlazada<>();
    private int version;

    public RegistroEventos() {
        this.version = 0;
    }

    public synchronized void registrar(String mensaje) {
        String hora = LocalTime.now().format(FORMATO);
        lineas.agregar(hora + " | " + mensaje);
        if (lineas.tamanio() > MAXIMO_LINEAS) {
            lineas.eliminarPrimero();
        }
        version++;
    }

    public synchronized String obtenerTexto() {
        StringBuilder sb = new StringBuilder();
        for (String linea : lineas) {
            sb.append(linea).append('\n');
        }
        return sb.toString();
    }

    public synchronized int getVersion() {
        return version;
    }
}
