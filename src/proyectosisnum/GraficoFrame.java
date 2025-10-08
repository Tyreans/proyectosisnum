package proyectosisnum;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.geom.Point2D;
import javax.swing.JFrame;
import javax.swing.SwingWorker;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

public class GraficoFrame extends JFrame {

    private final XYSeries seriesFuncion;
    private final XYSeries seriesPuntos;
    private final JFreeChart xylineChart;

    public GraficoFrame(String titulo) {
        super(titulo);
        
        // 1. Crear las series de datos
        seriesFuncion = new XYSeries("Función");
        seriesPuntos = new XYSeries("Puntos (xi, xu, xr)");
        
        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(seriesFuncion);
        dataset.addSeries(seriesPuntos);

        // 2. Crear el gráfico
        xylineChart = ChartFactory.createXYLineChart(
                "Gráfica de la Función y Búsqueda de Raíz",
                "x", "f(x)",
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false);

        // 3. Personalizar el gráfico
        XYPlot plot = xylineChart.getXYPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        
        // La función será una línea continua (azul)
        renderer.setSeriesPaint(0, Color.BLUE);
        renderer.setSeriesShapesVisible(0, false);
        
        // Los puntos serán solo puntos, sin líneas (rojos)
        renderer.setSeriesPaint(1, Color.RED);
        renderer.setSeriesLinesVisible(1, false);
        renderer.setSeriesShapesVisible(1, true);
        
        plot.setRenderer(renderer);
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.GRAY);
        plot.setDomainGridlinePaint(Color.GRAY);
        plot.addDomainMarker(new org.jfree.chart.plot.ValueMarker(0, Color.BLACK, new java.awt.BasicStroke(1.0f)));
        plot.addRangeMarker(new org.jfree.chart.plot.ValueMarker(0, Color.BLACK, new java.awt.BasicStroke(1.0f)));

        // 4. Crear el panel y añadirlo al frame
        ChartPanel chartPanel = new ChartPanel(xylineChart);
        this.add(chartPanel, BorderLayout.CENTER);
        this.setSize(800, 600);
        this.setLocationRelativeTo(null);
    }
    
    /**
     * Dibuja la función original en el gráfico.
     */
    public void dibujarFuncion(String expression, double min, double max) {
        seriesFuncion.clear();
        Expression exp = new ExpressionBuilder(expression).variable("x").build();
        for (double x = min; x <= max; x += (max - min) / 500.0) {
            seriesFuncion.add(x, exp.setVariable("x", x).evaluate());
        }
    }

    /**
     * Inicia el proceso de cálculo y graficación animada.
     */
    public void iniciarAnimacion(String expression, double xi, double xu) {
        CalculoWorker worker = new CalculoWorker(expression, xi, xu, seriesPuntos);
        worker.execute();
    }
    
    /**
     * Clase interna que realiza el cálculo en segundo plano para no congelar la GUI.
     */
    private class CalculoWorker extends SwingWorker<Void, Point2D.Double> {
        private final String expression;
        private double xi, xu;
        private final XYSeries series;

        public CalculoWorker(String expression, double xi, double xu, XYSeries series) {
            this.expression = expression;
            this.xi = xi;
            this.xu = xu;
            this.series = series;
        }

        @Override
        protected Void doInBackground() throws Exception {
            Expression exp = new ExpressionBuilder(expression).variable("x").build();
            double xr = 0.0, xrAnt, ea = 100.0;
            int iterationCount = 0;
            final int MAX_ITERATIONS = 50;

            // Grafica los puntos iniciales
            publish(new Point2D.Double(xi, exp.setVariable("x", xi).evaluate()));
            Thread.sleep(2000); // Pausa de 2 segundos
            publish(new Point2D.Double(xu, exp.setVariable("x", xu).evaluate()));
            Thread.sleep(2000);

            while (ea > 0.02 && iterationCount < MAX_ITERATIONS) {
                iterationCount++;
                xrAnt = xr;

                double fxi = exp.setVariable("x", xi).evaluate();
                double fxu = exp.setVariable("x", xu).evaluate();
                xr = xu - (fxu * (xi - xu)) / (fxi - fxu);
                
                // Publica el nuevo punto xr para que se grafique
                publish(new Point2D.Double(xr, exp.setVariable("x", xr).evaluate()));
                Thread.sleep(2000);

                if (fxi * exp.setVariable("x", xr).evaluate() < 0) {
                    xu = xr;
                } else {
                    xi = xr;
                }
                if (xr != 0 && iterationCount > 1) {
                    ea = Math.abs((xr - xrAnt) / xr) * 100;
                }
            }
            return null;
        }

        @Override
        protected void process(java.util.List<Point2D.Double> chunks) {
            // Este método se ejecuta en el hilo de la GUI y añade los puntos a la serie
            for (Point2D.Double point : chunks) {
                series.add(point.getX(), point.getY());
            }
        }
    }
}