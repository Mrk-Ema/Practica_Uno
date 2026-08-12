package com.mycompany.practicauno.frontend.internal;

import javax.swing.*;

/**
 * Ventana interna base del módulo Nómina.
 *
 * @author mrk-ema
 */
public class NominaFrame extends JInternalFrame {

    public NominaFrame() {
        super("Nómina", true, true, true, true);
        setSize(500, 350);
        setLocation(60, 60);

        JTextArea area = new JTextArea();
        area.setText("Aquí irá el contenido del módulo Nómina");
        add(new JScrollPane(area));
    }
}