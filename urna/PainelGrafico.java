package urna;

import java.awt.Color;
import java.util.ArrayList;
import javax.swing.JPanel;

public abstract class PainelGrafico extends JPanel {

    private static final Color[] CORES = {
        new Color(46, 134, 193), new Color(231, 76, 60), new Color(39, 174, 96),
        new Color(243, 156, 18), new Color(142, 68, 173), new Color(22, 160, 133),
        new Color(127, 140, 141), new Color(52, 73, 94)
    };
    private String titulo;
    private ArrayList<ItemApuracao> itens;

    public PainelGrafico() {
        titulo = "";
        itens = new ArrayList<ItemApuracao>();
        setBackground(Color.WHITE);
    }

    public void setItens(ArrayList<ItemApuracao> itens) {
        this.itens = itens;
        repaint(); // pede para o Swing desenhar o painel de novo
    }

    protected ArrayList<ItemApuracao> getItens() {
        return itens;
    }

    protected int getTotal() {
        int total = 0;
        for (ItemApuracao item : itens) {
            total += item.getVotos();
        }
        return total;
    }

    protected int getMaximo() {
        int maximo = 0;
        for (ItemApuracao item : itens) {
            if (item.getVotos() > maximo) {
                maximo = item.getVotos();
            }
        }
        return maximo;
    }

    protected Color getCor(int indice) {
        return CORES[indice % CORES.length];
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    protected String getTitulo() {
        return titulo;
    }
}
