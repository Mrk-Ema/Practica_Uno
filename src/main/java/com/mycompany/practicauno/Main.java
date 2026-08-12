package com.mycompany.practicauno;

import com.mycompany.practicauno.frontend.BasePrincipal;
import javax.swing.SwingUtilities;

/**
 *
 * @author mrk-ema
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BasePrincipal().setVisible(true));
    }
}