package urna;

public class Candidato {

    private String numero;
    private String nome;
    private String partido;
    private int votos;

    public Candidato(String numero, String nome, String partido) {
        this.numero = numero;
        this.nome = nome;
        this.partido = partido;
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
}
