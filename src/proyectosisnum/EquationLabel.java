/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package proyectosisnum;

import java.awt.Color;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import org.scilab.forge.jlatexmath.ParseException;
import org.scilab.forge.jlatexmath.TeXConstants;
import org.scilab.forge.jlatexmath.TeXFormula;
import org.scilab.forge.jlatexmath.TeXIcon;

public class EquationLabel extends JLabel {

    private String latex;

    public EquationLabel(String latex) {
        super();
        setLatex(latex);
    }

    public void setLatex(String latex) {
        this.latex = latex;
        updateLabel();
    }
    
    private void updateLabel() {
        if (latex == null || latex.isEmpty()) {
            setIcon(null);
            setText("");
            return;
        }

        try {
            TeXFormula formula = new TeXFormula(this.latex);
            TeXIcon icon = formula.createTeXIcon(TeXConstants.STYLE_DISPLAY, 20);

            BufferedImage image = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
            icon.paintIcon(this, image.getGraphics(), 0, 0);

            this.setIcon(new ImageIcon(image));
            this.setText("");
            this.setForeground(Color.BLACK); // Color de texto normal

        } catch (ParseException e) {
            this.setIcon(null); // Ocultamos cualquier ícono anterior
            this.setForeground(Color.RED); // Cambiamos el color del texto a rojo
            this.setText("Error: Sintaxis de LaTeX inválida");
        }
    }
}
