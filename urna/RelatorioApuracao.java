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

    public String gerarTexto() {
        StringBuilder sb = new StringBuilder();
        int total = eleicao.getTotalGeral();
        ArrayList<Candidato> ordenados = eleicao.getCandidatosPorVotos();
        sb.append(String.format("%-4s %-18s %6s %8s\n", "No", "Candidato", "Votos", "%"));
        sb.append("------------------------------------------\n");
        for (Candidato c : ordenados) {
            sb.append(String.format("%-4s %-18s %6d %7.1f%%\n", c.getNumero(),
                    c.getNome(), c.getVotos(), percentual(c.getVotos(), total)));

        }
        sb.append("------------------------------------------\n");
        sb.append(String.format("%-4s %-18s %6d %7.1f%%\n", "", "Brancos",
                eleicao.getVotosBrancos(), percentual(eleicao.getVotosBrancos(), total)));
        sb.append(String.format("%-4s %-18s %6d %7.1f%%\n", "", "Nulos",
                eleicao.getVotosNulos(), percentual(eleicao.getVotosNulos(), total)));
        sb.append(String.format("%-4s %-18s %6d\n", "", "TOTAL", total));
        sb.append("\n");
        if (eleicao.getTotalVotosCandidatos() == 0) {
            sb.append("Nenhum voto válido registrado até o momento.");
        } else if (ordenados.size() > 1
                && ordenados.get(0).getVotos() == ordenados.get(1).getVotos()) {
            sb.append("EMPATE entre os primeiros colocados.");
        } else {
            sb.append("Candidato mais votado: " + ordenados.get(0).getNome());
        }
        return sb.toString();
    }

    public String gerarTextoCompleto() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("URNA ELETRÔNICA - RELATÓRIO DE APURAÇÃO\n");
        sb.append("Gerado em: " + LocalDateTime.now().format(formato) + "\n");
        sb.append("==========================================\n\n");
        sb.append(gerarTexto());
        sb.append("\n\n==========================================\n");
        sb.append("Fim do relatório\n");
        return sb.toString();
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
