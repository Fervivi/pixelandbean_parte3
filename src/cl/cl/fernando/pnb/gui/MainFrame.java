package cl.fernando.pnb.gui;

import cl.fernando.pnb.service.ProductoService;
import cl.fernando.pnb.service.UsuarioService;
import cl.fernando.pnb.service.VentaService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {

    private JPanel contentPanel;
    private JLabel statusLabel;

    private final UsuarioService usuarioService;
    private final ProductoService productoService;
    private final VentaService ventaService;

    // --- Estilos Comunes ---
    private final Color BACKGROUND_COLOR = new Color(51, 51, 51);
    private final Color TEXT_COLOR = Color.LIGHT_GRAY;

    public MainFrame(UsuarioService usuarioService,
                     ProductoService productoService,
                     VentaService ventaService) {

        this.usuarioService = usuarioService;
        this.productoService = productoService;
        this.ventaService = ventaService;

        setTitle("Pixel & Bean – Sistema de Gestión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1000, 700));

        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND_COLOR);

        JMenuBar menuBar = crearMenuBar();
        setJMenuBar(menuBar);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BACKGROUND_COLOR);
        add(contentPanel, BorderLayout.CENTER);

        add(crearStatusBar(), BorderLayout.SOUTH);

        mostrarPanelInicial();
    }

    // --- Menú ---

    private JMenuBar crearMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(60, 60, 60));

        // Archivo
        JMenu fileMenu = crearMenu("Archivo", menuBar);
        crearMenuItem("Cerrar sesión", fileMenu, this::handleLogout);
        crearMenuItem("Salir", fileMenu, this::handleExit);

        // Gestión (Usuarios / Productos)
        JMenu gestionMenu = crearMenu("Gestión", menuBar);
        crearMenuItem("Usuarios*", gestionMenu,
                e -> mostrarPanel(new UsuariosPanel(usuarioService),
                        "Gestión de Usuarios"));
        crearMenuItem("Productos", gestionMenu,
                e -> mostrarPanel(new ProductosPanel(productoService),
                        "Gestión de Productos"));

        // Ventas (solo ventas)
        JMenu ventasMenu = crearMenu("Ventas", menuBar);
        crearMenuItem("Gestión de ventas", ventasMenu,
                e -> mostrarPanel(new VentasPanel(productoService, ventaService),
                        "Registro de Ventas"));

        // Reportes (solo reportes)
        JMenu reportesMenu = crearMenu("Reportes", menuBar);
        crearMenuItem("Reportes de ventas", reportesMenu,
                e -> mostrarPanel(new ReportesPanel(ventaService),
                        "Reportes y totales"));

        // Eventos (solo eventos)
        JMenu eventosMenu = crearMenu("Eventos", menuBar);
        crearMenuItem("Eventos", eventosMenu,
                e -> mostrarPanel(new EventosPanel(),
                        "Eventos y panel informativo"));

        // Ayuda
        JMenu helpMenu = crearMenu("Ayuda", menuBar);
        crearMenuItem("Acerca de...", helpMenu, this::handleAbout);

        return menuBar;
    }

    private JMenu crearMenu(String name, JMenuBar menuBar) {
        JMenu menu = new JMenu(name);
        menu.setForeground(TEXT_COLOR);
        menu.setFont(new Font("SansSerif", Font.BOLD, 14));
        menuBar.add(menu);
        return menu;
    }

    private JMenuItem crearMenuItem(String name, JMenu parentMenu, ActionListener action) {
        JMenuItem item = new JMenuItem(name);
        item.setBackground(new Color(75, 75, 75));
        item.setForeground(TEXT_COLOR);
        item.setFont(new Font("SansSerif", Font.PLAIN, 12));
        if (action != null) {
            item.addActionListener(action);
        } else {
            item.addActionListener(e -> JOptionPane.showMessageDialog(this,
                    "Funcionalidad de '" + name + "' no implementada.",
                    "Información", JOptionPane.INFORMATION_MESSAGE));
        }
        parentMenu.add(item);
        return item;
    }

    // --- Status bar ---

    private JPanel crearStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(45, 45, 45));
        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        statusLabel = new JLabel(" Listo");
        statusLabel.setForeground(TEXT_COLOR);
        statusBar.add(statusLabel, BorderLayout.WEST);

        return statusBar;
    }

    private void mostrarPanelInicial() {
        JLabel welcomeLabel = new JLabel(
                "Bienvenido a Pixel & Bean - Seleccione una opción del menú",
                SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        welcomeLabel.setForeground(TEXT_COLOR);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND_COLOR);
        panel.add(welcomeLabel, BorderLayout.CENTER);

        mostrarPanel(panel, "Pantalla inicial");
    }

    private void mostrarPanel(JPanel panel, String statusText) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        statusLabel.setText(" " + statusText);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // --- Acciones menú ---

    private void handleLogout(ActionEvent e) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de cerrar sesión?",
                "Cerrar sesión",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            setVisible(false);
            LoginFrame login = new LoginFrame(usuarioService, this);
            login.setVisible(true);
        }
    }

    private void handleExit(ActionEvent e) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de salir de la aplicación?",
                "Salir",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    private void handleAbout(ActionEvent e) {
        JOptionPane.showMessageDialog(this,
                "Pixel & Bean - Sistema de Gestión v1.0\nDesarrollado por Fernando.",
                "Acerca de...", JOptionPane.INFORMATION_MESSAGE);
    }
}
