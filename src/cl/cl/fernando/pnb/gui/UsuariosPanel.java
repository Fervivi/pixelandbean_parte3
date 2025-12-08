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

    private JTextField idField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField nombreField;
    private JTextField emailField;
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

        // -------- TOP: formulario --------
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Datos del usuario"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        idField = new JTextField();
        idField.setEditable(false);
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        nombreField = new JTextField();
        emailField = new JTextField();
        rolCombo = new JComboBox<>(new String[]{"ADMIN", "OPERADOR"});
        activoCheck = new JCheckBox("Activo", true);

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(idField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Nombre completo:"), gbc);
        gbc.gridx = 1;
        formPanel.add(nombreField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Rol:"), gbc);
        gbc.gridx = 1;
        formPanel.add(rolCombo, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Estado:"), gbc);
        gbc.gridx = 1;
        formPanel.add(activoCheck, gbc);

        add(formPanel, BorderLayout.NORTH);

        // -------- CENTER: tabla --------
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Username", "Nombre", "Email", "Rol", "Activo"}, 0
        ) {
            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return switch (columnIndex) {
                    case 0 -> Integer.class;
                    case 5 -> Boolean.class;
                    default -> String.class;
                };
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarUsuarioSeleccionado();
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // -------- SOUTH: botones --------
        JPanel botonesPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton nuevoBtn = new JButton("Nuevo");
        nuevoBtn.addActionListener(e -> limpiarFormulario());
        botonesPanel.add(nuevoBtn);

        JButton guardarBtn = new JButton("Guardar");
        guardarBtn.addActionListener(e -> guardarUsuario());
        botonesPanel.add(guardarBtn);

        JButton eliminarBtn = new JButton("Eliminar");
        eliminarBtn.addActionListener(e -> eliminarUsuario());
        botonesPanel.add(eliminarBtn);

        add(botonesPanel, BorderLayout.SOUTH);
    }

    private void cargarUsuarios() {
        tableModel.setRowCount(0);
        List<Usuario> usuarios = usuarioService.obtenerTodos();
        for (Usuario u : usuarios) {
            tableModel.addRow(new Object[]{
                    u.getId(),
                    u.getUsername(),
                    u.getNombreCompleto(),
                    u.getEmail(),
                    u.getRol(),
                    u.isActivo()
            });
        }
    }

    private void cargarUsuarioSeleccionado() {
        int row = table.getSelectedRow();
        if (row == -1) {
            return;
        }

        int id = (Integer) tableModel.getValueAt(row, 0);
        String username = (String) tableModel.getValueAt(row, 1);
        String nombre = (String) tableModel.getValueAt(row, 2);
        String email = (String) tableModel.getValueAt(row, 3);
        String rol = (String) tableModel.getValueAt(row, 4);
        Boolean activo = (Boolean) tableModel.getValueAt(row, 5);

        idField.setText(String.valueOf(id));
        usernameField.setText(username);
        // Por seguridad no mostramos el password real, se puede dejar vacío
        passwordField.setText("");
        nombreField.setText(nombre);
        emailField.setText(email);
        rolCombo.setSelectedItem(rol);
        activoCheck.setSelected(activo != null && activo);
    }

    private void guardarUsuario() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String nombre = nombreField.getText().trim();
        String email = emailField.getText().trim();
        String rol = (String) rolCombo.getSelectedItem();
        boolean activo = activoCheck.isSelected();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "El username es obligatorio.",
                    "Usuarios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Si es nuevo usuario y no se ingresa password
        if (idField.getText().isBlank() && password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "La password es obligatoria para usuarios nuevos.",
                    "Usuarios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = 0;
        if (!idField.getText().isBlank()) {
            try {
                id = Integer.parseInt(idField.getText());
            } catch (NumberFormatException ignored) {
            }
        }

        // Si es actualización y password viene vacío, podrías conservar la anterior.
        // Para simplificar, por ahora requerimos password siempre:
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "La password no puede estar vacía al guardar.",
                    "Usuarios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Usuario u = new Usuario(id, username, password, nombre, email, rol, activo);

        try {
            usuarioService.guardar(u);
            JOptionPane.showMessageDialog(this,
                    "Usuario guardado correctamente.",
                    "Usuarios", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarUsuarios();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error al guardar el usuario:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarUsuario() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un usuario de la tabla.",
                    "Usuarios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (Integer) tableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Seguro que desea eliminar el usuario ID " + id + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            usuarioService.eliminar(id);
            JOptionPane.showMessageDialog(this,
                    "Usuario eliminado.",
                    "Usuarios", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarUsuarios();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error al eliminar el usuario:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarFormulario() {
        idField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        nombreField.setText("");
        emailField.setText("");
        rolCombo.setSelectedIndex(0);
        activoCheck.setSelected(true);
        table.clearSelection();
    }
}
