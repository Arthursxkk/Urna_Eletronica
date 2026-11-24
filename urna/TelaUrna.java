package urna;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.net.URL;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;

public class TelaUrna extends JFrame {

    private static final Color CINZA = new Color(60, 60, 60);
    private static final int LARGURA_FOTO = 120;
    private static final int ALTURA_FOTO = 160;
    private static final int MAX_DIGITOS = 5;

    // Dados da eleição (recebidos da tela inicial)
    private Eleicao eleicao;

    // Cargos que o eleitor vai votar neste turno, em ordem
    private ArrayList<Cargo> cargosDoTurno;
    private int indiceCargo;
    private Cargo cargoAtual;

    // Estado do voto que está sendo digitado
    private String numeroDigitado;
    private boolean votoBranco;
    private Candidato candidatoAtual;

    // Componentes do visor
    private JLabel lbSeuVoto, lbCargo;
    private JLabel[] lbDigitos;
    private JLabel lbNome, lbPartido, lbAviso, lbFoto;
    private JPanel painelDisplay, painelDigitos, painelFoto, painelCentro;

    // Componentes do teclado
    private JPanel painelTeclado, painelNumeros, painelAcoes;
    private JButton[] btNumeros;
    private JButton btBranco, btCorrige, btConfirma;

    public TelaUrna(Eleicao eleicao) {
        this.eleicao = eleicao;
        cargosDoTurno = eleicao.getCargosDoTurno(eleicao.getTurnoAtual());
        indiceCargo = 0;
        numeroDigitado = "";
        votoBranco = false;
        candidatoAtual = null;
        cargoAtual = cargosDoTurno.get(indiceCargo);

        setLayout(new BorderLayout());

        // VISOR
        lbSeuVoto = new JLabel("");
        lbSeuVoto.setFont(new Font("Arial", Font.PLAIN, 14));

        lbCargo = new JLabel("");
        lbCargo.setFont(new Font("Arial", Font.BOLD, 26));

        lbDigitos = new JLabel[MAX_DIGITOS];
        for (int i = 0; i < MAX_DIGITOS; i++) {
            lbDigitos[i] = criarLabelDigito();
        }

        lbNome = new JLabel("");
        lbNome.setFont(new Font("Arial", Font.BOLD, 18));

        lbPartido = new JLabel("");
        lbPartido.setFont(new Font("Arial", Font.PLAIN, 16));

        lbAviso = new JLabel("");
        lbAviso.setFont(new Font("Arial", Font.PLAIN, 12));

        painelDigitos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelDigitos.setBackground(Color.WHITE);
        for (int i = 0; i < MAX_DIGITOS; i++) {
            painelDigitos.add(lbDigitos[i]);
        }

        painelDisplay = new JPanel(new GridLayout(6, 1));
        painelDisplay.setBackground(Color.WHITE);
        painelDisplay.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        painelDisplay.add(lbSeuVoto);
        painelDisplay.add(lbCargo);
        painelDisplay.add(painelDigitos);
        painelDisplay.add(lbNome);
        painelDisplay.add(lbPartido);
        painelDisplay.add(lbAviso);

        // FOTO DO CANDIDATO
        lbFoto = new JLabel("", JLabel.CENTER);
        lbFoto.setPreferredSize(new Dimension(LARGURA_FOTO, ALTURA_FOTO));
        lbFoto.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        lbFoto.setFont(new Font("Arial", Font.BOLD, 12));

        painelFoto = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
        painelFoto.setBackground(Color.WHITE);
        painelFoto.setPreferredSize(new Dimension(LARGURA_FOTO + 30, ALTURA_FOTO + 50));
        painelFoto.add(lbFoto);

        painelCentro = new JPanel(new BorderLayout());
        painelCentro.add(painelDisplay, BorderLayout.CENTER);
        painelCentro.add(painelFoto, BorderLayout.EAST);

        // TECLADO NUMÉRICO
        btNumeros = new JButton[10];

        painelNumeros = new JPanel(new GridLayout(4, 3, 6, 6));
        painelNumeros.setBackground(CINZA);

        for (int i = 1; i <= 9; i++) {
            btNumeros[i] = criarBotaoNumero(i);
            painelNumeros.add(btNumeros[i]);
        }
        btNumeros[0] = criarBotaoNumero(0);
        painelNumeros.add(new JLabel("")); // espaço vazio à esquerda do 0
        painelNumeros.add(btNumeros[0]);
        painelNumeros.add(new JLabel("")); // espaço vazio à direita do 0

        // BOTÕES DE AÇÃO
        btBranco = new JButton("BRANCO");
        btCorrige = new JButton("CORRIGE");
        btConfirma = new JButton("CONFIRMA");

        configurarBotaoAcao(btBranco, Color.WHITE, Color.BLACK);
        configurarBotaoAcao(btCorrige, new Color(255, 140, 0), Color.BLACK);
        configurarBotaoAcao(btConfirma, new Color(0, 160, 0), Color.WHITE);

        painelAcoes = new JPanel(new GridLayout(1, 3, 6, 6));
        painelAcoes.setBackground(CINZA);
        painelAcoes.add(btBranco);
        painelAcoes.add(btCorrige);
        painelAcoes.add(btConfirma);

        painelTeclado = new JPanel(new BorderLayout(0, 10));
        painelTeclado.setBackground(CINZA);
        painelTeclado.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        painelTeclado.setPreferredSize(new Dimension(340, 400));
        painelTeclado.add(painelNumeros, BorderLayout.CENTER);
        painelTeclado.add(painelAcoes, BorderLayout.SOUTH);

        // EVENTOS
        btBranco.addActionListener(e -> votarBranco());
        btCorrige.addActionListener(e -> reiniciar());
        btConfirma.addActionListener(e -> confirmar());

        // MONTAGEM DA TELA
        add(painelCentro, BorderLayout.CENTER);
        add(painelTeclado, BorderLayout.EAST);

        reiniciar(); // deixa o visor no estado inicial

        setTitle("Urna Eletrônica");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(960, 460);
        setResizable(false);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel criarLabelDigito() {
        JLabel label = new JLabel("", JLabel.CENTER);
        label.setPreferredSize(new Dimension(45, 55));
        label.setFont(new Font("Arial", Font.BOLD, 30));
        label.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        return label;
    }

    private JButton criarBotaoNumero(int numero) {
        String digito = String.valueOf(numero);
        JButton botao = new JButton(digito);
        botao.setFont(new Font("Arial", Font.BOLD, 20));
        botao.setBackground(Color.BLACK);
        botao.setForeground(Color.WHITE);
        botao.setOpaque(true);
        botao.setBorderPainted(false);
        botao.addActionListener(e -> digitar(digito));
        return botao;
    }

    private void configurarBotaoAcao(JButton botao, Color fundo, Color texto) {
        botao.setBackground(fundo);
        botao.setForeground(texto);
        botao.setOpaque(true);
        botao.setBorderPainted(false);
        botao.setFont(new Font("Arial", Font.BOLD, 11));
        botao.setMargin(new Insets(0, 0, 0, 0));
        botao.setPreferredSize(new Dimension(95, 45));
    }

    private ImageIcon carregarFoto(String caminho) {
        if (caminho == null) {
            return null;
        }
        URL url = getClass().getResource(caminho);
        if (url == null) {
            return null; // arquivo não encontrado dentro do projeto
        }
        ImageIcon original = new ImageIcon(url);
        Image reduzida = original.getImage().getScaledInstance(
                LARGURA_FOTO, ALTURA_FOTO, Image.SCALE_SMOOTH);
        return new ImageIcon(reduzida);
    }

    private void mostrarFoto(Candidato candidato) {
        ImageIcon icone = carregarFoto(candidato.getCaminhoFoto());
        if (icone != null) {
            lbFoto.setIcon(icone);
            lbFoto.setText("");
        } else {
            lbFoto.setIcon(null);
            lbFoto.setText("SEM FOTO");
        }
        lbFoto.setVisible(true);
    }

    private void digitar(String digito) {
        if (votoBranco || numeroDigitado.length() >= cargoAtual.getDigitos()) {
            return; // ignora o clique
        }
        numeroDigitado += digito;
        atualizarDisplay();
    }

    private void votarBranco() {
        if (numeroDigitado.length() > 0) {
            lbAviso.setText("Para votar em BRANCO, aperte CORRIGE antes.");
            return;
        }
        votoBranco = true;
        atualizarDisplay();
    }

    private void atualizarDisplay() {
        // 1) Mostra os dígitos já digitados nas caixinhas
        for (int i = 0; i < MAX_DIGITOS; i++) {
            lbDigitos[i].setText("");
            if (i < numeroDigitado.length()) {
                lbDigitos[i].setText(numeroDigitado.substring(i, i + 1));
            }
        }

        // 2) Limpa as informações do candidato
        candidatoAtual = null;
        lbNome.setText("");
        lbPartido.setText("");
        lbAviso.setText("");
        lbFoto.setVisible(false);

        // 3) Preenche conforme a situação atual
        if (votoBranco) {
            lbNome.setText("VOTO EM BRANCO");
            lbAviso.setText("Aperte CONFIRMA para confirmar ou CORRIGE para refazer.");
        } else if (numeroDigitado.length() == cargoAtual.getDigitos()) {
            candidatoAtual = eleicao.buscarCandidato(cargoAtual, numeroDigitado);
            if (candidatoAtual != null) {
                lbNome.setText("Nome: " + candidatoAtual.getNome());
                lbPartido.setText("Partido: " + candidatoAtual.getPartido());
                mostrarFoto(candidatoAtual);
                lbAviso.setText("Aperte CONFIRMA para confirmar ou CORRIGE para refazer.");
            } else {
                lbNome.setText("NÚMERO ERRADO");
                lbPartido.setText("VOTO NULO");
                lbAviso.setText("Aperte CONFIRMA para confirmar ou CORRIGE para refazer.");
            }
        }
    }

    private void confirmar() {
        if (!eleicao.isVotacaoAberta()) {
            JOptionPane.showMessageDialog(this, "A votação foi encerrada.");
            dispose();
            return;
        }

        if (votoBranco) {
            eleicao.registrarBranco(cargoAtual);
        } else if (numeroDigitado.length() < cargoAtual.getDigitos()) {
            lbAviso.setText("Digite os " + cargoAtual.getDigitos() + " números ou aperte BRANCO.");
            return; // voto incompleto: não registra nada
        } else if (candidatoAtual != null) {
            eleicao.registrarVoto(candidatoAtual);
        } else {
            eleicao.registrarNulo(cargoAtual);
        }

        if (indiceCargo < cargosDoTurno.size() - 1) {
            indiceCargo++;
            reiniciar(); // vai para o próximo cargo
        } else {
            mostrarFim(); // era o último cargo
        }
    }

    private void mostrarFim() {
        habilitarTeclado(false);
        Toolkit.getDefaultToolkit().beep();

        lbSeuVoto.setText("");
        lbCargo.setText("FIM");
        painelDigitos.setVisible(false);
        lbFoto.setVisible(false);
        lbNome.setText("");
        lbPartido.setText("");
        lbAviso.setText("Obrigado por votar!");

        Timer temporizador = new Timer(2500, e -> proximoEleitor());
        temporizador.setRepeats(false);
        temporizador.start();
    }

    private void proximoEleitor() {
        indiceCargo = 0;
        reiniciar();
    }

    private void reiniciar() {
        cargoAtual = cargosDoTurno.get(indiceCargo);
        numeroDigitado = "";
        votoBranco = false;
        candidatoAtual = null;

        lbSeuVoto.setText("SEU VOTO PARA (" + eleicao.getTurnoAtual() + "º turno)");
        lbCargo.setText(cargoAtual.getNome().toUpperCase());
        painelDigitos.setVisible(true);

        for (int i = 0; i < MAX_DIGITOS; i++) {
            lbDigitos[i].setVisible(i < cargoAtual.getDigitos());
        }

        atualizarDisplay();
        habilitarTeclado(true);
    }

    private void habilitarTeclado(boolean ativo) {
        for (JButton botao : btNumeros) {
            botao.setEnabled(ativo);
        }
        btBranco.setEnabled(ativo);
        btCorrige.setEnabled(ativo);
        btConfirma.setEnabled(ativo);
    }
}