package br.edu.biblioteca.ui;

import br.edu.biblioteca.dao.LeitorDAO;
import br.edu.biblioteca.model.Leitor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class LeitorPanel extends JPanel {

    private final LeitorDAO dao = new LeitorDAO();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nome", "CPF", "Matrícula", "E-mail", "Telefone", "Inscrição"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabela = new JTable(modelo);

    private final JTextField tfNome = new JTextField(20);
    private final JTextField tfCpf = new JTextField(14);
    private final JTextField tfMatricula = new JTextField(10);
    private final JTextField tfEmail = new JTextField(20);
    private final JTextField tfTelefone = new JTextField(14);
    private final JTextField tfDataInscricao = new JTextField(10);
    private Integer idSelecionado;

    public LeitorPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(criarFormulario(), BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(criarBotoes(), BorderLayout.SOUTH);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = tabela.getSelectedRow();
            if (row < 0) { limpar(); return; }
            idSelecionado    = (Integer) modelo.getValueAt(row, 0);
            tfNome.setText((String) modelo.getValueAt(row, 1));
            tfCpf.setText((String) modelo.getValueAt(row, 2));
            tfMatricula.setText((String) modelo.getValueAt(row, 3));
            tfEmail.setText((String) modelo.getValueAt(row, 4));
            tfTelefone.setText((String) modelo.getValueAt(row, 5));
            tfDataInscricao.setText((String) modelo.getValueAt(row, 6));
        });

        recarregar();
    }

    private JPanel criarFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Dados do leitor"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 5, 3, 5);
        g.anchor = GridBagConstraints.WEST;
        int linha = 0;
        addPar(p, g, linha++, "Nome:", tfNome, "Matrícula:", tfMatricula);
        addPar(p, g, linha++, "CPF:", tfCpf, "Telefone:", tfTelefone);
        addPar(p, g, linha++, "E-mail:", tfEmail, "Inscrição (yyyy-MM-dd):", tfDataInscricao);
        return p;
    }

    static void addPar(JPanel p, GridBagConstraints g, int linha,
                       String l1, JComponent c1, String l2, JComponent c2) {
        g.gridy = linha;
        g.gridx = 0; p.add(new JLabel(l1), g);
        g.gridx = 1; p.add(c1, g);
        g.gridx = 2; p.add(new JLabel(l2), g);
        g.gridx = 3; p.add(c2, g);
    }

    private JPanel criarBotoes() {
        JButton bNovo = new JButton("Novo");
        JButton bSalvar = new JButton("Salvar");
        JButton bRemover = new JButton("Remover");
        JButton bAtualizar = new JButton("Atualizar lista");

        bNovo.addActionListener(e -> limpar());
        bSalvar.addActionListener(e -> salvar());
        bRemover.addActionListener(e -> remover());
        bAtualizar.addActionListener(e -> recarregar());

        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.add(bNovo); p.add(bSalvar); p.add(bRemover); p.add(bAtualizar);
        return p;
    }

    private void salvar() {
        UIUtils.executar(this, "Erro ao salvar leitor", () -> {
            Leitor l = new Leitor();
            if (idSelecionado != null) l.setId(idSelecionado);
            l.setNome(UIUtils.obrigatorio(tfNome.getText(), "Nome"));
            l.setCpf(UIUtils.obrigatorio(tfCpf.getText(), "CPF"));
            l.setMatricula(UIUtils.obrigatorio(tfMatricula.getText(), "Matrícula"));
            l.setEmail(tfEmail.getText().trim());
            l.setTelefone(tfTelefone.getText().trim());
            LocalDate inscricao = tfDataInscricao.getText().isBlank()
                    ? LocalDate.now()
                    : UIUtils.parseData(tfDataInscricao.getText(), "Data de inscrição");
            l.setDataInscricao(inscricao);

            if (idSelecionado == null) dao.inserir(l); else dao.atualizar(l);
            limpar();
            recarregar();
        });
    }

    private void remover() {
        if (idSelecionado == null) {
            UIUtils.mostrarInfo(this, "Selecione um leitor na tabela.");
            return;
        }
        if (!UIUtils.confirmar(this, "Remover este leitor?")) return;
        UIUtils.executar(this, "Erro ao remover leitor", () -> {
            dao.remover(idSelecionado);
            limpar();
            recarregar();
        });
    }

    private void limpar() {
        idSelecionado = null;
        tfNome.setText(""); tfCpf.setText(""); tfMatricula.setText("");
        tfEmail.setText(""); tfTelefone.setText(""); tfDataInscricao.setText("");
        tabela.clearSelection();
    }

    private void recarregar() {
        UIUtils.executar(this, "Erro ao listar leitores", () -> {
            List<Leitor> leitores = dao.listar();
            modelo.setRowCount(0);
            for (Leitor l : leitores) {
                modelo.addRow(new Object[]{
                        l.getId(), l.getNome(), l.getCpf(), l.getMatricula(),
                        l.getEmail(), l.getTelefone(),
                        l.getDataInscricao() != null ? l.getDataInscricao().toString() : ""
                });
            }
        });
    }
}
