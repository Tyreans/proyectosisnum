package proyectosisnum;

import java.math.BigDecimal;
import java.math.RoundingMode;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

public class StringCalculator {

    //Funcion para redondear a 4 decimales
    private double round(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return value;
        }
        BigDecimal bd = new BigDecimal(Double.toString(value));
        bd = bd.setScale(4, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    //Funcion donde se hace la operacion en base a la expresion recibida y el valor que x tendra
    private double evaluateFunction(Expression exp, double xValue) {
        double result = exp.setVariable("x", xValue).evaluate();
        return round(result);
    }

    public double calcularReglaFalsa(String expression, double xi, double xu, JTable tabla) {
        //Obtencion del modelo de tabla para su modificacion
        DefaultTableModel model = (DefaultTableModel) tabla.getModel();
        model.setRowCount(0);

        try {
            //Maximo de iteracion recomendados en diferentes libros como el de Chapra
            final int MAX_ITERATIONS = 50;
            int iterationCount = 0;

            //Se prepara la cadena que recibira la funcion indicandole que donde haya x sera reemplazado por nuestras variables
            Expression exp = new ExpressionBuilder(expression)
                    .variable("x")
                    .build();

            xi = round(xi);
            xu = round(xu);

            double xr = 0.0;
            double xrAnt;
            //No lo ponemos en 0 para que el programa no se detenga
            double ea = 100.0;

            //Detenemos tambien en base al error absoluto por recomendacion del profe Chin
            while (ea > 0.02 && iterationCount < MAX_ITERATIONS) {
                //Contador de iteracion
                iterationCount++;
                //Auxiliar para guardar el valor de XR para el calculo del error absoluto
                xrAnt = xr;

                //Obtencion del valor de x inferior y superior
                double fxi = evaluateFunction(exp, xi);
                double fxu = evaluateFunction(exp, xu);

                xr = xu - (fxu * (xi - xu)) / (fxi - fxu);
                xr = round(xr);

                double fxr = evaluateFunction(exp, xr);

                Object eaValue; // Usamos un Object para poder guardar un String o un Double

                if (iterationCount == 1) {
                    //Evitar que salga el error absoluto en la primera iteracion ya que no deberia
                    eaValue = "Sin valor";
                } else {
                    if (xr != 0) {
                        ea = Math.abs((xr - xrAnt) / xr) * 100;
                        ea = round(ea); 

                        eaValue = String.format("%.2f", ea); 
                    } else {
                        eaValue = "Infinito";
                    }
                }

                //Colocacion de los datos en la tabla
                Object[] rowData = {
                    String.format("%.4f", xi),
                    String.format("%.4f", xu),
                    String.format("%.4f", xr),
                    String.format("%.4f", fxi),
                    String.format("%.4f", fxu),
                    String.format("%.4f", fxr),
                    eaValue 
                };
                model.addRow(rowData);

                //Comprobacion de donde deberia seguir la funcion, donde estan los simbolos diferentes
                if (fxi * fxr < 0) {
                    xu = xr;
                } else {
                    xi = xr;
                }
            }

            if (iterationCount >= MAX_ITERATIONS) {
                //Impresion al llegar al limite de iteraciones
                JOptionPane.showMessageDialog(null, "El método no convergió después de " + MAX_ITERATIONS + " iteraciones.", "Límite Alcanzado", JOptionPane.WARNING_MESSAGE);
            }
            
            return xr;

        } catch (Exception e) {
            //Capturacion de errores en caso de una expresion o funcion mal dada o con caracteres invalidosSS
            JOptionPane.showMessageDialog(null, "Error al procesar la expresión: \n" + e.getMessage(), "Error de Expresión", JOptionPane.ERROR_MESSAGE);
            return Double.NaN;
        }
    }
}