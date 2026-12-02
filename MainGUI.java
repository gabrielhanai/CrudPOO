package POO;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class MainGUI {

    public static void main(String[] args) {
        // Usa a aparência nativa do sistema operacional
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Se falhar, segue com a aparência padrão do Swing
        }

        // Swing deve ser iniciado na thread de eventos
        SwingUtilities.invokeLater(() -> new JanelaPrincipal().setVisible(true));
    }
}