package lab_9.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.border.TitledBorder;
import lab_9.estructuras.ListaEnlazada;
import lab_9.modelo.Paquete;

public class PanelEtapa extends JPanel {

    private final JTextPane areaContenido;
    private final JProgressBar barraOcupacion;
    private final JLabel etiquetaResumen;
    private String ultimoHtml;

    public PanelEtapa(String titulo) {
        setLayout(new BorderLayout(4, 4));

        TitledBorder borde = BorderFactory.createTitledBorder(titulo);
        borde.setTitleFont(new Font("Arial", Font.BOLD, 12));
        setBorder(borde);

        areaContenido = new JTextPane();
        areaContenido.setContentType("text/html");
        areaContenido.setEditable(false);
        areaContenido.setFont(new Font("Arial", Font.PLAIN, 12));
        areaContenido.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(areaContenido);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);

        etiquetaResumen = new JLabel(" ");
        etiquetaResumen.setFont(new Font("Arial", Font.PLAIN, 11));

        barraOcupacion = new JProgressBar(0, 1);
        barraOcupacion.setStringPainted(true);
        barraOcupacion.setFont(new Font("Arial", Font.PLAIN, 11));

        JPanel pie = new JPanel(new BorderLayout());
        pie.add(etiquetaResumen, BorderLayout.NORTH);
        pie.add(barraOcupacion, BorderLayout.SOUTH);
        add(pie, BorderLayout.SOUTH);

        ultimoHtml = "";
    }

    public void actualizar(String actividad, ListaEnlazada<Paquete> paquetes,
                           int tamanio, int capacidad, String resumen) {
        String html = FormatoPaquetes.html(actividad, paquetes);
        if (!html.equals(ultimoHtml)) {
            areaContenido.setText(html);
            areaContenido.setCaretPosition(0);
            ultimoHtml = html;
        }

        etiquetaResumen.setText(resumen == null || resumen.isEmpty() ? " " : resumen);

        int maximo = Math.max(1, capacidad);
        barraOcupacion.setMaximum(maximo);
        barraOcupacion.setValue(Math.min(tamanio, maximo));
        barraOcupacion.setString(tamanio + " / " + capacidad + " paquetes");
    }
}
