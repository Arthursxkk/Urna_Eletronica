package urna;

import java.awt.BorderLayout;
import java.awt.Color;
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
import javax.swing.SwingUtilities;

public class TelaInicial extends JFrame {

    // Os dados da eleição pertencem à tela inicial e são
    // repassados para as outras telas pelo construtor
    private Eleicao eleicao;

    // Referências para impedir janelas duplicadas
    private TelaUrna telaUrna;
    private TelaResultado telaResultado;
    private TelaSobre telaSobre;

    private JLabel lbTitulo, lbSubtitulo;
    private JPanel painelTopo, painelBotoes;
    private JButton btVotar, btResultado, btSobre, btSair;

    private JMenuBar barraMenu;
    private JMenu menuArquivo, menuAjuda;
    private JMenuItem itemSair, itemSobre;

    public TelaInicial() {

        eleicao = new Eleicao();

        setLayout(new BorderLayout());

        // ---------- TOPO ---------
        lbTitulo = new JLabel("URNA ELETRÔNICA", JLabel.CENTER);
        lbTitulo.setFont(new Font("Arial", Font.BOLD, 28));
        lbTitulo.setForeground(Color.WHITE);

        lbSubtitulo = new JLabel("Simulador de votação", JLabel.CENTER);
        lbSubtitulo.setFont(new Font("Arial", Font.PLAIN, 14));
        lbSubtitulo.setForeground(Color.YELLOW);

        painelTopo = new JPanel(new GridLayout(2, 1));
        painelTopo.setBackground(new Color(0, 90, 60));
        painelTopo.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        painelTopo.add(lbTitulo);
        painelTopo.add(lbSubtitulo);

        // ---------- BOTÕES ---------
        btVotar = new JButton("Iniciar votação");
        btResultado = new JButton("Ver resultado da apuração");
        btSobre = new JButton("Sobre");
        btSair = new JButton("Sair");

        btVotar.setFont(new Font("Arial", Font.BOLD, 16));
        btResultado.setFont(new Font("Arial", Font.BOLD, 16));
        btSobre.setFont(new Font("Arial", Font.BOLD, 16));
        btSair.setFont(new Font("Arial", Font.BOLD, 16));
        painelBotoes = new JPanel(new GridLayout(4, 1, 0, 12));
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(25, 70, 25, 70));
        painelBotoes.add(btVotar);
        painelBotoes.add(btResultado);
        painelBotoes.add(btSobre);
        painelBotoes.add(btSair);

        // ---------- MENU ---------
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

        // ---------- EVENTOS ---------
        btVotar.addActionListener(e -> abrirUrna());
        btResultado.addActionListener(e -> abrirResultado());
        btSobre.addActionListener(e -> abrirSobre());
        btSair.addActionListener(e -> sair());
        itemSobre.addActionListener(e -> abrirSobre());
        itemSair.addActionListener(e -> sair());

        add(painelTopo, BorderLayout.NORTH);
        add(painelBotoes, BorderLayout.CENTER);

        setTitle("Urna Eletrônica");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 440);
        setLocationRelativeTo(null);
        setVisible(true);

    }

    private void abrirUrna() {
        if (telaUrna == null || !telaUrna.isDisplayable()) {
            telaUrna = new TelaUrna(eleicao);
        } else {
            telaUrna.toFront();
        }
    }

    private void abrirResultado() {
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
        SwingUtilities.invokeLater(() -> new TelaInicial());
    }
}
