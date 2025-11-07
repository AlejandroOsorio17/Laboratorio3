import javax.swing.SwingUtilities;

// Clase principal que inicia la aplicación
public class App {
    public static void main(String[] args) {
        // Se ejecuta la ventana en el hilo principal de Swing
        SwingUtilities.invokeLater(() -> new FrmCambioTemperatura().setVisible(true));
    }
}
