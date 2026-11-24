package urna;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class RelatorioApuracao {

    private Eleicao eleicao;

    public RelatorioApuracao(Eleicao eleicao) {
        this.eleicao = eleicao;
    }

    public String gerarTexto(Cargo cargo, int turno) {
        StringBuilder sb = new StringBuilder();
        int validos = eleicao.getTotalVotosValidos(cargo, turno);
        int brancos = cargo.getVotosBrancos(turno);
        int nulos = cargo.getVotosNulos(turno);
        ArrayList<Candidato> ranking = eleicao.getCandidatosPorVotos(cargo, turno);
        sb.append("CARGO: " + cargo.getNome() + " - " + turno + "o turno\n\n");
        sb.append(String.format("%-6s %-18s %6s %10s\n", "No", "Candidato", "Votos", "% válidos"));
        sb.append("--------------------------------------------\n");
        for (Candidato c : ranking) {
            sb.append(String.format("%-6s %-18s %6d %9.1f%%\n", c.getNumero(), c.getNome(),
                    c.getVotos(turno), percentual(c.getVotos(turno), validos)));

        }
        sb.append("--------------------------------------------\n");
        sb.append(String.format("%-25s %6d\n", "Votos válidos", validos));
        sb.append(String.format("%-25s %6d\n", "Brancos", brancos));
        sb.append(String.format("%-25s %6d\n", "Nulos", nulos));
        sb.append(String.format("%-25s %6d\n", "TOTAL", validos + brancos + nulos));
        sb.append("\nSituação: " + gerarSituacao(cargo, turno, ranking, validos));
        return sb.toString();
    }

    private String gerarSituacao(Cargo cargo, int turno, ArrayList<Candidato> ranking, int validos) {
        if (validos == 0) {
            return "nenhum voto válido registrado.";
        }
        if (cargo.admiteSegundoTurno() && turno == 1) {
            if (cargo.isSegundoTurno()) {
                return "SEGUNDO TURNO entre " + ranking.get(0).getNome()
                        + " e " + ranking.get(1).getNome() + ".";
            }
            return "ELEITO no 1o turno: " + ranking.get(0).getNome() + ".";
        }
        if (cargo.admiteSegundoTurno()) { // 2o turno
            if (ranking.get(0).getVotos(2) == ranking.get(1).getVotos(2)) {
                return "EMPATE (o desempate não foi implementado).";
            }
            return "ELEITO no 2o turno: " + ranking.get(0).getNome() + ".";
        }
        ArrayList<Candidato> eleitos = eleicao.getEleitos(cargo);
        if (eleitos.isEmpty()) {
            return "nenhum eleito definido (empate ou sem votos).";
        }
        return "ELEITOS (critério simplificado: mais votados): " + nomes(eleitos) + ".";
    }

    public String gerarTextoCompleto() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("URNA ELETRÔNICA - RELATÓRIO DE APURAÇÃO\n");
        sb.append("Gerado em: " + LocalDateTime.now().format(formato) + "\n");
        sb.append("Situação da eleição: " + eleicao.getDescricaoFase() + "\n");
        sb.append("==========================================\n\n");
        for (int turno = 1; turno <= 2; turno++) {
            if (!eleicao.isTurnoEncerrado(turno)) {
                continue; // turno que ainda não terminou não tem relatório
            }
            sb.append("########## " + turno + "o TURNO ##########\n\n");
            for (Cargo cargo : eleicao.getCargosDoTurno(turno)) {
                sb.append(gerarTexto(cargo, turno));
                sb.append("\n\n------------------------------------------\n\n");
            }
        }
        sb.append("RESUMO DA ELEIÇÃO\n");
        for (Cargo cargo : eleicao.getCargos()) {
            sb.append(String.format("%-18s", cargo.getNome()) + " -> " + resumir(cargo) + "\n");
        }
        sb.append("\nFim do relatório\n");
        return sb.toString();
    }

    private String resumir(Cargo cargo) {
        ArrayList<Candidato> eleitos = eleicao.getEleitos(cargo);
        if (!eleitos.isEmpty()) {
            return nomes(eleitos);
        }
        if (cargo.isSegundoTurno() && !eleicao.isTurnoEncerrado(2)) {
            return "2o turno pendente";
        }
        return "sem eleito definido";
    }

    private String nomes(ArrayList<Candidato> lista) {
        String texto = "";
        for (Candidato c : lista) {
            if (!texto.isEmpty()) {
                texto += ", ";
            }
            texto += c.getNome();
        }
        return texto;
    }

    public void salvar(File arquivo) throws IOException {
        String texto = gerarTextoCompleto().replace("\n", System.lineSeparator());
        Files.write(arquivo.toPath(), texto.getBytes(StandardCharsets.UTF_8));
    }

    private double percentual(int parte, int total) {
        if (total == 0) {
            return 0.0; // evita divisão por zero
        }
        return parte * 100.0 / total;
    }
}
