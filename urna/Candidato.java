package urna;

public class Candidato {

    private String numero;
    private String nome;
    private String partido;
    private String caminhoFoto;
    private int votos;

    public Candidato(String numero, String nome, String partido, String caminhoFoto) { // NOVO
        this.numero = numero;
        this.nome = nome;
        this.partido = partido;
        this.caminhoFoto = caminhoFoto; // NOVO
        this.votos = 0;
    }

    public String getNumero() {
        return numero;
    }

    public String getNome() {
        return nome;
    }

    public String getPartido() {
        return partido;
    }

    public int getVotos() {
        return votos;
    }

    public void receberVoto() {
        votos++;
    }

    public String getCaminhoFoto() { // NOVO
        return caminhoFoto;
    }
}
