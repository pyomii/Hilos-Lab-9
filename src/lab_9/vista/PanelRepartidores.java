package lab_9.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.border.TitledBorder;
import lab_9.estructuras.ListaEnlazada;
import lab_9.hilos.HiloRepartidor;
import lab_9.modelo.EstadoRepartidor;
import lab_9.modelo.Repartidor;

public class PanelRepartidores extends JPanel {

    private final JLabel[] etiquetasDatos;
    private final JLabel[] etiquetasEstado;
    private final JProgressBar[] barrasCarga;
    private final int cantidad;

    public PanelRepartidores(int cantidad) {
        this.cantidad = cantidad;
        setLayout(new GridLayout(1, cantidad, 8, 8));

        TitledBorder borde = BorderFactory.createTitledBorder("REPARTO");
        borde.setTitleFont(new Font("Arial", Font.BOLD, 12));
        setBorder(borde);

        etiquetasDatos = new JLabel[cantidad];
        etiquetasEstado = new JLabel[cantidad];
        barrasCarga = new JProgressBar[cantidad];

        for (int i = 0; i < cantidad; i++) {
            JPanel tarjeta = new JPanel(new BorderLayout(2, 2));
            tarjeta.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(4, 6, 4, 6)));

            etiquetasDatos[i] = new JLabel("<html><b>Repartidor</b></html>");
            etiquetasDatos[i].setFont(new Font("Arial", Font.PLAIN, 11));

            etiquetasEstado[i] = new JLabel("—");
            etiquetasEstado[i].setFont(new Font("Arial", Font.BOLD, 11));

            barrasCarga[i] = new JProgressBar(0, 1);
            barrasCarga[i].setStringPainted(true);
            barrasCarga[i].setFont(new Font("Arial", Font.PLAIN, 10));

            tarjeta.add(etiquetasDatos[i], BorderLayout.NORTH);
            tarjeta.add(barrasCarga[i], BorderLayout.CENTER);
            tarjeta.add(etiquetasEstado[i], BorderLayout.SOUTH);
            add(tarjeta);
        }
    }

    public void actualizar(ListaEnlazada<HiloRepartidor> repartidores) {
        if (repartidores == null) {
            return;
        }

        int i = 0;
        for (HiloRepartidor hilo : repartidores) {
            if (i >= cantidad) {
                break;
            }
            Repartidor repartidor = hilo.getRepartidor();
            boolean lleno = repartidor.estaLleno();

            etiquetasDatos[i].setText("<html><b>" + repartidor.getNombre()
                    + "</b> · " + repartidor.getRuta().getNombre()
                    + "<br>Entregados: " + repartidor.getPaquetesEntregados()
                    + "</html>");

            EstadoRepartidor estado = repartidor.getEstado();
            etiquetasEstado[i].setText(estado.getEtiqueta());
            etiquetasEstado[i].setForeground(colorEstado(estado));

            int capacidad = Math.max(1, repartidor.getCapacidad());
            barrasCarga[i].setMaximum(capacidad);
            barrasCarga[i].setValue(repartidor.getCantidadCarga());
            barrasCarga[i].setString(repartidor.getCantidadCarga()
                    + " / " + repartidor.getCapacidad()
                    + (lleno ? "  [ LLENO ]" : ""));
            i++;
        }

        for (; i < cantidad; i++) {
            etiquetasDatos[i].setText("<html><b>—</b></html>");
            etiquetasEstado[i].setText("—");
            etiquetasEstado[i].setForeground(new Color(90, 90, 90));
            barrasCarga[i].setValue(0);
            barrasCarga[i].setString("0 / 1");
        }
    }

    private Color colorEstado(EstadoRepartidor estado) {
        switch (estado) {
            case EN_RUTA:
                return new Color(40, 130, 60);
            case ENTREGANDO:
                return new Color(30, 90, 180);
            case CARGANDO:
                return new Color(200, 120, 20);
            case REGRESANDO:
                return new Color(130, 70, 160);
            case FUERA_DE_SERVICIO:
                return new Color(190, 50, 50);
            case DISPONIBLE:
            default:
                return new Color(90, 90, 90);
        }
    }
}
