package lab_9.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.border.TitledBorder;
import lab_9.estructuras.ListaEnlazada;
import lab_9.modelo.Paquete;
import lab_9.modelo.Ruta;

public class PanelExpedicion extends JPanel {

    private final JTextPane[] areas;
    private final JProgressBar barraOcupacion;
    private final JLabel etiquetaResumen;
    private final Ruta[] rutas;

    public PanelExpedicion() {
        setLayout(new BorderLayout(4, 4));

        TitledBorder borde = BorderFactory.createTitledBorder("EXPEDICIÓN");
        borde.setTitleFont(new Font("Arial", Font.BOLD, 12));
        setBorder(borde);

        rutas = Ruta.todas();
        areas = new JTextPane[rutas.length];

        JPanel columnas = new JPanel(new GridLayout(1, rutas.length, 4, 4));
        for (int i = 0; i < rutas.length; i++) {
            areas[i] = new JTextPane();
            areas[i].setContentType("text/html");
            areas[i].setEditable(false);
            areas[i].setFont(new Font("Arial", Font.PLAIN, 12));
            areas[i].setBackground(Color.WHITE);

            TitledBorder bordeRuta =
                    BorderFactory.createTitledBorder(rutas[i].getNombre());
            bordeRuta.setTitleFont(new Font("Arial", Font.BOLD, 11));

            JScrollPane scroll = new JScrollPane(areas[i]);
            scroll.setBorder(bordeRuta);
            columnas.add(scroll);
        }
        add(columnas, BorderLayout.CENTER);

        etiquetaResumen = new JLabel(" ");
        etiquetaResumen.setFont(new Font("Arial", Font.PLAIN, 11));

        barraOcupacion = new JProgressBar(0, 1);
        barraOcupacion.setStringPainted(true);
        barraOcupacion.setFont(new Font("Arial", Font.PLAIN, 11));

        JPanel pie = new JPanel(new BorderLayout());
        pie.add(etiquetaResumen, BorderLayout.NORTH);
        pie.add(barraOcupacion, BorderLayout.SOUTH);
        add(pie, BorderLayout.SOUTH);
    }

    public void actualizar(ListaEnlazada<Paquete> paquetes, int tamanio,
                           int capacidad, String resumen) {
        for (int i = 0; i < rutas.length; i++) {
            ListaEnlazada<Paquete> filtrados = new ListaEnlazada<>();
            if (paquetes != null) {
                for (Paquete paquete : paquetes) {
                    if (rutas[i].getCodigo().equals(paquete.getRuta())) {
                        filtrados.agregar(paquete);
                    }
                }
            }
            areas[i].setText(FormatoPaquetes.html(null, filtrados));
            areas[i].setCaretPosition(0);
        }

        etiquetaResumen.setText(resumen == null || resumen.isEmpty() ? " " : resumen);

        int maximo = Math.max(1, capacidad);
        barraOcupacion.setMaximum(maximo);
        barraOcupacion.setValue(Math.min(tamanio, maximo));
        barraOcupacion.setString(tamanio + " / " + capacidad + " paquetes");
    }
}
