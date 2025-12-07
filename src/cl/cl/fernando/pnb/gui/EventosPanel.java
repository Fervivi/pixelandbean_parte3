package cl.fernando.pnb.gui;

import javax.swing.*;
import java.awt.*;

public class EventosPanel extends JPanel {

    public EventosPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(51, 51, 51));

        JLabel title = new JLabel("Eventos de la tienda", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JTextArea infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setBackground(new Color(40, 40, 40));
        infoArea.setForeground(Color.LIGHT_GRAY);
        infoArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        infoArea.setText(
                "Aquí puedes mostrar información sobre eventos especiales,\n" +
                        "promociones, torneos de arcade, lanzamientos de juegos, etc.\n\n" +
                        "Por ahora este panel es informativo, para cumplir la vista 'Eventos'\n" +
                        "mencionada en las instrucciones."
        );

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(infoArea), BorderLayout.CENTER);
    }
}
