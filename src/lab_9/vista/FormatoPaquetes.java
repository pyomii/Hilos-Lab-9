package lab_9.vista;

import lab_9.modelo.Paquete;
import lab_9.modelo.Prioridad;

public final class FormatoPaquetes {

    private FormatoPaquetes() {
    }

    public static String html(String actividad, Iterable<Paquete> paquetes) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='font-family:Arial;font-size:11px'>");

        if (actividad != null && !actividad.isEmpty()) {
            sb.append("<div style='color:#555555'>")
                    .append(escapar(actividad).replace("\n", "<br>"))
                    .append("</div>");
        }

        boolean hayPaquetes = false;
        if (paquetes != null) {
            for (Paquete paquete : paquetes) {
                hayPaquetes = true;
                sb.append("<div style='color:").append(color(paquete.getPrioridad()))
                        .append("'>").append(escapar(linea(paquete))).append("</div>");
            }
        }

        if (!hayPaquetes) {
            sb.append("<div style='color:#777777'>(vacío)</div>");
        }

        sb.append("</body></html>");
        return sb.toString();
    }

    public static String linea(Paquete paquete) {
        StringBuilder sb = new StringBuilder();
        sb.append(paquete.getCodigo())
                .append("  ").append(paquete.getPrioridad().getEtiqueta());
        if (paquete.getRuta() != null) {
            sb.append("  ").append(paquete.getRuta());
        }
        sb.append("  ").append(paquete.getPeso()).append(" kg");
        return sb.toString();
    }

    public static String color(Prioridad prioridad) {
        switch (prioridad) {
            case URGENTE:
                return "#C62828";
            case ALTA:
                return "#EF6C00";
            case NORMAL:
                return "#9A7D00";
            case BAJA:
            default:
                return "#2E7D32";
        }
    }

    private static String escapar(String texto) {
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
