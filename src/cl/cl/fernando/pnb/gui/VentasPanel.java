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

    private JList<Producto> productosList;
    private DefaultListModel<Producto> productosListModel;

    private JTable carritoTable;
    private DefaultTableModel carritoTableModel;

    private JTextField cantidadField;
    private JLabel totalLabel;

    public VentasPanel(ProductoService productoService, VentaService ventaService) {
        this.productoService = productoService;
        this.ventaService = ventaService;

        initUI();
        cargarProductos();
        actualizarTotal();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Lista de productos
        productosListModel = new DefaultListModel<>();
        productosList = new JList<>(productosListModel);
        productosList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane productosScroll = new JScrollPane(productosList);
        productosScroll.setBorder(BorderFactory.createTitledBorder("Productos disponibles"));

        // Panel de cantidad y botón agregar
        JPanel centroIzq = new JPanel(new BorderLayout(5, 5));
        JPanel agregarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        agregarPanel.add(new JLabel("Cantidad:"));
        cantidadField = new JTextField("1", 5);
        agregarPanel.add(cantidadField);
        JButton agregarBtn = new JButton("Agregar al carrito");
        agregarPanel.add(agregarBtn);

        centroIzq.add(productosScroll, BorderLayout.CENTER);
        centroIzq.add(agregarPanel, BorderLayout.SOUTH);

        // Carrito (tabla)
        String[] cols = {"ID", "Producto", "Cantidad", "Precio unitario", "Subtotal"};
        carritoTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        carritoTable = new JTable(carritoTableModel);
        JScrollPane carritoScroll = new JScrollPane(carritoTable);
        carritoScroll.setBorder(BorderFactory.createTitledBorder("Carrito"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, centroIzq, carritoScroll);
        split.setResizeWeight(0.4);
        add(split, BorderLayout.CENTER);

        // Panel inferior con total y botones
        JPanel bottom = new JPanel(new BorderLayout());

        totalLabel = new JLabel("Total: $0");
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 16f));
        bottom.add(totalLabel, BorderLayout.WEST);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton quitarBtn = new JButton("Quitar seleccionado");
        JButton cancelarBtn = new JButton("Cancelar venta");
        JButton confirmarBtn = new JButton("Confirmar venta");

        botones.add(quitarBtn);
        botones.add(cancelarBtn);
        botones.add(confirmarBtn);

        bottom.add(botones, BorderLayout.EAST);

        add(bottom, BorderLayout.SOUTH);

        // Listeners
        agregarBtn.addActionListener(e -> agregarAlCarrito());
        productosList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    agregarAlCarrito();
                }
            }
        });

        quitarBtn.addActionListener(e -> quitarDelCarrito());
        cancelarBtn.addActionListener(e -> limpiarCarrito());
        confirmarBtn.addActionListener(e -> confirmarVenta());
    }

    private void cargarProductos() {
        productosListModel.clear();
        for (Producto p : productoService.obtenerTodos()) {
            if (p.isActivo()) {
                productosListModel.addElement(p);
            }
        }
    }

    private void agregarAlCarrito() {
        Producto seleccionado = productosList.getSelectedValue();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un producto de la lista.",
                    "Ventas",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(cantidadField.getText().trim());
            if (cantidad <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese una cantidad válida (entero > 0).",
                    "Ventas",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int precioUnitario = seleccionado.getPrecio();
        int subtotal = cantidad * precioUnitario;

        carritoTableModel.addRow(new Object[]{
                seleccionado.getId(),
                seleccionado.getNombre(),
                cantidad,
                precioUnitario,
                subtotal
        });

        actualizarTotal();
    }

    private void quitarDelCarrito() {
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

    private void limpiarCarrito() {
        carritoTableModel.setRowCount(0);
        actualizarTotal();
    }

    private void actualizarTotal() {
        int total = 0;
        for (int i = 0; i < carritoTableModel.getRowCount(); i++) {
            total += (int) carritoTableModel.getValueAt(i, 4);
        }
        totalLabel.setText("Total: $" + total);
    }

    private void confirmarVenta() {
        if (carritoTableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "El carrito está vacío.",
                    "Ventas",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<ItemVenta> items = new ArrayList<>();
        for (int i = 0; i < carritoTableModel.getRowCount(); i++) {
            int id = (int) carritoTableModel.getValueAt(i, 0);
            String nombre = (String) carritoTableModel.getValueAt(i, 1);
            int cantidad = (int) carritoTableModel.getValueAt(i, 2);
            int precioUnitario = (int) carritoTableModel.getValueAt(i, 3);

            // Buscar producto por id (para tener referencia al modelo)
            Producto producto = productoService.buscarPorId(id)
                    .orElse(new Producto(id, nombre, "", "", precioUnitario, true));

            items.add(new ItemVenta(producto, cantidad, precioUnitario));
        }

        Venta venta = ventaService.registrarVenta(items);
        JOptionPane.showMessageDialog(this,
                "Venta registrada. ID: " + venta.getId() +
                        "\nTotal: $" + venta.getTotal(),
                "Venta confirmada",
                JOptionPane.INFORMATION_MESSAGE);

        limpiarCarrito();
    }
}
