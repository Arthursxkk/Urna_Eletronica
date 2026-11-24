package urna;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;

public class TelaInicial extends JFrame {

    private static final String SENHA_MESARIO = "1234";

    // Os dados da eleição pertencem à tela inicial e são
    // repassados para as outras telas pelo construtor
    private Eleicao eleicao;

    // Referências para impedir janelas duplicadas
    private TelaUrna telaUrna;
    private TelaResultado telaResultado;
    private TelaSobre telaSobre;

    private JLabel lbTitulo, lbSubtitulo, lbStatus;
    private JPanel painelTopo, painelBotoes, painelStatus;
    private JButton btVotar, btResultado, btEncerrar, btSegundoTurno, btSobre, btSair;
    private JMenuBar barraMenu;
    private JMenu menuArquivo, menuAjuda;
    private JMenuItem itemSair, itemSobre;

    public TelaInicial() {
        eleicao = new Eleicao();
        setLayout(new BorderLayout());

        // TOPO
        lbTitulo = new JLabel("URNA ELETRÔNICA", JLabel.CENTER);
        lbTitulo.setFont(new Font("Arial", Font.BOLD, 28));
        lbTitulo.setForeground(Color.WHITE);

        lbSubtitulo = new JLabel("Simulador de eleição geral", JLabel.CENTER);
        lbSubtitulo.setFont(new Font("Arial", Font.PLAIN, 14));
        lbSubtitulo.setForeground(Color.YELLOW);

        painelTopo = new JPanel(new GridLayout(2, 1));
        painelTopo.setBackground(new Color(0, 90, 60));
        painelTopo.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        painelTopo.add(lbTitulo);
        painelTopo.add(lbSubtitulo);

        // BOTÕES
        btVotar = new JButton("Iniciar votação");
        btResultado = new JButton("Ver resultado da apuração");
        btEncerrar = new JButton("Encerrar votação (mesário)");
        btSegundoTurno = new JButton("Iniciar 2º turno (mesário)");
        btSobre = new JButton("Sobre");
        btSair = new JButton("Sair");

        btVotar.setFont(new Font("Arial", Font.BOLD, 16));
        btResultado.setFont(new Font("Arial", Font.BOLD, 16));
        btEncerrar.setFont(new Font("Arial", Font.BOLD, 16));
        btSegundoTurno.setFont(new Font("Arial", Font.BOLD, 16));
        btSobre.setFont(new Font("Arial", Font.BOLD, 16));
        btSair.setFont(new Font("Arial", Font.BOLD, 16));

        painelBotoes = new JPanel(new GridLayout(6, 1, 0, 10));
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(20, 70, 20, 70));
        painelBotoes.add(btVotar);
        painelBotoes.add(btResultado);
        painelBotoes.add(btEncerrar);
        painelBotoes.add(btSegundoTurno);
        painelBotoes.add(btSobre);
        painelBotoes.add(btSair);

        // STATUS DA ELEIÇÃO
        lbStatus = new JLabel("");
        lbStatus.setFont(new Font("Arial", Font.BOLD, 13));

        painelStatus = new JPanel(new FlowLayout());
        painelStatus.setBackground(new Color(255, 244, 200));
        painelStatus.add(lbStatus);

        // MENU
        barraMenu = new JMenuBar();
        menuArquivo = new JMenu("Arquivo");
        menuAjuda = new JMenu("Ajuda");
        itemSair = new JMenuItem("Sair");
        itemSobre = new JMenuItem("Sobre");

        menuArquivo.add(itemSair);
        menuAjuda.add(itemSobre);
        barraMenu.add(menuArquivo);
        barraMenu.add(menuAjuda);
        setJMenuBar(barraMenu);

        // EVENTOS
        btVotar.addActionListener(e -> abrirUrna());
        btResultado.addActionListener(e -> abrirResultado());
        btEncerrar.addActionListener(e -> encerrarVotacao());
        btSegundoTurno.addActionListener(e -> iniciarSegundoTurno());
        btSobre.addActionListener(e -> abrirSobre());
        btSair.addActionListener(e -> sair());
        itemSobre.addActionListener(e -> abrirSobre());
        itemSair.addActionListener(e -> sair());

        // MONTAGEM DA JANELA
        add(painelTopo, BorderLayout.NORTH);
        add(painelBotoes, BorderLayout.CENTER);
        add(painelStatus, BorderLayout.SOUTH);

        atualizarPainel();

        setTitle("Urna Eletrônica");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 600);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void atualizarPainel() {
        Fase fase = eleicao.getFase();
        lbStatus.setText(eleicao.getDescricaoFase());

        btVotar.setEnabled(eleicao.isVotacaoAberta());
        btResultado.setEnabled(eleicao.isTurnoEncerrado(1));
        btEncerrar.setEnabled(eleicao.isVotacaoAberta());
        btSegundoTurno.setEnabled(fase == Fase.AGUARDANDO_2_TURNO);

        if (fase == Fase.VOTACAO_2_TURNO) {
            btEncerrar.setText("Encerrar votação do 2º turno");
        } else {
            btEncerrar.setText("Encerrar votação do 1º turno");
        }
    }

    private boolean pedirSenhaMesario() {
        JPasswordField campo = new JPasswordField(10);
        int opcao = JOptionPane.showConfirmDialog(this, campo,
                "Senha do mesário", JOptionPane.OK_CANCEL_OPTION);

        if (opcao != JOptionPane.OK_OPTION) {
            return false;
        }
        if (new String(campo.getPassword()).equals(SENHA_MESARIO)) {
            return true;
        }

        JOptionPane.showMessageDialog(this, "Senha incorreta.",
                "Acesso negado", JOptionPane.ERROR_MESSAGE);
        return false;
    }

    private void encerrarVotacao() {
        if (!pedirSenhaMesario()) {
            return;
        }

        int opcao = JOptionPane.showConfirmDialog(this,
                "Encerrar a votação deste turno? Depois disso não será possível votar.",
                "Encerrar votação", JOptionPane.YES_NO_OPTION);

        if (opcao != JOptionPane.YES_OPTION) {
            return;
        }

        if (telaUrna != null && telaUrna.isDisplayable()) {
            telaUrna.dispose();
        }

        eleicao.encerrarVotacao();
        atualizarPainel();
        JOptionPane.showMessageDialog(this, montarAvisoEncerramento());
        abrirResultado();
    }

    private String montarAvisoEncerramento() {
        if (eleicao.getFase() == Fase.AGUARDANDO_2_TURNO) {
            String nomes = "";
            for (Cargo cargo : eleicao.getCargosDoTurno(2)) {
                if (!nomes.isEmpty()) {
                    nomes += " e ";
                }
                nomes += cargo.getNome();
            }
            return "1º turno encerrado.\nHaverá 2º turno para: " + nomes;
        }
        return "Votação encerrada. A eleição foi concluída.";
    }

    private void iniciarSegundoTurno() {
        if (!pedirSenhaMesario()) {
            return;
        }

        eleicao.iniciarSegundoTurno();

        if (telaResultado != null && telaResultado.isDisplayable()) {
            telaResultado.dispose();
        }

        atualizarPainel();
        JOptionPane.showMessageDialog(this, "2º turno iniciado. Os eleitores já podem votar.");
    }

    private void abrirUrna() {
        if (!eleicao.isVotacaoAberta()) {
            return;
        }
        if (telaUrna == null || !telaUrna.isDisplayable()) {
            telaUrna = new TelaUrna(eleicao);
        } else {
            telaUrna.toFront();
        }
    }

    private void abrirResultado() {
        if (!eleicao.isTurnoEncerrado(1)) {
            return;
        }
        if (telaResultado == null || !telaResultado.isDisplayable()) {
            telaResultado = new TelaResultado(eleicao);
        } else {
            telaResultado.toFront();
        }
    }

    private void abrirSobre() {
        if (telaSobre == null || !telaSobre.isDisplayable()) {
            telaSobre = new TelaSobre();
        } else {
            telaSobre.toFront();
        }
    }

    private void sair() {
        int opcao = JOptionPane.showConfirmDialog(this,
                "Deseja encerrar a urna? Os votos registrados serão perdidos.",
                "Sair", JOptionPane.YES_NO_OPTION);

        if (opcao == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        TelaInicial tela = new TelaInicial();
    }
}