import datechooser.beans.DateChooserCombo;
import entidades.CambioTemperatura;
import servicios.CambioTemperaturaServicio;

import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.*;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

public class FrmCambioTemperatura extends JFrame {

    // Componentes para seleccionar fechas
    private final DateChooserCombo dccDesde, dccHasta, dccFechaUnica;
    // Panel donde se muestran los resultados
    private final JPanel pnlResultados;
    // Panel donde se dibuja el gráfico
    private ChartPanel chartPanel;
    // Lista con los datos de temperatura
    private List<CambioTemperatura> datos;

    // Constructor principal: crea la ventana y los elementos de la interfaz
    public FrmCambioTemperatura() {
        setTitle("Análisis de Temperaturas");
        setSize(900, 700);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Barra superior con las opciones de análisis
        JToolBar tb = new JToolBar();
        String[] acciones = {"Promedio de temperatura", "Extremos del día"};
        JComboBox<String> cmbAccion = new JComboBox<>(acciones);
        tb.add(new JLabel("Operación: "));
        tb.add(cmbAccion);

        // Botón para ejecutar la acción seleccionada
        JButton btnEjecutar = new JButton("Ejecutar");
        btnEjecutar.addActionListener(e -> {
            int seleccion = cmbAccion.getSelectedIndex();
            if (seleccion == 0) {
                ejecutarCalcularPromedio();
            } else {
                ejecutarCalcularExtremos();
            }
        });
        tb.add(btnEjecutar);

        // Panel con los campos de fecha
        JPanel pnlDatos = new JPanel(null);
        pnlDatos.setPreferredSize(new Dimension(900, 110));

        // Etiqueta para indicar que se calcula el promedio
        JLabel lblPromedio = new JLabel("Promedio de temperatura:");
        lblPromedio.setBounds(20, 20, 200, 25);
        pnlDatos.add(lblPromedio);

        // Campo "Desde"
        JLabel lblDesde = new JLabel("Desde:");
        lblDesde.setBounds(270, 20, 60, 25);
        pnlDatos.add(lblDesde);
        dccDesde = new DateChooserCombo();
        dccDesde.setBounds(330, 20, 120, 25);
        pnlDatos.add(dccDesde);

        // Campo "Hasta"
        JLabel lblHasta = new JLabel("Hasta:");
        lblHasta.setBounds(470, 20, 60, 25);
        pnlDatos.add(lblHasta);
        dccHasta = new DateChooserCombo();
        dccHasta.setBounds(530, 20, 120, 25);
        pnlDatos.add(dccHasta);

        // Campo de fecha única (para los extremos del día)
        JLabel lblFechaUnica = new JLabel("Extremos del día:");
        lblFechaUnica.setBounds(20, 60, 120, 25);
        pnlDatos.add(lblFechaUnica);
        dccFechaUnica = new DateChooserCombo();
        dccFechaUnica.setBounds(140, 60, 120, 25);
        pnlDatos.add(dccFechaUnica);

        // Panel que agrupa la barra superior y los campos de fecha
        JPanel pnlSuperior = new JPanel(new BorderLayout());
        pnlSuperior.add(tb, BorderLayout.NORTH);
        pnlSuperior.add(pnlDatos, BorderLayout.CENTER);
        add(pnlSuperior, BorderLayout.NORTH);

        // Panel central donde se muestran los resultados
        pnlResultados = new JPanel();
        pnlResultados.setLayout(new BoxLayout(pnlResultados, BoxLayout.Y_AXIS));
        pnlResultados.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(pnlResultados), BorderLayout.CENTER);

        // Se cargan los datos al iniciar la aplicación
        cargarDatos();
    }

    // Carga los datos del archivo CSV
    private void cargarDatos() {
        String rutaArchivo = System.getProperty("user.dir") + "/src/datos/Temperaturas.csv";
        var lista = CambioTemperaturaServicio.getDatos(rutaArchivo);
        // Se marca la lista como inmodificable para evitar errores
        this.datos = java.util.Collections.unmodifiableList(lista);
    }

    // Ejecuta el cálculo del promedio de temperaturas por ciudad
    private void ejecutarCalcularPromedio() {
        LocalDate desde = toLocalDate(dccDesde);
        LocalDate hasta = toLocalDate(dccHasta);

        // Fechas límite válidas
        LocalDate limiteInferior = LocalDate.of(2024, 1, 1);
        LocalDate limiteSuperior = LocalDate.of(2025, 10, 31);

        // Validaciones básicas de rango
        if (desde.isBefore(limiteInferior) || hasta.isAfter(limiteSuperior)) {
            JOptionPane.showMessageDialog(this,
                    "Las fechas deben estar entre el 1 de enero de 2024 y el 31 de octubre de 2025.",
                    "Fecha fuera de rango",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (desde.isAfter(hasta)) {
            JOptionPane.showMessageDialog(this,
                    "La fecha 'desde' no puede ser posterior a 'hasta'.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Se calcula el promedio de temperatura por ciudad
        Map<String, Double> promediosPorCiudad = calcularPromedioPorCiudad(datos, desde, hasta);

        // Se muestra la información en pantalla
        JPanel resultPanel = crearPanelPromedios(promediosPorCiudad, desde, hasta);
        actualizarPanelResultados(resultPanel);

        // Se genera el gráfico de barras
        DefaultCategoryDataset dataset = datasetDesdeMap(promediosPorCiudad);
        JFreeChart chart = crearGraficoBarras(dataset,
                "Promedio de Temperatura por Ciudad",
                "Ciudad",
                "Temperatura (°C)");
        mostrarChartPanel(chart);
    }

    // Ejecuta el cálculo de temperaturas extremas (máxima y mínima)
    private void ejecutarCalcularExtremos() {
        LocalDate fecha = toLocalDate(dccFechaUnica);

        LocalDate limiteInferior = LocalDate.of(2024, 1, 1);
        LocalDate limiteSuperior = LocalDate.of(2025, 10, 31);

        // Se valida que la fecha esté dentro del rango permitido
        if (fecha.isBefore(limiteInferior) || fecha.isAfter(limiteSuperior)) {
            JOptionPane.showMessageDialog(this,
                    "La fecha debe estar entre el 1 de enero de 2024 y el 31 de octubre de 2025.",
                    "Fecha fuera de rango", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Se obtienen los extremos de temperatura para la fecha
        Map<String, CambioTemperatura> extremos = CambioTemperaturaServicio.getExtremosEnFecha(datos, fecha);

        // Se muestra el resultado en pantalla
        JPanel resultPanel = crearPanelExtremos(extremos, fecha);
        actualizarPanelResultados(resultPanel);
    }

    // Calcula el promedio de temperatura por ciudad en un rango de fechas
    private Map<String, Double> calcularPromedioPorCiudad(List<CambioTemperatura> datos,
                                                          LocalDate desde, LocalDate hasta) {
        var ciudades = CambioTemperaturaServicio.getCiudades(datos);
        return ciudades.stream()
                .collect(Collectors.toMap(
                        ciudad -> ciudad,
                        ciudad -> CambioTemperaturaServicio.getPromedioCiudad(datos, ciudad, desde, hasta)
                ));
    }

    // Crea un panel con etiquetas que muestran los promedios de temperatura
    private JPanel crearPanelPromedios(Map<String, Double> promedios, LocalDate desde, LocalDate hasta) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(new JLabel("Promedio de temperatura por ciudad (" + desde + " - " + hasta + "):"));
        promedios.forEach((ciudad, promedio) ->
                panel.add(new JLabel(ciudad + ": " + String.format("%.2f °C", promedio))));
        return panel;
    }

    // Crea un panel con la información de la ciudad más caliente y más fría
    private JPanel crearPanelExtremos(Map<String, CambioTemperatura> extremos, LocalDate fecha) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        if (extremos == null || extremos.isEmpty()) {
            panel.add(new JLabel("No hay datos para la fecha seleccionada: " + fecha));
        } else {
            CambioTemperatura max = extremos.get("Más caliente");
            CambioTemperatura min = extremos.get("Más fría");
            panel.add(new JLabel("Fecha: " + fecha));
            panel.add(new JLabel(" Más caliente: " + max.getCiudad() + " (" + max.getTemperatura() + "°C)"));
            panel.add(new JLabel(" Más fría: " + min.getCiudad() + " (" + min.getTemperatura() + "°C)"));
        }
        return panel;
    }

    // Convierte un mapa de datos a un dataset para generar gráficos
    private DefaultCategoryDataset datasetDesdeMap(Map<String, Double> map) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        map.forEach((ciudad, valor) -> dataset.addValue(valor, "Temperatura Promedio", ciudad));
        return dataset;
    }

    // Crea un gráfico de barras con los datos de temperatura
    private JFreeChart crearGraficoBarras(DefaultCategoryDataset dataset, String titulo,
                                          String labelX, String labelY) {
        JFreeChart chart = ChartFactory.createBarChart(titulo, labelX, labelY, dataset);
        var plot = chart.getCategoryPlot();
        var axis = plot.getDomainAxis();
        axis.setCategoryLabelPositions(
                org.jfree.chart.axis.CategoryLabelPositions.createUpRotationLabelPositions(Math.PI / 3)
        );
        axis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 10));
        return chart;
    }

    // Actualiza el panel de resultados con nueva información
    private void actualizarPanelResultados(JPanel nuevoPanel) {
        pnlResultados.removeAll();
        pnlResultados.add(nuevoPanel);
        pnlResultados.revalidate();
        pnlResultados.repaint();
    }

    // Muestra un gráfico en la parte inferior de la ventana
    private void mostrarChartPanel(JFreeChart chart) {
        if (chartPanel != null) {
            getContentPane().remove(chartPanel);
        }
        chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(900, 300));
        getContentPane().add(chartPanel, BorderLayout.SOUTH);
        getContentPane().revalidate();
        getContentPane().repaint();
    }

    // Convierte la fecha seleccionada en el componente DateChooserCombo a LocalDate
    private LocalDate toLocalDate(DateChooserCombo dcc) {
        return dcc.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
