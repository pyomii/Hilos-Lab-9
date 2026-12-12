package lab_9.modelo;

import java.util.Random;

public class GeneradorPaquetes {

    private final Random random = new Random();
    private final String[] clientes;
    private final String[] calles;
    private final String[] ciudades;

    private int consecutivo;

    public GeneradorPaquetes() {
        this.clientes = new String[]{
            "Carlos Lopez", "Maria Garcia", "Ana Martinez", "Javier Sanchez",
            "Laura Perez", "David Rodriguez", "Elena Fernandez", "Pablo Gomez",
            "Lucia Torres", "Sergio Diaz", "Marta Ruiz", "Andres Moreno"
        };
        this.calles = new String[]{
            "Carrer de Balmes", "Avinguda Diagonal", "Carrer de Sants",
            "Passeig de Gracia", "Carrer Major", "Rambla Nova",
            "Carrer del Mar", "Avinguda Meridiana"
        };
        this.ciudades = Ruta.ciudadesDisponibles();
        this.consecutivo = 0;
    }

    public Paquete generar() {
        consecutivo++;
        String codigo = String.format("PKG-%05d", consecutivo);
        String cliente = clientes[random.nextInt(clientes.length)];
        String ciudad = ciudades[random.nextInt(ciudades.length)];
        String direccion = calles[random.nextInt(calles.length)]
                + " " + (1 + random.nextInt(180))
                + ", " + (1 + random.nextInt(8)) + "º";
        double peso = Math.round((0.5 + random.nextDouble() * 9.5) * 10.0) / 10.0;
        return new Paquete(codigo, cliente, direccion, ciudad, peso, prioridadAleatoria());
    }

    private Prioridad prioridadAleatoria() {
        int valor = random.nextInt(100);
        if (valor < 15) {
            return Prioridad.URGENTE;
        }
        if (valor < 40) {
            return Prioridad.ALTA;
        }
        if (valor < 80) {
            return Prioridad.NORMAL;
        }
        return Prioridad.BAJA;
    }
}
