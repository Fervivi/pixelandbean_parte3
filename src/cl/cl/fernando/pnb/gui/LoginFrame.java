package cl.fernando.pnb.gui;

import cl.fernando.pnb.service.UsuarioService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final UsuarioService usuarioService;
    private final MainFrame mainFrame;

    private JTextField userField;
    private JPasswordField passwordField;
    private JButton loginButton;

    // --- Colores estilo oscuro ---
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
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
        titleLabel.setForeground(COLOR_BLUE_PRIMARY);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(titleLabel, gbc);

        // Subtítulo
        JLabel subtitleLabel = new JLabel("Sistema de Gestión", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(COLOR_TEXT_LIGHT);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(subtitleLabel, gbc);

        // Etiqueta usuario
        JLabel userLabel = new JLabel("Usuario");
        userLabel.setForeground(COLOR_TEXT_LIGHT);
        userLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(userLabel, gbc);

        // Campo usuario
        userField = new JTextField();
        estilizarTextField(userField);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        panel.add(userField, gbc);

        // Etiqueta contraseña
        JLabel passwordLabel = new JLabel("Contraseña");
        passwordLabel.setForeground(COLOR_TEXT_LIGHT);
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 4, 0);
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
        loginButton.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passwordField.getPassword());

            if (usuarioService.validarLogin(user, pass)) {
                JOptionPane.showMessageDialog(this,
                        "Bienvenido " + user + "!",
                        "Login correcto",
                        JOptionPane.INFORMATION_MESSAGE);

                mainFrame.setLocationRelativeTo(null);
                mainFrame.setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Usuario o contraseña incorrecta.",
                        "Error de Login",
                        JOptionPane.ERROR_MESSAGE);
            }
            passwordField.setText("");
        });
    }
}
