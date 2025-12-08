package cl.fernando.pnb;   // <-- cambia esto si tu paquete tiene otro nombre

import javax.swing.SwingUtilities;

import cl.fernando.pnb.db.DatabaseConfig;
import cl.fernando.pnb.gui.LoginFrame;
import cl.fernando.pnb.gui.MainFrame;
import cl.fernando.pnb.repository.ProductoRepository;
import cl.fernando.pnb.repository.UsuarioRepository;
import cl.fernando.pnb.repository.VentaRepository;
import cl.fernando.pnb.repository.jdbc.JdbcProductoRepository;
import cl.fernando.pnb.repository.jdbc.JdbcUsuarioRepository;
import cl.fernando.pnb.repository.jdbc.JdbcVentaRepository;
import cl.fernando.pnb.service.ProductoService;
import cl.fernando.pnb.service.UsuarioService;
import cl.fernando.pnb.service.VentaService;

public class PixelAndBeans {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // --- Config DB (si tu DatabaseConfig es todo estático, esto igual es válido) ---
            DatabaseConfig db = new DatabaseConfig();

            // --- Repositorios JDBC ---
            UsuarioRepository usuarioRepo   = new JdbcUsuarioRepository();      // sin parámetros
            ProductoRepository productoRepo = new JdbcProductoRepository();     // sin parámetros
            VentaRepository ventaRepo       = new JdbcVentaRepository(db);      // requiere DatabaseConfig

            // --- Services ---
            UsuarioService usuarioService     = new UsuarioService(usuarioRepo);
            ProductoService productoService   = new ProductoService(productoRepo);
            VentaService ventaService         = new VentaService(ventaRepo);

            // --- GUI ---
            MainFrame mainFrame   = new MainFrame(usuarioService, productoService, ventaService);
            LoginFrame loginFrame = new LoginFrame(usuarioService, mainFrame);

            loginFrame.setVisible(true);
        });
    }
}
