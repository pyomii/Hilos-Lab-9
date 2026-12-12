package lab_9;

import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import lab_9.vista.VentanaPrincipal;

public class Lab_9 {

    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        aplicarFuenteArial();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                VentanaPrincipal ventana = new VentanaPrincipal();
                ventana.setVisible(true);
            }
        });
    }

    private static void aplicarFuenteArial() {
        String[] claves = {
            "Label.font",
            "Button.font",
            "TextArea.font",
            "TextField.font",
            "TextPane.font",
            "ProgressBar.font",
            "TitledBorder.font",
            "OptionPane.messageFont",
            "OptionPane.buttonFont",
            "ToolTip.font",
            "Table.font",
            "TableHeader.font",
            "List.font",
            "ComboBox.font",
            "CheckBox.font",
            "RadioButton.font",
            "Menu.font",
            "MenuItem.font"
        };
        FontUIResource fuente = new FontUIResource(new Font("Arial", Font.PLAIN, 12));
        for (String clave : claves) {
            UIManager.put(clave, fuente);
        }
    }
}
