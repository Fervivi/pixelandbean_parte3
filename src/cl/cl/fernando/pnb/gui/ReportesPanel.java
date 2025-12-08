package cl.fernando.pnb.gui;

import cl.fernando.pnb.model.Venta;
import cl.fernando.pnb.service.VentaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportesPanel extends JPanel {

    private final VentaService ventaService;

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;

    public ReportesPanel(VentaService ventaService) {
        this.ventaService = ventaService;
        initUI();
        cargarDatos();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Ahora incluimos ESTADO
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

        // Barra inferior
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        bottom.setBackground(new Color(51, 51, 51));

        totalLabel = new JLabel("Total general: $0");
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 14f));
        totalLabel.setForeground(Color.WHITE);
        bottom.add(totalLabel, BorderLayout.WEST);

        // Botón de anulación
        JButton anularBtn = new JButton("Anular venta");
        anularBtn.addActionListener(e -> anularVentaSeleccionada());

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setOpaque(false);
        rightPanel.add(anularBtn);

        bottom.add(rightPanel, BorderLayout.EAST);

        add(bottom, BorderLayout.SOUTH);
    }

    private void cargarDatos() {
        tableModel.setRowCount(0);
        int totalGeneral = 0;

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

        List<Venta> ventas = ventaService.obtenerHistorial();

        for (Venta v : ventas) {
            tableModel.addRow(new Object[]{
                    v.getId(),
                    v.getFechaHora() != null ? v.getFechaHora().format(fmt) : "",
                    v.getTotal(),
                    v.getEstado()
            });
            totalGeneral += v.getTotal();
        }

        totalLabel.setText("Total general: $" + totalGeneral);
    }

    // --- lógica de anulación ---

    private void anularVentaSeleccionada() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione una venta para anular.",
                    "Reportes",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idVenta = (Integer) tableModel.getValueAt(row, 0);
        String estado = (String) tableModel.getValueAt(row, 3);

        if ("ANULADA".equalsIgnoreCase(estado)) {
            JOptionPane.showMessageDialog(this,
                    "La venta seleccionada ya está anulada.",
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

        String motivo = JOptionPane.showInputDialog(this,
                "Motivo de anulación (opcional):",
                "Motivo",
                JOptionPane.QUESTION_MESSAGE);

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

            cargarDatos(); // refrescar tabla

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error al anular la venta:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
