package urna;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;

public class PainelGraficoPizza extends PainelGrafico {

    private static final int MARGEM = 40;

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        ArrayList<ItemApuracao> itens = getItens();
        int total = getTotal();
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        g2.drawString("Distribuição dos votos (inclui brancos e nulos)", MARGEM, 28);
        int diametro = Math.min(getHeight() - 100, getWidth() / 2 - MARGEM);
        int x = MARGEM;
        int y = 55;
        if (total == 0) {
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawOval(x, y, diametro, diametro);
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.PLAIN, 13));
            g2.drawString("Nenhum voto registrado até o momento.", x + diametro + 30, y + 20);
            return;
        }

        int votosAcumulados = 0;
        int anguloAcumulado = 0; // em graus, contados a partir do topo
        for (int i = 0; i < itens.size(); i++) {
            votosAcumulados += itens.get(i).getVotos();
            int anguloFinal = Math.round(votosAcumulados * 360f / total);
            int extensao = anguloFinal - anguloAcumulado;
            g2.setColor(getCor(i));
            g2.fillArc(x, y, diametro, diametro, 90 - anguloAcumulado, -extensao);
            anguloAcumulado = anguloFinal;

        }

    }
}
