package urna;

public class Candidato {

    private String numero;
    private String nome;
    private String partido;
    private String caminhoFoto;
    private Cargo cargo; // NOVO
    private int votos; // índice = turno (1 ou 2) // NOVO
    private boolean noSegundoTurno; // NOVO

    public Candidato(String numero, String nome, String partido, String caminhoFoto){
        this.numero = numero;
        this.nome = nome;
        this.partido = partido;
        this.caminhoFoto = caminhoFoto; // NOVO
        this.cargo = cargo; // NOVO
        this.votos = votos; // a posição 0 não é usada // NOVO
        this.noSegundoTurno = false; // NOVO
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
