package lab_9.modelo;

public enum Prioridad {
    URGENTE(0, "URGENTE"),
    ALTA(1, "ALTA"),
    NORMAL(2, "NORMAL"),
    BAJA(3, "BAJA");

    private final int nivel;
    private final String etiqueta;

    Prioridad(int nivel, String etiqueta) {
        this.nivel = nivel;
        this.etiqueta = etiqueta;
    }

    public int getNivel() {
        return nivel;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
