package cl.fernando.pnb;

import cl.fernando.pnb.gui.LoginFrame;
import cl.fernando.pnb.gui.MainFrame;
import cl.fernando.pnb.service.ProductoService;
import cl.fernando.pnb.service.UsuarioService;
import cl.fernando.pnb.service.VentaService;

import javax.swing.SwingUtilities;

public class PixelAndBeans {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            // Servicios compartidos (modelo + lógica)
            UsuarioService usuarioService = new UsuarioService();
            ProductoService productoService = new ProductoService();
            VentaService ventaService = new VentaService();

            // Ventana principal (se mostrará después del login)
            MainFrame mainFrame =
                    new MainFrame(usuarioService, productoService, ventaService);

            // Ventana de login, recibiendo el service y la referencia al main
            LoginFrame loginFrame = new LoginFrame(usuarioService, mainFrame);
            loginFrame.setVisible(true);
        });
    }
}
