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
import javax.swing.JPanel;

public class TelaSobre extends JFrame {

    private JLabel lbTitulo, lbAutor, lbTurma, lbEscola, lbProfessor, lbData;
    private JPanel painelTitulo, painelDados, painelRodape;
    private JButton btFechar;

    public TelaSobre() {

        setLayout(new BorderLayout());

        // Criação dos componentes (troque os textos pelos SEUS dados)
        lbTitulo = new JLabel("Urna Eletrônica - Simulador", JLabel.CENTER);
        lbTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        lbTitulo.setForeground(Color.WHITE);

        lbAutor = new JLabel("Desenvolvido por: Nome do Aluno");
        lbTurma = new JLabel("Turma: 2º ano - Curso Técnico em ...");
        lbEscola = new JLabel("Escola: Nome da Escola");
        lbProfessor = new JLabel("Professor(a): Nome do Professor");
        lbData = new JLabel("Data: 00/00/0000");

        btFechar = new JButton("Fechar");

        // Montagem dos painéis
        painelTitulo = new JPanel(new FlowLayout());
        painelTitulo.setBackground(new Color(0, 90, 60));
        painelTitulo.add(lbTitulo);

        painelDados = new JPanel(new GridLayout(0, 1, 5, 5));
        painelDados.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        painelDados.add(lbAutor);
        painelDados.add(lbTurma);
        painelDados.add(lbEscola);
        painelDados.add(lbProfessor);
        painelDados.add(lbData);

        painelRodape = new JPanel(new FlowLayout());
        painelRodape.add(btFechar);

        // Adicionando os painéis à tela
        add(painelTitulo, BorderLayout.NORTH);
        add(painelDados, BorderLayout.CENTER);
        add(painelRodape, BorderLayout.SOUTH);

        // Evento do botão: dispose() fecha SÓ esta janela
        btFechar.addActionListener(e -> dispose());

        setTitle("Sobre");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(420, 320);
        setLocationRelativeTo(null);
        setVisible(true);

    }
}
