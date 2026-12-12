package lab_9.vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.TitledBorder;
import lab_9.estructuras.ListaEnlazada;
import lab_9.hilos.HiloRepartidor;
import lab_9.hilos.Simulacion;
import lab_9.modelo.CentroLogistico;
import lab_9.modelo.Estadisticas;
import lab_9.modelo.Paquete;
import lab_9.modelo.Repartidor;
import lab_9.modelo.Trabajador;

public class VentanaPrincipal extends JFrame {

    private static final int INTERVALO_REFRESCO_MS = 400;

    private final JButton btnIniciar;
    private final JButton btnPausar;
    private final JButton btnReanudar;
    private final JButton btnDetener;
    private final JButton btnReiniciar;
    private final JButton btnEstadisticas;

    private final PanelEtapa panelRecepcion;
    private final PanelEtapa panelAlmacen;
    private final PanelEtapa panelClasificacion;
    private final PanelEtapa panelEmpaquetado;
    private final PanelExpedicion panelExpedicion;
    private final PanelRepartidores panelReparto;

    private final JTextArea areaRegistro;
    private final JTextArea areaEstadisticas;

    private final Timer temporizador;
    private Simulacion simulacion;
    private int ultimaVersionRegistro;

    public VentanaPrincipal() {
        super("Centro Logístico — Simulación de Paquetería");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8));

        btnIniciar = crearBoton("INICIAR");
        btnPausar = crearBoton("PAUSAR");
        btnReanudar = crearBoton("REANUDAR");
        btnDetener = crearBoton("DETENER");
        btnReiniciar = crearBoton("REINICIAR");
        btnEstadisticas = crearBoton("ESTADÍSTICAS");

        panelRecepcion = new PanelEtapa("RECEPCIÓN");
        panelAlmacen = new PanelEtapa("ALMACÉN");
        panelClasificacion = new PanelEtapa("CLASIFICACIÓN");
        panelEmpaquetado = new PanelEtapa("EMPAQUETADO");
        panelExpedicion = new PanelExpedicion();
        panelReparto = new PanelRepartidores(4);

        areaRegistro = crearAreaTexto();
        areaEstadisticas = crearAreaTexto();
        ultimaVersionRegistro = -1;

        add(crearCabecera(), BorderLayout.NORTH);
        add(crearCentro(), BorderLayout.CENTER);
        add(crearRegistro(), BorderLayout.SOUTH);
        add(crearEstadisticas(), BorderLayout.EAST);

        configurarEventos();

        temporizador = new Timer(INTERVALO_REFRESCO_MS, e -> refrescar());
        temporizador.start();

        setSize(1380, 900);
        setMinimumSize(new Dimension(1150, 760));
        setLocationRelativeTo(null);

        actualizarBotones();
        refrescar();
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.PLAIN, 12));
        return boton;
    }

    private JTextArea crearAreaTexto() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Arial", Font.PLAIN, 12));
        return area;
    }

    private TitledBorder crearBordeTitulo(String titulo) {
        TitledBorder borde = BorderFactory.createTitledBorder(titulo);
        borde.setTitleFont(new Font("Arial", Font.BOLD, 12));
        return borde;
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout(0, 6));

        JLabel titulo = new JLabel("CENTRO LOGÍSTICO — SISTEMA DE PAQUETERÍA");
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        cabecera.add(titulo, BorderLayout.NORTH);

        JPanel botones = new JPanel(new GridLayout(1, 6, 8, 0));
        botones.add(btnIniciar);
        botones.add(btnPausar);
        botones.add(btnReanudar);
        botones.add(btnDetener);
        botones.add(btnReiniciar);
        botones.add(btnEstadisticas);
        cabecera.add(botones, BorderLayout.CENTER);

        return cabecera;
    }

    private JPanel crearCentro() {
        JPanel centro = new JPanel(new GridLayout(3, 1, 8, 8));

        JPanel filaSuperior = new JPanel(new GridLayout(1, 3, 8, 8));
        filaSuperior.add(panelRecepcion);
        filaSuperior.add(panelAlmacen);
        filaSuperior.add(panelClasificacion);

        JPanel filaMedia = new JPanel(new GridLayout(1, 2, 8, 8));
        filaMedia.add(panelEmpaquetado);
        filaMedia.add(panelExpedicion);

        centro.add(filaSuperior);
        centro.add(filaMedia);
        centro.add(panelReparto);
        return centro;
    }

    private JPanel crearRegistro() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(crearBordeTitulo("REGISTRO DEL SISTEMA"));

        JScrollPane scroll = new JScrollPane(areaRegistro);
        scroll.setPreferredSize(new Dimension(100, 170));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearEstadisticas() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(crearBordeTitulo("ESTADÍSTICAS"));
        panel.setPreferredSize(new Dimension(260, 100));

        panel.add(new JScrollPane(areaEstadisticas), BorderLayout.CENTER);
        return panel;
    }

    private void configurarEventos() {
        btnIniciar.addActionListener(e -> {
            if (simulacion == null || !simulacion.estaActiva()) {
                iniciarNuevaSimulacion();
            }
        });

        btnPausar.addActionListener(e -> {
            if (simulacion != null) {
                simulacion.pausar();
            }
            actualizarBotones();
            refrescar();
        });

        btnReanudar.addActionListener(e -> {
            if (simulacion != null) {
                simulacion.reanudar();
            }
            actualizarBotones();
            refrescar();
        });

        btnDetener.addActionListener(e -> {
            if (simulacion != null) {
                simulacion.detener();
            }
            actualizarBotones();
            refrescar();
        });

        btnReiniciar.addActionListener(e -> iniciarNuevaSimulacion());

        btnEstadisticas.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                areaEstadisticas.getText(),
                "ESTADÍSTICAS DE LA SIMULACIÓN",
                JOptionPane.INFORMATION_MESSAGE));
    }

    private void iniciarNuevaSimulacion() {
        if (simulacion != null && simulacion.estaActiva()) {
            simulacion.detener();
        }
        simulacion = new Simulacion();
        ultimaVersionRegistro = -1;
        areaRegistro.setText("");
        simulacion.iniciar();
        actualizarBotones();
        refrescar();
    }

    private void actualizarBotones() {
        boolean activa = simulacion != null && simulacion.estaActiva();
        boolean pausada = simulacion != null && simulacion.estaPausada();

        btnIniciar.setEnabled(!activa);
        btnPausar.setEnabled(activa && !pausada);
        btnReanudar.setEnabled(activa && pausada);
        btnDetener.setEnabled(activa);
        btnReiniciar.setEnabled(true);
    }

    private void refrescar() {
        if (simulacion == null) {
            panelRecepcion.actualizar("", null, 0,
                    CentroLogistico.CAPACIDAD_RECEPCION, resumen("Recibidos", 0));
            panelAlmacen.actualizar("", null, 0,
                    CentroLogistico.CAPACIDAD_ALMACEN, resumen("Almacenados", 0));
            panelClasificacion.actualizar("", null, 0,
                    CentroLogistico.CAPACIDAD_CLASIFICACION, resumen("Clasificados", 0));
            panelEmpaquetado.actualizar("", null, 0,
                    CentroLogistico.CAPACIDAD_EMPAQUETADO, resumen("Empaquetados", 0));
            panelExpedicion.actualizar(null, 0,
                    CentroLogistico.CAPACIDAD_EXPEDICION, resumen("Expedidos", 0));
            areaEstadisticas.setText("Sin simulación.\nPulsa INICIAR para comenzar.");
            actualizarBotones();
            return;
        }

        CentroLogistico centro = simulacion.getCentro();
        Estadisticas estadisticas = centro.getEstadisticas();

        panelRecepcion.actualizar(
                textoUltimo("Último recibido", estadisticas.getUltimoRecibido()),
                centro.getRecepcion().instantanea(),
                centro.getRecepcion().tamanio(), centro.getRecepcion().getCapacidad(),
                resumen("Recibidos", estadisticas.getGenerados()));

        panelAlmacen.actualizar(
                actividadAlmacen(estadisticas),
                centro.getAlmacen().instantanea(),
                centro.getAlmacen().tamanio(), centro.getAlmacen().getCapacidad(),
                resumen("Almacenados", estadisticas.getAlmacenados()));

        panelClasificacion.actualizar(
                formatearTrabajadores(simulacion.getClasificadores()),
                centro.getClasificacion().instantanea(),
                centro.getClasificacion().tamanio(), centro.getClasificacion().getCapacidad(),
                resumen("Clasificados", estadisticas.getClasificados()));

        panelEmpaquetado.actualizar(
                formatearTrabajadores(simulacion.getEmpaquetadores()),
                centro.getEmpaquetado().instantanea(),
                centro.getEmpaquetado().tamanio(), centro.getEmpaquetado().getCapacidad(),
                resumen("Empaquetados", estadisticas.getEmpaquetados()));

        panelExpedicion.actualizar(
                centro.getExpedicion().instantanea(),
                centro.getExpedicion().tamanio(), centro.getExpedicion().getCapacidad(),
                resumen("Expedidos", estadisticas.getExpedidos()));

        panelReparto.actualizar(simulacion.getRepartidores());

        int version = centro.getRegistro().getVersion();
        if (version != ultimaVersionRegistro) {
            areaRegistro.setText(centro.getRegistro().obtenerTexto());
            areaRegistro.setCaretPosition(areaRegistro.getDocument().getLength());
            ultimaVersionRegistro = version;
        }

        areaEstadisticas.setText(construirEstadisticas(simulacion));
        actualizarBotones();
    }

    private String actividadAlmacen(Estadisticas estadisticas) {
        Paquete actual = simulacion.getAlmacen().getPaqueteActual();
        String trabajando = actual == null ? "esperando" : actual.getCodigo();
        return "Operario → " + trabajando
                + "   ·   Último almacenado: " + estadisticas.getUltimoAlmacenado();
    }

    private String textoUltimo(String etiqueta, String codigo) {
        if (codigo == null || codigo.equals("—")) {
            return etiqueta + ": esperando primer paquete…";
        }
        return etiqueta + ": " + codigo;
    }

    private String resumen(String etiqueta, int valor) {
        return etiqueta + ": " + valor;
    }

    private String formatearTrabajadores(ListaEnlazada<? extends Trabajador> lista) {
        StringBuilder sb = new StringBuilder();
        for (Trabajador trabajador : lista) {
            Paquete actual = trabajador.getPaqueteActual();
            sb.append(trabajador.getNombre()).append(" → ");
            if (actual == null) {
                sb.append("esperando");
            } else {
                sb.append(actual.getCodigo())
                        .append(" (").append(actual.getEstado()).append(')');
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    private String construirEstadisticas(Simulacion simulacionActual) {
        CentroLogistico centro = simulacionActual.getCentro();
        Estadisticas estadisticas = centro.getEstadisticas();

        StringBuilder sb = new StringBuilder();
        sb.append("Estado: ").append(estadoTexto(simulacionActual)).append("\n\n");
        sb.append("Generados:    ").append(estadisticas.getGenerados()).append('\n');
        sb.append("Entregados:   ").append(estadisticas.getEntregados()).append('\n');
        sb.append("Devueltos:    ").append(estadisticas.getDevueltos()).append('\n');
        sb.append("Pendientes:   ").append(estadisticas.getPendientes()).append('\n');
        sb.append("En listas:    ").append(centro.totalEnListas()).append('\n');
        sb.append('\n');
        sb.append(String.format("Tiempo promedio: %.1f s%n",
                estadisticas.getTiempoPromedioSegundos()));
        sb.append('\n');
        sb.append("Flujo:\n");
        sb.append("  Almacenados:  ").append(estadisticas.getAlmacenados()).append('\n');
        sb.append("  Clasificados: ").append(estadisticas.getClasificados()).append('\n');
        sb.append("  Empaquetados: ").append(estadisticas.getEmpaquetados()).append('\n');
        sb.append("  Expedidos:    ").append(estadisticas.getExpedidos()).append('\n');
        sb.append('\n');
        sb.append("Repartidores:\n");

        for (HiloRepartidor hilo : simulacionActual.getRepartidores()) {
            Repartidor repartidor = hilo.getRepartidor();
            sb.append(String.format("  %-13s %3d%n",
                    repartidor.getNombre(),
                    repartidor.getPaquetesEntregados()));
        }
        return sb.toString();
    }

    private String estadoTexto(Simulacion simulacionActual) {
        if (!simulacionActual.estaActiva()) {
            return "DETENIDA";
        }
        if (simulacionActual.estaPausada()) {
            return "PAUSADA";
        }
        return "EN MARCHA";
    }
}
