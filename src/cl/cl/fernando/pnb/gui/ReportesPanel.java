package cl.fernando.pnb.gui;

import cl.fernando.pnb.model.Venta;
import cl.fernando.pnb.service.VentaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class ReportesPanel extends JPanel {

    private final VentaService ventaService;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;

    public ReportesPanel(VentaService ventaService) {
        this.ventaService = ventaService;
        initUI();
        cargarDatos();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(new Color(51, 51, 51));

        // Filtros (placeholder)
        JPanel filtrosPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtrosPanel.setBackground(new Color(51, 51, 51));
        filtrosPanel.setBorder(BorderFactory.createTitledBorder("Filtros"));

        filtrosPanel.add(new JLabel("Rango de fechas (demo):"));
        filtrosPanel.add(new JLabel("Todos los registros"));
        add(filtrosPanel, BorderLayout.NORTH);

        // Tabla
        String[] cols = {"ID Venta", "Fecha", "Total"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Historial de ventas"));
        add(scroll, BorderLayout.CENTER);

        // Totales
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(new Color(51, 51, 51));
        totalLabel = new JLabel("Total general: $0");
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 14f));
        totalLabel.setForeground(Color.WHITE);
        bottom.add(totalLabel, BorderLayout.WEST);

        add(bottom, BorderLayout.SOUTH);
    }

    private void cargarDatos() {
        tableModel.setRowCount(0);
        int totalGeneral = 0;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

        for (Venta v : ventaService.obtenerHistorial()) {
            tableModel.addRow(new Object[]{
                    v.getId(),
                    v.getFecha().format(fmt),
                    v.getTotal()
            });
            totalGeneral += v.getTotal();
        }
        totalLabel.setText("Total general: $" + totalGeneral);
    }
}
