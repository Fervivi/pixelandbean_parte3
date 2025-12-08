package cl.fernando.pnb.gui;

import cl.fernando.pnb.model.Usuario;
import cl.fernando.pnb.service.UsuarioService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;

public class LoginFrame extends JFrame {

    private final UsuarioService usuarioService;
    private final MainFrame mainFrame;

    private JTextField userField;
    private JPasswordField passwordField;
    private JButton loginButton;

    // --- Colores estilo oscuro (los mismos que veníamos usando) ---
    private final Color COLOR_BG_MAIN        = new Color(20, 20, 30);
    private final Color COLOR_CARD           = new Color(35, 35, 50);
    private final Color COLOR_TEXT_FIELD_BG  = new Color(50, 50, 65);
    private final Color COLOR_BLUE_PRIMARY   = new Color(59, 130, 246);
    private final Color COLOR_TEXT_LIGHT     = new Color(200, 200, 200);
    private final Color COLOR_BORDER_CARD    = new Color(70, 70, 90);

    public LoginFrame(UsuarioService usuarioService, MainFrame mainFrame) {
        this.usuarioService = usuarioService;
        this.mainFrame = mainFrame;

        setTitle("Pixel & Bean - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(COLOR_BG_MAIN);
        setLayout(new GridBagLayout());

        JPanel loginCardPanel = crearLoginCardPanel();
        add(loginCardPanel);

        pack();
        setLocationRelativeTo(null);

        configurarListeners();
    }

    private JPanel crearLoginCardPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(COLOR_CARD);
        panel.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER_CARD, 1, true),
                new EmptyBorder(40, 40, 40, 40)
        ));
        panel.setPreferredSize(new Dimension(360, 420));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Título
        JLabel titleLabel = new JLabel("Pixel & Bean", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        panel.add(titleLabel, gbc);

        // Subtítulo
        JLabel subtitleLabel = new JLabel("INICIAR SESIÓN", SwingConstants.CENTER);
        subtitleLabel.setForeground(COLOR_TEXT_LIGHT);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridy = 1;
        panel.add(subtitleLabel, gbc);

        // Etiqueta usuario
        JLabel userLabel = new JLabel("Usuario");
        userLabel.setForeground(COLOR_TEXT_LIGHT);
        userLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        gbc.gridy = 2;
        panel.add(userLabel, gbc);

        // Campo usuario
        userField = new JTextField();
        estilizarTextField(userField);
        gbc.gridy = 3;
        panel.add(userField, gbc);

        // Etiqueta contraseña
        JLabel passwordLabel = new JLabel("Contraseña");
        passwordLabel.setForeground(COLOR_TEXT_LIGHT);
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        gbc.gridy = 4;
        panel.add(passwordLabel, gbc);

        // Campo contraseña
        passwordField = new JPasswordField();
        estilizarTextField(passwordField);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 16, 0);
        panel.add(passwordField, gbc);

        // Botón login
        loginButton = new JButton("INICIAR SESIÓN");
        loginButton.setFont(new Font("Arial", Font.BOLD, 15));
        loginButton.setForeground(Color.WHITE);
        loginButton.setBackground(COLOR_BLUE_PRIMARY);
        loginButton.setFocusPainted(false);
        loginButton.setBorder(new EmptyBorder(12, 0, 12, 0));
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridy = 6;
        gbc.insets = new Insets(12, 0, 18, 0);
        panel.add(loginButton, gbc);

        // Botón salir app
        JButton exitButton = new JButton("Salir de la aplicación");
        exitButton.setFont(new Font("Arial", Font.PLAIN, 12));
        exitButton.setForeground(COLOR_TEXT_LIGHT);
        exitButton.setBackground(COLOR_CARD);
        exitButton.setBorderPainted(false);
        exitButton.setFocusPainted(false);
        exitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(exitButton, gbc);

        exitButton.addActionListener(e -> System.exit(0));

        return panel;
    }

    private void estilizarTextField(JTextField field) {
        field.setBackground(COLOR_TEXT_FIELD_BG);
        field.setForeground(COLOR_TEXT_LIGHT);
        field.setCaretColor(Color.WHITE);
        field.setBorder(new EmptyBorder(8, 8, 8, 8));
        field.setFont(new Font("Arial", Font.PLAIN, 13));
    }

    private void configurarListeners() {
        // Click botón login
        loginButton.addActionListener(e -> intentarLogin());

        // Enter en contraseña también hace login
        passwordField.addActionListener(e -> intentarLogin());
    }

    private void intentarLogin() {
        String user = userField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Debe ingresar usuario y contraseña.",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            Optional<Usuario> maybeUsuario = usuarioService.buscarPorUsername(user);

            if (maybeUsuario.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "El usuario no existe.",
                        "Login",
                        JOptionPane.ERROR_MESSAGE
                );
                passwordField.setText("");
                return;
            }

            Usuario u = maybeUsuario.get();

            if (!u.isActivo()) {
                JOptionPane.showMessageDialog(
                        this,
                        "El usuario está inactivo o bloqueado.",
                        "Login",
                        JOptionPane.ERROR_MESSAGE
                );
                passwordField.setText("");
                return;
            }

            String storedPassword = u.getPassword();
            boolean ok = verificarPassword(pass, storedPassword);

            if (!ok) {
                JOptionPane.showMessageDialog(
                        this,
                        "Contraseña incorrecta.",
                        "Login",
                        JOptionPane.ERROR_MESSAGE
                );
                passwordField.setText("");
                return;
            }

            // Login correcto
            JOptionPane.showMessageDialog(
                    this,
                    "Bienvenido " + u.getNombreCompleto() + " (" + u.getRol() + ")",
                    "Login correcto",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Informamos al MainFrame quién es el usuario logueado
            mainFrame.setUsuarioActual(u);
            mainFrame.setLocationRelativeTo(null);
            mainFrame.setVisible(true);
            dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error al intentar iniciar sesión:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================== SOPORTE HASH / TEXTO PLANO ==================

    private boolean verificarPassword(String plain, String stored) {
        if (stored == null) return false;

        // Si parece un hash SHA-256 (64 caracteres hex), comparamos hasheando la entrada
        if (esSha256(stored)) {
            String hashedInput = hashSha256(plain);
            return stored.equalsIgnoreCase(hashedInput);
        }

        // Si no, asumimos que está en texto plano
        return stored.equals(plain);
    }

    private boolean esSha256(String value) {
        return value != null && value.length() == 64 && value.matches("[0-9a-fA-F]{64}");
    }

    private String hashSha256(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plain.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // No debería ocurrir en Java estándar
            throw new RuntimeException("SHA-256 no disponible", e);
        }
    }
}
