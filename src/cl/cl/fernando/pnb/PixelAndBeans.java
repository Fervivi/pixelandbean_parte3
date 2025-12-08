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

            DatabaseConfig dbConfig = new DatabaseConfig();


            UsuarioRepository usuarioRepository = new JdbcUsuarioRepository();
            ProductoRepository productoRepository = new JdbcProductoRepository();
            VentaRepository ventaRepository = new JdbcVentaRepository(dbConfig);


            UsuarioService usuarioService = new UsuarioService(usuarioRepository);
            ProductoService productoService = new ProductoService(productoRepository);
            VentaService ventaService = new VentaService(ventaRepository);


            MainFrame mainFrame = new MainFrame(usuarioService, productoService, ventaService);


            LoginFrame loginFrame = new LoginFrame(usuarioService, mainFrame);
            loginFrame.setVisible(true);
        });
    }
}
