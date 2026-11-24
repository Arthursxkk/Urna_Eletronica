package urna;

import java.util.ArrayList;
import urna.Candidato;
import urna.Cargo;
import urna.Fase;
import urna.ItemApuracao;

public class Eleicao {

    private ArrayList<Cargo> cargos;
    private ArrayList<Candidato> candidatos;
    private Fase fase;
    private int turnoAtual;

    public Eleicao() {
        cargos = new ArrayList<Cargo>();
        candidatos = new ArrayList<Candidato>();
        fase = Fase.VOTACAO_1_TURNO;
        turnoAtual = 1;
// Cargos, na ordem em que aparecem na urna
        Cargo df = new Cargo("Deputado Federal", "DF", 4, 3, false);
        Cargo de = new Cargo("Deputado Estadual", "DE", 5, 3, false);
        Cargo sen = new Cargo("Senador", "SEN", 3, 1, false);
        Cargo gov = new Cargo("Governador", "GOV", 2, 1, true);
        Cargo pres = new Cargo("Presidente", "PRES", 2, 1, true);
        cargos.add(df);
        cargos.add(de);
        cargos.add(sen);
        cargos.add(gov);
        cargos.add(pres);
// Candidatos FICTÍCIOS. Os 2 primeiros dígitos identificam o partido:
// 11 = Sol, 22 = Lua, 33 = Mar, 44 = Serra
        candidatos.add(new Candidato("1111", "Marcos Lima", "Partido do Sol", df));
        candidatos.add(new Candidato("2222", "Julia Prado", "Partido da Lua", df));
        candidatos.add(new Candidato("3333", "Rafael Dias", "Partido do Mar", df));
        candidatos.add(new Candidato("4444", "Beatriz Nunes", "Partido da Serra", df));
        candidatos.add(new Candidato("11111", "Paulo Rocha", "Partido do Sol", de));
        candidatos.add(new Candidato("22222", "Lucia Ferraz", "Partido da Lua", de));
        candidatos.add(new Candidato("33333", "Tiago Alves", "Partido do Mar", de));
        candidatos.add(new Candidato("44444", "Renata Gomes", "Partido da Serra", de));
        candidatos.add(new Candidato("111", "Helena Castro", "Partido do Sol", sen));
        candidatos.add(new Candidato("222", "Otavio Reis", "Partido da Lua", sen));
        candidatos.add(new Candidato("333", "Sandra Melo", "Partido do Mar", sen));
        candidatos.add(new Candidato("11", "Ana Souza", "Partido do Sol", gov));
        candidatos.add(new Candidato("22", "Bruno Lima", "Partido da Lua", gov));
        candidatos.add(new Candidato("33", "Carla Mendes", "Partido do Mar", gov));
        candidatos.add(new Candidato("44", "Diego Rocha", "Partido da Serra", gov));
        candidatos.add(new Candidato("11", "Elisa Moraes", "Partido do Sol", pres));
        candidatos.add(new Candidato("22", "Fabio Teixeira", "Partido da Lua", pres));
        candidatos.add(new Candidato("33", "Gabriela Cunha", "Partido do Mar", pres));
    }

    public ArrayList<Cargo> getCargos() {
        return cargos;
    }

    public Fase getFase() {
        return fase;
    }

    public int getTurnoAtual() {
        return turnoAtual;
    }

    public Cargo buscarCargo(String sigla) {
        for (Cargo c : cargos) {
            if (c.getSigla().equals(sigla)) {
                return c;
            }
        }
        return null;
    }

    public ArrayList<Cargo> getCargosDoTurno(int turno) {
        ArrayList<Cargo> lista = new ArrayList<Cargo>();
        for (Cargo c : cargos) {
            if (turno == 1 || c.isSegundoTurno()) {
                lista.add(c);
            }
        }
        return lista;
    }

    public Candidato buscarCandidato(Cargo cargo, String numero) {
        for (Candidato c : candidatos) {
            if (c.getCargo() == cargo
                    && c.getNumero().equals(numero)
                    && c.isDisputando(turnoAtual)) {
                return c;
            }
        }
        return null; // número inexistente (ou candidato fora do 2o turno)
    }

    public void registrarVoto(Candidato candidato) {
        candidato.receberVoto(turnoAtual);
    }

    public void registrarBranco(Cargo cargo) {
        cargo.registrarBranco(turnoAtual);
    }

    public void registrarNulo(Cargo cargo) {
        cargo.registrarNulo(turnoAtual);
    }

    public boolean isVotacaoAberta() {
        return fase == Fase.VOTACAO_1_TURNO || fase == Fase.VOTACAO_2_TURNO;
    }

    public boolean isTurnoEncerrado(int turno) {
        if (turno == 1) {
            return fase != Fase.VOTACAO_1_TURNO;
        }
        return turnoAtual == 2 && fase == Fase.ENCERRADA;
    }

    public void encerrarVotacao() {
        if (fase == Fase.VOTACAO_1_TURNO) {
            apurarPrimeiroTurno();
            if (getCargosDoTurno(2).isEmpty()) {
                fase = Fase.ENCERRADA;
            } else {
                fase = Fase.AGUARDANDO_2_TURNO;
            }
        } else if (fase == Fase.VOTACAO_2_TURNO) {
            fase = Fase.ENCERRADA;
        }
    }

    public void iniciarSegundoTurno() {
        if (fase == Fase.AGUARDANDO_2_TURNO) {
            turnoAtual = 2;
            fase = Fase.VOTACAO_2_TURNO;
        }
    }

    private void apurarPrimeiroTurno() {
        for (Cargo cargo : cargos) {
            if (!cargo.admiteSegundoTurno()) {
                continue; // deputados e senador não têm 2o turno
            }
            ArrayList<Candidato> ranking = getCandidatosPorVotos(cargo, 1);
            int validos = getTotalVotosValidos(cargo, 1);
            boolean maioriaAbsoluta = validos > 0
                    && ranking.get(0).getVotos(1) * 2 > validos;
            if (validos > 0 && !maioriaAbsoluta) {
                cargo.setSegundoTurno(true);
                ranking.get(0).classificarParaSegundoTurno();
                ranking.get(1).classificarParaSegundoTurno();
            }
        }
    }

    public ArrayList<Candidato> getCandidatosPorVotos(Cargo cargo, int turno) {
        ArrayList<Candidato> lista = new ArrayList<Candidato>();
        for (Candidato c : candidatos) {
            if (c.getCargo() == cargo && c.isDisputando(turno)) {
                lista.add(c);
            }
        }
        lista.sort((a, b) -> Integer.compare(b.getVotos(turno), a.getVotos(turno)));
        return lista;
    }

    public int getTotalVotosValidos(Cargo cargo, int turno) {
        int total = 0;
        for (Candidato c : candidatos) {
            if (c.getCargo() == cargo && c.isDisputando(turno)) {
                total += c.getVotos(turno);
            }
        }
        return total;
    }

    public int getTotalGeral(Cargo cargo, int turno) {
        return getTotalVotosValidos(cargo, turno)
                + cargo.getVotosBrancos(turno) + cargo.getVotosNulos(turno);

    }

    public ArrayList<Candidato> getEleitos(Cargo cargo) {
        ArrayList<Candidato> eleitos = new ArrayList<Candidato>();
        int turnoDecisivo = cargo.isSegundoTurno() ? 2 : 1;
        if (!isTurnoEncerrado(turnoDecisivo)) {
            return eleitos; // ainda não há resultado definitivo
        }
        ArrayList<Candidato> ranking = getCandidatosPorVotos(cargo, turnoDecisivo);
        if (cargo.getVagas() == 1 && ranking.size() > 1
                && ranking.get(0).getVotos(turnoDecisivo) == ranking.get(1).getVotos(turnoDecisivo)) {

            return eleitos; // empate: o desempate não foi implementado
        }
        for (int i = 0; i < cargo.getVagas() && i < ranking.size(); i++) {
            if (ranking.get(i).getVotos(turnoDecisivo) > 0) {
                eleitos.add(ranking.get(i));
            }
        }
        return eleitos;
    }

    public ArrayList<ItemApuracao> getItensApuracao(Cargo cargo, int turno) {
        ArrayList<ItemApuracao> itens = new ArrayList<ItemApuracao>();
        for (Candidato c : candidatos) {
            if (c.getCargo() == cargo && c.isDisputando(turno)) {
                String primeiroNome = c.getNome().split(" ")[0];
                itens.add(new ItemApuracao(primeiroNome, c.getVotos(turno)));
            }
        }
        itens.add(new ItemApuracao("Brancos", cargo.getVotosBrancos(turno)));
        itens.add(new ItemApuracao("Nulos", cargo.getVotosNulos(turno)));
        return itens;
    }

    public String getDescricaoFase() {
        switch (fase) {
            case VOTACAO_1_TURNO:
                return "1o turno: votação em andamento";
            case AGUARDANDO_2_TURNO:
                return "1o turno encerrado: aguardando o 2o turno";
            case VOTACAO_2_TURNO:
                return "2o turno: votação em andamento";
            default:
                return "Eleição encerrada";
        }
    }
}
