package cl.fernando.pnb.gui;

import cl.fernando.pnb.model.Producto;
import cl.fernando.pnb.service.ProductoService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductosPanel extends JPanel {

    private final ProductoService productoService;

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField idField;
    private JTextField nombreField;
    private JComboBox<String> categoriaCombo;
    private JComboBox<String> tipoCombo;
    private JTextField precioField;
    private JCheckBox activoCheck;

    private JTextField filtroNombreField;
    private JComboBox<String> filtroCategoriaCombo;

    public ProductosPanel(ProductoService productoService) {
        this.productoService = productoService;
        initUI();
        cargarCategoriasEnFiltros();
        cargarProductos();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Panel de filtros arriba ---
        JPanel filtroPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtroPanel.setBorder(BorderFactory.createTitledBorder("Filtro"));

        filtroPanel.add(new JLabel("Nombre:"));
        filtroNombreField = new JTextField(15);
        filtroPanel.add(filtroNombreField);

        filtroPanel.add(new JLabel("Categoría:"));
        filtroCategoriaCombo = new JComboBox<>();
        filtroPanel.add(filtroCategoriaCombo);

        JButton aplicarFiltroBtn = new JButton("Aplicar filtro");
        filtroPanel.add(aplicarFiltroBtn);

        add(filtroPanel, BorderLayout.NORTH);

        // --- Tabla al centro ---
        String[] cols = {"ID", "Nombre", "Categoría", "Tipo", "Precio", "Activo"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scroll = new JScrollPane(table);

        // --- Formulario a la derecha ---
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Detalle de producto"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        idField = new JTextField();
        idField.setEditable(false);
        nombreField = new JTextField();
        categoriaCombo = new JComboBox<>(new String[]{"Bebestible", "Comida", "Servicio"});
        tipoCombo = new JComboBox<>();
        precioField = new JTextField();
        activoCheck = new JCheckBox("Activo", true);

        actualizarTiposPorCategoria();

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        form.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1;
        form.add(nombreField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        form.add(new JLabel("Categoría:"), gbc);
        gbc.gridx = 1;
        form.add(categoriaCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        form.add(new JLabel("Tipo:"), gbc);
        gbc.gridx = 1;
        form.add(tipoCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        form.add(new JLabel("Precio ($):"), gbc);
        gbc.gridx = 1;
        form.add(precioField, gbc);

        gbc.gridx = 1; gbc.gridy = 5;
        form.add(activoCheck, gbc);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton nuevoBtn = new JButton("Nuevo");
        JButton guardarBtn = new JButton("Guardar");
        JButton eliminarBtn = new JButton("Eliminar");
        JButton cambiarEstadoBtn = new JButton("Cambiar estado");

        botones.add(nuevoBtn);
        botones.add(guardarBtn);
        botones.add(eliminarBtn);
        botones.add(cambiarEstadoBtn);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        form.add(botones, gbc);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scroll, form);
        split.setResizeWeight(0.6);
        add(split, BorderLayout.CENTER);

        // Listeners
        aplicarFiltroBtn.addActionListener(e -> aplicarFiltro());
        categoriaCombo.addActionListener(e -> actualizarTiposPorCategoria());
        nuevoBtn.addActionListener(e -> limpiarFormulario());
        guardarBtn.addActionListener(e -> guardarProducto());
        eliminarBtn.addActionListener(e -> eliminarProducto());
        cambiarEstadoBtn.addActionListener(e -> cambiarEstadoProducto());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarProductoSeleccionado();
            }
        });
    }

    private void cargarCategoriasEnFiltros() {
        filtroCategoriaCombo.removeAllItems();
        filtroCategoriaCombo.addItem("Todos");
        for (String cat : productoService.obtenerCategorias()) {
            filtroCategoriaCombo.addItem(cat);
        }
        filtroCategoriaCombo.setSelectedIndex(0);
    }

    private void actualizarTiposPorCategoria() {
        String categoria = (String) categoriaCombo.getSelectedItem();
        tipoCombo.removeAllItems();
        if ("Bebestible".equalsIgnoreCase(categoria)) {
            tipoCombo.addItem("Café");
            tipoCombo.addItem("Té");
            tipoCombo.addItem("Otro");
        } else if ("Comida".equalsIgnoreCase(categoria)) {
            tipoCombo.addItem("Dulce");
            tipoCombo.addItem("Salado");
            tipoCombo.addItem("Otro");
        } else if ("Servicio".equalsIgnoreCase(categoria)) {
            tipoCombo.addItem("Arcade");
            tipoCombo.addItem("Internet");
            tipoCombo.addItem("Otro");
        }
    }

    private void cargarProductos() {
        tableModel.setRowCount(0);
        List<Producto> productos = productoService.obtenerTodos();
        for (Producto p : productos) {
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getNombre(),
                    p.getCategoria(),
                    p.getTipo(),
                    p.getPrecio(),
                    p.isActivo() ? "Sí" : "No"
            });
        }
    }

    private void aplicarFiltro() {
        String nombre = filtroNombreField.getText().trim();
        String categoria = (String) filtroCategoriaCombo.getSelectedItem();
        List<Producto> resultado = productoService.buscar(nombre, categoria);
        tableModel.setRowCount(0);
        for (Producto p : resultado) {
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getNombre(),
                    p.getCategoria(),
                    p.getTipo(),
                    p.getPrecio(),
                    p.isActivo() ? "Sí" : "No"
            });
        }
    }

    private void cargarProductoSeleccionado() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = (int) tableModel.getValueAt(row, 0);
        productoService.buscarPorId(id).ifPresent(p -> {
            idField.setText(String.valueOf(p.getId()));
            nombreField.setText(p.getNombre());
            categoriaCombo.setSelectedItem(p.getCategoria());
            actualizarTiposPorCategoria();
            tipoCombo.setSelectedItem(p.getTipo());
            precioField.setText(String.valueOf(p.getPrecio()));
            activoCheck.setSelected(p.isActivo());
        });
    }

    private void guardarProducto() {
        String nombre = nombreField.getText().trim();
        String precioTexto = precioField.getText().trim();
        String categoria = (String) categoriaCombo.getSelectedItem();
        String tipo = (String) tipoCombo.getSelectedItem();
        boolean activo = activoCheck.isSelected();

        if (nombre.isBlank() || precioTexto.isBlank()) {
            JOptionPane.showMessageDialog(this,
                    "Nombre y precio son obligatorios.",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int precio;
        try {
            precio = Integer.parseInt(precioTexto);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "El precio debe ser un número entero.",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = 0;
        if (!idField.getText().isBlank()) {
            id = Integer.parseInt(idField.getText());
        }

        Producto p = new Producto(id, nombre, categoria, tipo, precio, activo);
        productoService.guardar(p);
        cargarProductos();
        cargarCategoriasEnFiltros();
        JOptionPane.showMessageDialog(this,
                "Producto guardado correctamente.",
                "Productos",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void eliminarProducto() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un producto para eliminar.",
                    "Productos",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Seguro que desea eliminar este producto?",
                "Eliminar producto",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) tableModel.getValueAt(row, 0);
            productoService.eliminar(id);
            cargarProductos();
            cargarCategoriasEnFiltros();
            limpiarFormulario();
        }
    }

    private void cambiarEstadoProducto() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un producto para cambiar su estado.",
                    "Productos",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        productoService.cambiarEstado(id);
        cargarProductos();
    }

    private void limpiarFormulario() {
        idField.setText("");
        nombreField.setText("");
        categoriaCombo.setSelectedIndex(0);
        actualizarTiposPorCategoria();
        precioField.setText("");
        activoCheck.setSelected(true);
        table.clearSelection();
    }
}
