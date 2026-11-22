package urna;

import java.awt.*;
import javax.swing.*;

public class Fontes extends JFrame {

    public Fontes() {
        System.out.println("Iniciando carregamento de fontes...");

        // Busca apenas os nomes primeiro (muito mais rápido)
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Font[] fontes = ge.getAllFonts();
        System.out.println("Total de fontes encontradas: " + fontes.length);

        // JList renderiza apenas os itens visíveis na tela, evitando travamento
        JList<Font> listaFontes = new JList<>(fontes);
        listaFontes.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                Font fonte = (Font) value;
                label.setText(fonte.getFontName() + "  —  Exemplo de texto 12345 !?@#$% ,.-+=");
                label.setFont(fonte.deriveFont(18f));
                label.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
                return label;
            }
        });

        JScrollPane scrollPane = new JScrollPane(listaFontes);

        add(scrollPane);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 700);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        new Fontes();
    }
}
