package cl.fernando.pnb.gui;

import cl.fernando.pnb.model.Usuario;
import cl.fernando.pnb.service.UsuarioService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UsuariosPanel extends JPanel {

    private final UsuarioService usuarioService;

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField nombreField;
    private JComboBox<String> rolCombo;
    private JCheckBox activoCheck;

    public UsuariosPanel(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
        initUI();
        cargarUsuarios();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Tabla
        String[] cols = {"Usuario", "Nombre completo", "Rol", "Activo"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scroll = new JScrollPane(table);

        // Formulario
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Detalle de usuario"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        usernameField = new JTextField();
        passwordField = new JPasswordField();
        nombreField = new JTextField();
        rolCombo = new JComboBox<>(new String[]{"Administrador", "Cajero", "Barista", "Otro"});
        activoCheck = new JCheckBox("Activo", true);

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Usuario:"), gbc);
        gbc.gridx = 1;
        form.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1;
        form.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        form.add(new JLabel("Nombre completo:"), gbc);
        gbc.gridx = 1;
        form.add(nombreField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        form.add(new JLabel("Rol:"), gbc);
        gbc.gridx = 1;
        form.add(rolCombo, gbc);

        gbc.gridx = 1; gbc.gridy = 4;
        form.add(activoCheck, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton guardarBtn = new JButton("Guardar");
        JButton limpiarBtn = new JButton("Limpiar");
        buttons.add(guardarBtn);
        buttons.add(limpiarBtn);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        form.add(buttons, gbc);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scroll, form);
        split.setResizeWeight(0.6);
        add(split, BorderLayout.CENTER);

        // Listeners
        guardarBtn.addActionListener(e -> guardarUsuario());
        limpiarBtn.addActionListener(e -> limpiarFormulario());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarUsuarioSeleccionado();
            }
        });
    }

    private void cargarUsuarios() {
        tableModel.setRowCount(0);
        List<Usuario> usuarios = usuarioService.obtenerTodos();
        for (Usuario u : usuarios) {
            tableModel.addRow(new Object[]{
                    u.getUsername(),
                    u.getNombreCompleto(),
                    u.getRol(),
                    u.isActivo() ? "Sí" : "No"
            });
        }
    }

    private void cargarUsuarioSeleccionado() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        String username = (String) tableModel.getValueAt(row, 0);
        usuarioService.buscarPorUsername(username).ifPresent(u -> {
            usernameField.setText(u.getUsername());
            passwordField.setText(u.getPassword());
            nombreField.setText(u.getNombreCompleto());
            rolCombo.setSelectedItem(u.getRol());
            activoCheck.setSelected(u.isActivo());
        });
    }

    private void guardarUsuario() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String nombre = nombreField.getText().trim();
        String rol = (String) rolCombo.getSelectedItem();
        boolean activo = activoCheck.isSelected();

        if (username.isBlank() || password.isBlank()) {
            JOptionPane.showMessageDialog(this,
                    "Usuario y contraseña son obligatorios.",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Usuario usuario = new Usuario(username, password, nombre, rol, activo);
        usuarioService.guardar(usuario);
        cargarUsuarios();
        JOptionPane.showMessageDialog(this,
                "Usuario guardado correctamente.",
                "Usuarios",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void limpiarFormulario() {
        usernameField.setText("");
        passwordField.setText("");
        nombreField.setText("");
        rolCombo.setSelectedIndex(0);
        activoCheck.setSelected(true);
        table.clearSelection();
    }
}
