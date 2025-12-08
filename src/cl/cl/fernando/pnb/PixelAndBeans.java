package cl.fernando.pnb;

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

import javax.swing.SwingUtilities;

public class PixelAndBeans {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Config DB (si tu DatabaseConfig registra el driver en el constructor, se ejecuta acá)
            DatabaseConfig dbConfig = new DatabaseConfig();

            // Repositorios JDBC
            UsuarioRepository usuarioRepository = new JdbcUsuarioRepository();
            ProductoRepository productoRepository = new JdbcProductoRepository();
            VentaRepository ventaRepository = new JdbcVentaRepository(dbConfig);

            // Servicios
            UsuarioService usuarioService = new UsuarioService(usuarioRepository);
            ProductoService productoService = new ProductoService(productoRepository);
            VentaService ventaService = new VentaService(ventaRepository);

            // Ventana principal
            MainFrame mainFrame = new MainFrame(usuarioService, productoService, ventaService);

            // Login con el estilo anterior, usando UsuarioService y luego mostrando MainFrame
            LoginFrame loginFrame = new LoginFrame(usuarioService, mainFrame);
            loginFrame.setVisible(true);
        });
    }
}
