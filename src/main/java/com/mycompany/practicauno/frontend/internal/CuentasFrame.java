package com.mycompany.practicauno.frontend.internal;

import javax.swing.*;

/**
 * Ventana interna base del módulo Cuentas.
 *
 * @author mrk-ema
 */
public class CuentasFrame extends JInternalFrame {

    public CuentasFrame() {
        super("Cuentas", true, true, true, true);
        setSize(500, 350);
        setLocation(100, 100);

        JTextArea area = new JTextArea();
        area.setText("Aquí irá el contenido del módulo Cuentas");
        add(new JScrollPane(area));
    }
}