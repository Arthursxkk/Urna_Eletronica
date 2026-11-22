package urna;

public class Cargo {

    private String nome;
    private String sigla;
    private int digitos;
    private int vagas;
    private boolean admiteSegundoTurno;
    private boolean segundoTurno; // definido na apuração do 1o turno
    private int[] votosBrancos; // índice = turno (1 ou 2)
    private int[] votosNulos;

    public Cargo(String nome, String sigla, int digitos, int vagas,
            boolean admiteSegundoTurno) {
        this.nome = nome;
        this.sigla = sigla;
        this.digitos = digitos;
        this.vagas = vagas;
        this.admiteSegundoTurno = admiteSegundoTurno;
        this.segundoTurno = false;
        this.votosBrancos = new int[3]; // a posição 0 não é usada
        this.votosNulos = new int[3];
    }

    public String getNome() {
        return nome;
    }

    public String getSigla() {
        return sigla;
    }

    public int getDigitos() {
        return digitos;
    }

    public int getVagas() {
        return vagas;
    }

    public boolean admiteSegundoTurno() {
        return admiteSegundoTurno;
    }

    public boolean isSegundoTurno() {
        return segundoTurno;
    }

    public void setSegundoTurno(boolean segundoTurno) {
        this.segundoTurno = segundoTurno;
    }

    public void registrarBranco(int turno) {
        votosBrancos[turno]++;
    }

    public void registrarNulo(int turno) {
        votosNulos[turno]++;
    }

    public int getVotosBrancos(int turno) {
        return votosBrancos[turno];
    }

    public int getVotosNulos(int turno) {
        return votosNulos[turno];
    }
}
