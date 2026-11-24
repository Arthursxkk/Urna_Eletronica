package urna;

public class Candidato {

    private String numero;
    private String nome;
    private String partido;
    private Cargo cargo;
    private int[] votos; // índice turno (1 ou 2)
    private boolean noSegundoTurno;

    public Candidato(String numero, String nome, String partido, Cargo cargo) {
        this.numero = numero;
        this.nome = nome;
        this.partido = partido;
        this.cargo = cargo;
        this.votos = new int[3]; // a posição 0 não é usada
        this.noSegundoTurno = false;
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

    public Cargo getCargo() {
        return cargo;
    }

    public String getCaminhoFoto() {
        return "/urna_imagens/" + cargo.getSigla() + "_" + numero + ".png";
    }

    public int getVotos(int turno) {
        return votos[turno];
    }

    public void receberVoto(int turno) {
        votos[turno]++;
    }

    public boolean isNoSegundoTurno() {
        return noSegundoTurno;
    }

    public void classificarParaSegundoTurno() {
        noSegundoTurno = true;
    }

    public boolean isDisputando(int turno) {
        return turno == 1 || noSegundoTurno;
    }
}