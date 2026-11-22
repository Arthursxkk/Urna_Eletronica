package urna;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File; // NOVO
import java.io.IOException; // NOVO
import java.time.LocalDateTime; // NOVO
import java.time.format.DateTimeFormatter; // NOVO
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JFileChooser; // NOVO
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane; // NOVO
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane; // NOVO
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter; // NOVO

public class TelaResultado extends JFrame {

    private Eleicao eleicao;
    private RelatorioApuracao relatorio;
    private JLabel lbTitulo;
    private JTabbedPane abas; // NOVO
    private JTextArea areaResultado;
    private JScrollPane rolagem;
    private PainelGraficoBarras graficoBarras; // NOVO
    private PainelGraficoPizza graficoPizza; // NOVO
    private JPanel painelTitulo, painelBotoes;
    private JButton btSalvar, btAtualizar, btFechar;

    public TelaResultado(Eleicao eleicao) {
        this.eleicao = eleicao;
        relatorio = new RelatorioApuracao(eleicao); // NOVO
        setLayout(new BorderLayout());
        lbTitulo = new JLabel("RESULTADO DA APURAÇÃO", JLabel.CENTER);
        lbTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        lbTitulo.setForeground(Color.WHITE);
        painelTitulo = new JPanel(new FlowLayout());
        painelTitulo.setBackground(new Color(0, 90, 60));
        painelTitulo.add(lbTitulo);
// ---------- ABA 1: TABELA ----------
        areaResultado = new JTextArea();
        areaResultado.setEditable(false);
        areaResultado.setFont(new Font("Monospaced", Font.PLAIN, 14));
        rolagem = new JScrollPane(areaResultado);
// ---------- ABAS 2 E 3: GRÁFICOS ----------
        graficoBarras = new PainelGraficoBarras(); // NOVO
        graficoPizza = new PainelGraficoPizza(); // NOVO
        abas = new JTabbedPane(); // NOVO
        abas.addTab("Tabela", rolagem); // NOVO
        abas.addTab("Gráfico de barras", graficoBarras); // NOVO
        abas.addTab("Gráfico de pizza", graficoPizza); // NOVO
// ---------- BOTÕES ----------
        btSalvar = new JButton("Salvar apuração (.txt)"); // NOVO
        btAtualizar = new JButton("Atualizar");
        btFechar = new JButton("Fechar");
        painelBotoes = new JPanel(new FlowLayout());
        painelBotoes.add(btSalvar); // NOVO
        painelBotoes.add(btAtualizar);
        painelBotoes.add(btFechar);
        btSalvar.addActionListener(e -> salvarArquivo()); // NOVO
        btAtualizar.addActionListener(e -> atualizar());
        btFechar.addActionListener(e -> dispose());
        add(painelTitulo, BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER); // NOVO
        add(painelBotoes, BorderLayout.SOUTH);

        atualizar(); // preenche a tabela e os gráficos pela primeira vez
        setTitle("Resultado da Apuração");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(720, 560); // NOVO
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void atualizar() {
        areaResultado.setText(relatorio.gerarTexto()); // NOVO
        graficoBarras.setItens(eleicao.getItensApuracao()); // NOVO
        graficoPizza.setItens(eleicao.getItensApuracao()); // NOVO
    }

    private double percentual(int parte, int total) {
        if (total == 0) {
            return 0.0; // evita divisão por zero
        }
        return parte * 100.0 / total;
    }

    private String montarRelatorio() {

        StringBuilder sb = new StringBuilder();
        int total = eleicao.getTotalGeral();
        ArrayList<Candidato> ordenados = eleicao.getCandidatosPorVotos();

        sb.append(String.format("%-4s %-18s %6s %8s\n", "Nº", "Candidato", "Votos", "%"));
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

    private void salvarArquivo() {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Salvar apuração");
        seletor.setFileFilter(new FileNameExtensionFilter("Arquivo de texto (*.txt)", "txt"));
        String data = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        seletor.setSelectedFile(new File("apuracao_" + data + ".txt"));
        if (seletor.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return; // o usuário cancelou
        }
        File arquivo = seletor.getSelectedFile();
        if (!arquivo.getName().toLowerCase().endsWith(".txt")) {
            arquivo = new File(arquivo.getAbsolutePath() + ".txt");
        }
        if (arquivo.exists()) {
            int opcao = JOptionPane.showConfirmDialog(this,
                    "O arquivo já existe. Deseja substituí-lo?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (opcao != JOptionPane.YES_OPTION) {
                return;
            }
        }
    }
}
