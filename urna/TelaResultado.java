package urna;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class TelaResultado extends JFrame {

    private Eleicao eleicao;

    private JLabel lbTitulo;
    private JTextArea areaResultado;
    private JScrollPane rolagem;
    private JPanel painelTitulo, painelBotoes;
    private JButton btAtualizar, btFechar;

    public TelaResultado(Eleicao eleicao) {

        this.eleicao = eleicao;

        setLayout(new BorderLayout());

        lbTitulo = new JLabel("RESULTADO DA APURAÇÃO", JLabel.CENTER);
        lbTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        lbTitulo.setForeground(Color.WHITE);

        painelTitulo = new JPanel(new FlowLayout());
        painelTitulo.setBackground(new Color(0, 90, 60));
        painelTitulo.add(lbTitulo);

        areaResultado = new JTextArea();
        areaResultado.setEditable(false);
        areaResultado.setFont(new Font("Monospaced", Font.PLAIN, 14));
        rolagem = new JScrollPane(areaResultado);

        btAtualizar = new JButton("Atualizar");
        btFechar = new JButton("Fechar");

        painelBotoes = new JPanel(new FlowLayout());
        painelBotoes.add(btAtualizar);
        painelBotoes.add(btFechar);

        btAtualizar.addActionListener(e -> atualizar());
        btFechar.addActionListener(e -> dispose());

        add(painelTitulo, BorderLayout.NORTH);
        add(rolagem, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);

        atualizar();   // preenche a área de texto pela primeira vez

        setTitle("Resultado da Apuração");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(560, 420);
        setLocationRelativeTo(null);
        setVisible(true);

    }

    private void atualizar() {
        areaResultado.setText(montarRelatorio());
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
}
