package cl.fernando.pnb.gui;

import cl.fernando.pnb.model.Venta;
import cl.fernando.pnb.service.VentaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ReportesPanel extends JPanel {

    private final VentaService ventaService;

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;

    private JComboBox<String> filtroCombo;
    private JTextField desdeField;
    private JTextField hastaField;

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public ReportesPanel(VentaService ventaService) {
        this.ventaService = ventaService;
        initUI();
        cargarDatos(); // carga inicial (según filtro por defecto)
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(51, 51, 51));


        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(45, 45, 45));
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));


        JPanel filtrosRapidos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtrosRapidos.setOpaque(false);

        JLabel filtroLabel = new JLabel("Filtro rápido:");
        filtroLabel.setForeground(Color.WHITE);
        filtroLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        filtrosRapidos.add(filtroLabel);

        filtroCombo = new JComboBox<>(new String[]{
                "Hoy",
                "Ayer",
                "Últimos 7 días",
                "Todo"
        });
        filtroCombo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        filtrosRapidos.add(filtroCombo);

        JButton btnAplicarFiltroRapido = new JButton("Aplicar");
        btnAplicarFiltroRapido.setFont(new Font("SansSerif", Font.PLAIN, 12));
        filtrosRapidos.add(btnAplicarFiltroRapido);

        topPanel.add(filtrosRapidos, BorderLayout.WEST);

        // ---- Filtro por rango (Desde / Hasta) ----
        JPanel filtrosRango = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filtrosRango.setOpaque(false);

        JLabel desdeLabel = new JLabel("Desde (dd-MM-yyyy):");
        desdeLabel.setForeground(Color.WHITE);
        desdeLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        filtrosRango.add(desdeLabel);

        desdeField = new JTextField(9);
        filtrosRango.add(desdeField);

        JLabel hastaLabel = new JLabel("Hasta (dd-MM-yyyy):");
        hastaLabel.setForeground(Color.WHITE);
        hastaLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        filtrosRango.add(hastaLabel);

        hastaField = new JTextField(9);
        filtrosRango.add(hastaField);

        JButton btnAplicarRango = new JButton("Filtrar rango");
        btnAplicarRango.setFont(new Font("SansSerif", Font.PLAIN, 12));
        filtrosRango.add(btnAplicarRango);

        topPanel.add(filtrosRango, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // ===================== CENTRO: TABLA DE VENTAS =====================
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Fecha / hora", "Total ($)", "Estado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return switch (columnIndex) {
                    case 0, 2 -> Integer.class;
                    default -> String.class;
                };
            }
        };

        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);


        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        bottom.setBackground(new Color(51, 51, 51));

        totalLabel = new JLabel("Total general: $0");
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 14f));
        totalLabel.setForeground(Color.WHITE);
        bottom.add(totalLabel, BorderLayout.WEST);

        JPanel botonesPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botonesPanel.setOpaque(false);

        JButton btnExportarCsv = new JButton("Exportar CSV");
        botonesPanel.add(btnExportarCsv);

        JButton btnAnular = new JButton("Anular venta seleccionada");
        botonesPanel.add(btnAnular);

        bottom.add(botonesPanel, BorderLayout.EAST);

        add(bottom, BorderLayout.SOUTH);

        // ===================== LISTENERS =====================

        // Filtro rápido (Hoy / Ayer / Últimos 7 días / Todo)
        btnAplicarFiltroRapido.addActionListener(e -> cargarDatos());
        filtroCombo.addActionListener(e -> cargarDatos());

        // Filtro por rango de fecha
        btnAplicarRango.addActionListener(e -> aplicarFiltroRango());

        // Anular venta
        btnAnular.addActionListener(e -> anularVentaSeleccionada());

        // Exportar CSV
        btnExportarCsv.addActionListener(e -> exportarCsv());
    }

    // ===================== CARGA Y FILTRO DE DATOS =====================

    private void cargarDatos() {
        // 1) Obtener las ventas según el filtro rápido seleccionado
        String filtro = (String) filtroCombo.getSelectedItem();
        if (filtro == null) filtro = "Hoy";

        List<Venta> ventas;

        LocalDate hoy = LocalDate.now();

        switch (filtro) {
            case "Hoy" -> ventas = ventaService.obtenerVentasDelDia(hoy);
            case "Ayer" -> ventas = ventaService.obtenerVentasDelDia(hoy.minusDays(1));
            case "Últimos 7 días" -> {
                // Obtenemos todo y filtramos por fecha >= hoy - 7 días
                List<Venta> todas = ventaService.obtenerHistorial();
                ventas = filtrarUltimos7Dias(todas, hoy);
            }
            case "Todo" -> ventas = ventaService.obtenerHistorial();
            default -> ventas = ventaService.obtenerHistorial();
        }

        // 2) Mostrar en la tabla y calcular total
        llenarTablaYTotal(ventas);
    }

    private void aplicarFiltroRango() {
        String desdeTexto = desdeField.getText().trim();
        String hastaTexto = hastaField.getText().trim();

        if (desdeTexto.isEmpty() || hastaTexto.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Debe ingresar ambas fechas (Desde y Hasta) en formato dd-MM-yyyy.",
                    "Filtro por rango",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate desde;
        LocalDate hasta;

        try {
            desde = LocalDate.parse(desdeTexto, DATE_FORMATTER);
            hasta = LocalDate.parse(hastaTexto, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Formato de fecha incorrecto. Use dd-MM-yyyy, por ejemplo 01-12-2025.",
                    "Filtro por rango",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (hasta.isBefore(desde)) {
            JOptionPane.showMessageDialog(this,
                    "La fecha 'Hasta' no puede ser anterior a 'Desde'.",
                    "Filtro por rango",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Obtenemos todas las ventas y filtramos por rango [desde, hasta]
        List<Venta> todas = ventaService.obtenerHistorial();
        List<Venta> filtradas = new ArrayList<>();

        for (Venta v : todas) {
            LocalDateTime fh = v.getFechaHora();
            if (fh == null) continue;
            LocalDate fecha = fh.toLocalDate();
            if (!fecha.isBefore(desde) && !fecha.isAfter(hasta)) {
                filtradas.add(v);
            }
        }

        llenarTablaYTotal(filtradas);
    }

    private List<Venta> filtrarUltimos7Dias(List<Venta> todas, LocalDate hoy) {
        List<Venta> filtradas = new ArrayList<>();
        LocalDate limite = hoy.minusDays(7);

        for (Venta v : todas) {
            LocalDateTime fh = v.getFechaHora();
            if (fh == null) continue;

            LocalDate fecha = fh.toLocalDate();
            // fecha >= limite && fecha <= hoy
            if (!fecha.isBefore(limite) && !fecha.isAfter(hoy)) {
                filtradas.add(v);
            }
        }
        return filtradas;
    }

    private void llenarTablaYTotal(List<Venta> ventas) {
        tableModel.setRowCount(0);
        int totalGeneral = 0;

        for (Venta v : ventas) {
            tableModel.addRow(new Object[]{
                    v.getId(),
                    v.getFechaHora() != null ? v.getFechaHora().format(DATE_TIME_FORMATTER) : "",
                    v.getTotal(),
                    v.getEstado()
            });
            totalGeneral += v.getTotal();
        }

        totalLabel.setText("Total general: $" + totalGeneral);
    }

    // ===================== LÓGICA DE ANULACIÓN =====================

    private void anularVentaSeleccionada() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Debe seleccionar una venta en la tabla.",
                    "Reportes",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int idVenta = (Integer) table.getValueAt(row, 0);
        String estado = (String) table.getValueAt(row, 3);

        if (!"ACTIVA".equalsIgnoreCase(estado)) {
            JOptionPane.showMessageDialog(this,
                    "Solo puede anular ventas con estado ACTIVA.",
                    "Reportes",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Seguro que desea anular la venta ID " + idVenta + "?",
                "Confirmar anulación",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String motivo = JOptionPane.showInputDialog(
                this,
                "Motivo de anulación (opcional):",
                "Motivo",
                JOptionPane.QUESTION_MESSAGE
        );

        // Si usuario presiona Cancelar en el input, no hacemos nada
        if (motivo == null) {
            return;
        }

        try {
            ventaService.anularVenta(idVenta, motivo);
            JOptionPane.showMessageDialog(this,
                    "Venta ID " + idVenta + " anulada correctamente.",
                    "Anulación",
                    JOptionPane.INFORMATION_MESSAGE);

            // Refrescar con el filtro rápido actual
            cargarDatos();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error al anular la venta:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===================== EXPORTAR CSV =====================

    private void exportarCsv() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "No hay datos para exportar.",
                    "Exportar CSV",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar reporte como CSV");
        chooser.setSelectedFile(new File("reporte_ventas.csv"));

        int opcion = chooser.showSaveDialog(this);
        if (opcion != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = chooser.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".csv")) {
            archivo = new File(archivo.getAbsolutePath() + ".csv");
        }

        try (FileWriter writer = new FileWriter(archivo)) {

            // Encabezados
            writer.write("ID;FechaHora;Total;Estado\n");

            // Filas de la tabla
            int rowCount = tableModel.getRowCount();
            for (int i = 0; i < rowCount; i++) {
                Object id = tableModel.getValueAt(i, 0);
                Object fecha = tableModel.getValueAt(i, 1);
                Object total = tableModel.getValueAt(i, 2);
                Object estado = tableModel.getValueAt(i, 3);

                writer.write(id + ";" + fecha + ";" + total + ";" + estado + "\n");
            }

            writer.flush();

            JOptionPane.showMessageDialog(this,
                    "Reporte exportado correctamente a:\n" + archivo.getAbsolutePath(),
                    "Exportar CSV",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error al exportar el archivo:\n" + e.getMessage(),
                    "Exportar CSV",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
