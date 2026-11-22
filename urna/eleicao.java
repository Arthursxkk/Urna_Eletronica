package urna;

import java.util.ArrayList;

public class Eleicao {

    private ArrayList<Candidato> candidatos;
    private int votosBrancos;
    private int votosNulos;

    public Eleicao() {

        candidatos = new ArrayList<Candidato>();
        votosBrancos = 0;
        votosNulos = 0;

        // Candidatos FICTÍCIOS: troque pelos da sua turma ou cidade
        candidatos.add(new Candidato("11", "Ana Souza", "Partido do Sol",
                "/urna_imagens/11.png"));
        candidatos.add(new Candidato("22", "Bruno Lima", "Partido da Lua",
                "/urna_imagens/22.png"));
        candidatos.add(new Candidato("33", "Carla Mendes", "Partido do Mar",
                "/urna_imagens/33.png"));
        candidatos.add(new Candidato("44", "Diego Rocha", "Partido da Serra",
                "/urna_imagens/44.png"));

    }

    public Candidato buscarCandidato(String numero) {
        for (Candidato c : candidatos) {
            if (c.getNumero().equals(numero)) {
                return c;
            }
        }
        return null; // nenhum candidato com esse número
    }

    public void registrarVoto(Candidato candidato) {
        candidato.receberVoto();
    }

    public void registrarBranco() {
        votosBrancos++;
    }

    public void registrarNulo() {
        votosNulos++;
    }

    public int getTotalVotosCandidatos() {
        int total = 0;
        for (Candidato c : candidatos) {
            total += c.getVotos();
        }
        return total;
    }

    public int getTotalGeral() {
        return getTotalVotosCandidatos() + votosBrancos + votosNulos;
    }

    public int getVotosBrancos() {
        return votosBrancos;
    }

    public int getVotosNulos() {
        return votosNulos;
    }

    public ArrayList<Candidato> getCandidatosPorVotos() {
        ArrayList<Candidato> copia = new ArrayList<Candidato>(candidatos);
        copia.sort((a, b) -> Integer.compare(b.getVotos(), a.getVotos()));
        return copia;
    }

    public ArrayList<ItemApuracao> getItensApuracao() {
        ArrayList<ItemApuracao> itens = new ArrayList<ItemApuracao>();
        for (Candidato c : candidatos) {
            String primeiroNome = c.getNome().split(" ")[0];
            itens.add(new ItemApuracao(primeiroNome, c.getVotos()));
        }
        itens.add(new ItemApuracao("Brancos", votosBrancos));
        itens.add(new ItemApuracao("Nulos", votosNulos));
        return itens;
    }
}
