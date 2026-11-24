package urna;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;

public class TelaResultado extends JFrame {

    private Eleicao eleicao;
    private RelatorioApuracao relatorio;

    private JLabel lbTitulo, lbTurno, lbCargo;
    private JComboBox<String> cbTurno, cbCargo;
    private JTabbedPane abas;
    private JTextArea areaResultado;
    private JScrollPane rolagem;
    private PainelGraficoBarras graficoBarras;
    private PainelGraficoPizza graficoPizza;
    private JPanel painelNorte, painelTitulo, painelFiltros, painelBotoes;
    private JButton btSalvar, btAtualizar, btFechar;

    public TelaResultado(Eleicao eleicao) {
        this.eleicao = eleicao;
        relatorio = new RelatorioApuracao(eleicao);

        setLayout(new BorderLayout());

        // CABEÇALHO
        lbTitulo = new JLabel("RESULTADO DA APURAÇÃO", JLabel.CENTER);
        lbTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        lbTitulo.setForeground(Color.WHITE);

        painelTitulo = new JPanel(new FlowLayout());
        painelTitulo.setBackground(new Color(0, 90, 60));
        painelTitulo.add(lbTitulo);

        // FILTROS: TURNO E CARGO
        lbTurno = new JLabel("Turno:");
        lbCargo = new JLabel("Cargo:");
        cbTurno = new JComboBox<String>();
        cbCargo = new JComboBox<String>();

        cbTurno.addItem("1º turno");
        if (eleicao.isTurnoEncerrado(2)) {
            cbTurno.addItem("2º turno");
        }
        carregarCargos();

        painelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        painelFiltros.add(lbTurno);
        painelFiltros.add(cbTurno);
        painelFiltros.add(lbCargo);
        painelFiltros.add(cbCargo);

        painelNorte = new JPanel(new BorderLayout());
        painelNorte.add(painelTitulo, BorderLayout.NORTH);
        painelNorte.add(painelFiltros, BorderLayout.SOUTH);

        // ABA 1: TABELA
        areaResultado = new JTextArea();
        areaResultado.setEditable(false);
        areaResultado.setFont(new Font("Monospaced", Font.PLAIN, 14));
        rolagem = new JScrollPane(areaResultado);

        // ABAS 2 E 3: GRÁFICOS
        graficoBarras = new PainelGraficoBarras();
        graficoPizza = new PainelGraficoPizza();

        abas = new JTabbedPane();
        abas.addTab("Tabela", rolagem);
        abas.addTab("Gráfico de barras", graficoBarras);
        abas.addTab("Gráfico de pizza", graficoPizza);

        // BOTÕES
        btSalvar = new JButton("Salvar apuração (.txt)");
        btAtualizar = new JButton("Atualizar");
        btFechar = new JButton("Fechar");

        painelBotoes = new JPanel(new FlowLayout());
        painelBotoes.add(btSalvar);
        painelBotoes.add(btAtualizar);
        painelBotoes.add(btFechar);

        // EVENTOS (ligados somente após preencher os combos)
        cbTurno.addActionListener(e -> {
            carregarCargos();
            atualizar();
        });
        cbCargo.addActionListener(e -> atualizar());
        btSalvar.addActionListener(e -> salvarArquivo());
        btAtualizar.addActionListener(e -> atualizar());
        btFechar.addActionListener(e -> dispose());

        // MONTAGEM DA JANELA
        add(painelNorte, BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);

        atualizar(); // preenche a tabela e os gráficos pela primeira vez

        setTitle("Resultado da Apuração");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(720, 560);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private int getTurnoSelecionado() {
        return cbTurno.getSelectedIndex() + 1;
    }

    private void carregarCargos() {
        cbCargo.removeAllItems();
        for (Cargo cargo : eleicao.getCargosDoTurno(getTurnoSelecionado())) {
            cbCargo.addItem(cargo.getNome());
        }
    }

    private void atualizar() {
        int turno = getTurnoSelecionado();
        int posicao = cbCargo.getSelectedIndex();
        if (posicao < 0) {
            return; // o combo de cargos ainda está sendo preenchido
        }

        Cargo cargo = eleicao.getCargosDoTurno(turno).get(posicao);
        areaResultado.setText(relatorio.gerarTexto(cargo, turno));

        String titulo = cargo.getNome() + " - " + turno + "º turno";
        graficoBarras.setTitulo(titulo);
        graficoBarras.setItens(eleicao.getItensApuracao(cargo, turno));
        graficoPizza.setTitulo(titulo);
        graficoPizza.setItens(eleicao.getItensApuracao(cargo, turno));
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

        try {
            relatorio.salvar(arquivo);
            JOptionPane.showMessageDialog(this,
                    "Apuração salva em:\n" + arquivo.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível salvar o arquivo:\n" + ex.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}