package urna;

public class ItemApuracao {

    private String rotulo;
    private int votos;

    public ItemApuracao(String rotulo, int votos) {
        this.rotulo = rotulo;
        this.votos = votos;
    }

    public String getRotulo() {
        return rotulo;
    }

    public int getVotos() {
        return votos;
    }
}
