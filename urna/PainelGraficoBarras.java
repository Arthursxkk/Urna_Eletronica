package urna;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;

public class PainelGraficoBarras extends PainelGrafico {

    private static final int MARGEM = 40;
    private static final int MARGEM_TOPO = 55;
    private static final int MARGEM_BASE = 40;

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        ArrayList<ItemApuracao> itens = getItens();
        int maximo = getMaximo();
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        g2.drawString("Votos por candidato (inclui brancos e nulos)", MARGEM, 28);
        if (maximo == 0) {
            g2.setFont(new Font("Arial", Font.PLAIN, 13));
            g2.drawString("Nenhum voto registrado até o momento.", MARGEM, getHeight() / 2);
            return;
        }
        int areaAltura = getHeight() - MARGEM_TOPO - MARGEM_BASE;
        int base = MARGEM_TOPO + areaAltura; // y da linha de base
        int espaco = (getWidth() - 2 * MARGEM) / itens.size(); // largura de cada "coluna"
        int larguraBarra = espaco - 20;
        g2.setColor(Color.GRAY);
        g2.drawLine(MARGEM, base, getWidth() - MARGEM, base);
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        for (int i = 0; i < itens.size(); i++) {
            ItemApuracao item = itens.get(i);
            int alturaBarra = (int) (areaAltura * (double) item.getVotos() / maximo);
            int x = MARGEM + i * espaco + 10;
            int y = base - alturaBarra;
            g2.setColor(getCor(i));
            g2.fillRect(x, y, larguraBarra, alturaBarra);
            g2.setColor(Color.BLACK);
            escreverCentralizado(g2, String.valueOf(item.getVotos()), x + larguraBarra / 2, y - 6);
            escreverCentralizado(g2, item.getRotulo(), x + larguraBarra / 2, base + 18);
        }
    }

    private void escreverCentralizado(Graphics2D g2, String texto, int centroX, int y) {
        int largura = g2.getFontMetrics().stringWidth(texto);
        g2.drawString(texto, centroX - largura / 2, y);
    }
}
