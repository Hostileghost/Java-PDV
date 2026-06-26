import view.TelaPDV;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Rodar a interface gráfica de forma segura
        SwingUtilities.invokeLater(() -> {
            // Cria a tela
            TelaPDV tela = new TelaPDV();
            // Faz a tela ficar visível para o usuário
            tela.setVisible(true);
        });
    }
}