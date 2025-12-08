package cl.fernando.pnb.gui;

import cl.fernando.pnb.model.ItemVenta;
import cl.fernando.pnb.model.Producto;
import cl.fernando.pnb.model.Venta;
import cl.fernando.pnb.service.ProductoService;
import cl.fernando.pnb.service.VentaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class VentasPanel extends JPanel {

    private final ProductoService productoService;
    private final VentaService ventaService;

    private DefaultListModel<Producto> productosListModel;
    private JList<Producto> productosList;

    private DefaultTableModel carritoTableModel;
    private JTable carritoTable;

    private JSpinner cantidadSpinner;
    private JLabel totalLabel;

    public VentasPanel(ProductoService productoService, VentaService ventaService) {
        this.productoService = productoService;
        this.ventaService = ventaService;

        initUI();
        cargarProductos();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel principal dividido: izquierda productos, derecha carrito
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.4);
        add(splitPane, BorderLayout.CENTER);

        // --------- IZQUIERDA: Productos disponibles ---------
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Productos disponibles"));

        productosListModel = new DefaultListModel<>();
        productosList = new JList<>(productosListModel);
        productosList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane productosScroll = new JScrollPane(productosList);
        leftPanel.add(productosScroll, BorderLayout.CENTER);

        // Parte inferior izquierda: cantidad + botón agregar
        JPanel bottomLeft = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomLeft.add(new JLabel("Cantidad:"));

        cantidadSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        bottomLeft.add(cantidadSpinner);

        JButton agregarBtn = new JButton("Agregar al carrito");
        agregarBtn.addActionListener(e -> agregarAlCarrito());
        bottomLeft.add(agregarBtn);

        leftPanel.add(bottomLeft, BorderLayout.SOUTH);

        splitPane.setLeftComponent(leftPanel);

        // --------- DERECHA: Carrito ---------
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Carrito"));

        carritoTableModel = new DefaultTableModel(
                new Object[]{"ID", "Producto", "Cantidad", "Precio unitario", "Subtotal"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return switch (columnIndex) {
                    case 0, 2, 3, 4 -> Integer.class;
                    default -> String.class;
                };
            }
        };

        carritoTable = new JTable(carritoTableModel);
        JScrollPane carritoScroll = new JScrollPane(carritoTable);
        rightPanel.add(carritoScroll, BorderLayout.CENTER);

        // Parte inferior derecha: botones y total
        JPanel bottomRight = new JPanel(new BorderLayout());

        JPanel botonesPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton quitarBtn = new JButton("Quitar seleccionado");
        quitarBtn.addActionListener(e -> quitarSeleccionado());
        botonesPanel.add(quitarBtn);

        JButton cancelarBtn = new JButton("Cancelar venta");
        cancelarBtn.addActionListener(e -> cancelarVenta());
        botonesPanel.add(cancelarBtn);

        JButton confirmarBtn = new JButton("Confirmar venta");
        confirmarBtn.addActionListener(e -> confirmarVenta());
        botonesPanel.add(confirmarBtn);

        bottomRight.add(botonesPanel, BorderLayout.EAST);

        totalLabel = new JLabel("Total: $0");
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD));
        bottomRight.add(totalLabel, BorderLayout.WEST);

        rightPanel.add(bottomRight, BorderLayout.SOUTH);

        splitPane.setRightComponent(rightPanel);
    }

    // --------- LÓGICA ---------

    private void cargarProductos() {
        productosListModel.clear();
        for (Producto p : productoService.obtenerTodos()) {
            productosListModel.addElement(p);
        }
    }

    private void agregarAlCarrito() {
        Producto seleccionado = productosList.getSelectedValue();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this,
                    "Debe seleccionar un producto.",
                    "Ventas",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int cantidad = (Integer) cantidadSpinner.getValue();
        int precio = seleccionado.getPrecio();
        int subtotal = cantidad * precio;

        carritoTableModel.addRow(new Object[]{
                seleccionado.getId(),
                seleccionado.getNombre(),
                cantidad,
                precio,
                subtotal
        });

        actualizarTotal();
    }

    private void quitarSeleccionado() {
        int row = carritoTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione una fila del carrito para quitar.",
                    "Ventas",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        carritoTableModel.removeRow(row);
        actualizarTotal();
    }

    private void cancelarVenta() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Desea cancelar la venta actual?",
                "Cancelar venta",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            limpiarCarrito();
        }
    }

    private void confirmarVenta() {
        int rowCount = carritoTableModel.getRowCount();
        if (rowCount == 0) {
            JOptionPane.showMessageDialog(this,
                    "No hay productos en el carrito.",
                    "Ventas",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<ItemVenta> items = new ArrayList<>();

        for (int i = 0; i < rowCount; i++) {
            int idProducto     = (Integer) carritoTableModel.getValueAt(i, 0);
            String nombre      = (String)  carritoTableModel.getValueAt(i, 1);
            int cantidad       = (Integer) carritoTableModel.getValueAt(i, 2);
            int precioUnitario = (Integer) carritoTableModel.getValueAt(i, 3);

            // No necesitamos el producto completo, sólo el id (y opcionalmente el nombre)
            Producto p = new Producto();
            p.setId(idProducto);
            p.setNombre(nombre);

            ItemVenta item = new ItemVenta(p, cantidad, precioUnitario);
            items.add(item);
        }

        try {
            Venta venta = ventaService.registrarVenta(items);

            JOptionPane.showMessageDialog(this,
                    "Venta registrada correctamente.\n" +
                            "ID: " + venta.getId() + "\n" +
                            "Total: $" + venta.getTotal(),
                    "Venta confirmada",
                    JOptionPane.INFORMATION_MESSAGE);

            limpiarCarrito();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error al registrar la venta:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarCarrito() {
        carritoTableModel.setRowCount(0);
        actualizarTotal();
    }

    private void actualizarTotal() {
        int rowCount = carritoTableModel.getRowCount();
        int total = 0;
        for (int i = 0; i < rowCount; i++) {
            total += (Integer) carritoTableModel.getValueAt(i, 4); // subtotal
        }
        totalLabel.setText("Total: $" + total);
    }
}
