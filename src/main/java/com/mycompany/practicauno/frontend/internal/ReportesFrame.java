package com.mycompany.practicauno.frontend.internal;

import javax.swing.*;

/**
 * Ventana interna base del módulo Reportes.
 *
 * @author mrk-ema
 */
public class ReportesFrame extends JInternalFrame {

    public ReportesFrame() {
        super("Reportes", true, true, true, true);
        setSize(500, 350);
        setLocation(110, 110);

        JTextArea area = new JTextArea();
        area.setText("Aquí irá el contenido del módulo Reportes");
        add(new JScrollPane(area));
    }
}