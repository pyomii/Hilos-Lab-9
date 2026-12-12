package lab_9.modelo;

public class Ruta {

    private final String codigo;
    private final String nombre;
    private final String[] ciudades;

    public static final Ruta RUTA_1 = new Ruta("R01", "Ruta 1",
            new String[]{"Barcelona Centro", "Eixample"});
    public static final Ruta RUTA_2 = new Ruta("R02", "Ruta 2",
            new String[]{"Gràcia", "Sants"});
    public static final Ruta RUTA_3 = new Ruta("R03", "Ruta 3",
            new String[]{"Sant Martí", "Horta"});
    public static final Ruta RUTA_4 = new Ruta("R04", "Ruta 4",
            new String[]{"Badalona", "Santa Coloma"});

    private static final Ruta[] TODAS = {RUTA_1, RUTA_2, RUTA_3, RUTA_4};

    public Ruta(String codigo, String nombre, String[] ciudades) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.ciudades = ciudades;
    }

    public static Ruta[] todas() {
        return TODAS;
    }

    public static Ruta porCiudad(String ciudad) {
        for (Ruta ruta : TODAS) {
            for (String c : ruta.getCiudades()) {
                if (c.equalsIgnoreCase(ciudad)) {
                    return ruta;
                }
            }
        }
        throw new IllegalArgumentException("No hay ruta para la ciudad: " + ciudad);
    }

    public static Ruta porCodigo(String codigo) {
        for (Ruta ruta : TODAS) {
            if (ruta.getCodigo().equals(codigo)) {
                return ruta;
            }
        }
        return RUTA_1;
    }

    public static String[] ciudadesDisponibles() {
        int total = 0;
        for (Ruta ruta : TODAS) {
            total += ruta.getCiudades().length;
        }
        String[] resultado = new String[total];
        int i = 0;
        for (Ruta ruta : TODAS) {
            for (String c : ruta.getCiudades()) {
                resultado[i] = c;
                i++;
            }
        }
        return resultado;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String[] getCiudades() {
        return ciudades;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
