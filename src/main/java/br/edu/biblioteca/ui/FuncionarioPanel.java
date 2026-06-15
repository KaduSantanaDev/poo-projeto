package br.edu.biblioteca.ui;

import br.edu.biblioteca.dao.FuncionarioDAO;
import br.edu.biblioteca.model.Funcionario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class FuncionarioPanel extends JPanel {

    private final FuncionarioDAO dao = new FuncionarioDAO();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nome", "CPF", "Cargo", "Salário", "E-mail", "Telefone", "Admissão"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabela = new JTable(modelo);

    private final JTextField tfNome = new JTextField(20);
    private final JTextField tfCpf = new JTextField(14);
    private final JTextField tfCargo = new JTextField(14);
    private final JTextField tfSalario = new JTextField(10);
    private final JTextField tfEmail = new JTextField(20);
    private final JTextField tfTelefone = new JTextField(14);
    private final JTextField tfDataAdmissao = new JTextField(10);
    private Integer idSelecionado;

    public FuncionarioPanel() {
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
            tfNome.setText(str(modelo.getValueAt(row, 1)));
            tfCpf.setText(str(modelo.getValueAt(row, 2)));
            tfCargo.setText(str(modelo.getValueAt(row, 3)));
            tfSalario.setText(str(modelo.getValueAt(row, 4)));
            tfEmail.setText(str(modelo.getValueAt(row, 5)));
            tfTelefone.setText(str(modelo.getValueAt(row, 6)));
            tfDataAdmissao.setText(str(modelo.getValueAt(row, 7)));
        });
        recarregar();
    }

    private static String str(Object o) { return o == null ? "" : o.toString(); }

    private JPanel criarFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Dados do funcionário"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 5, 3, 5);
        g.anchor = GridBagConstraints.WEST;
        int linha = 0;
        LeitorPanel.addPar(p, g, linha++, "Nome:", tfNome, "Cargo:", tfCargo);
        LeitorPanel.addPar(p, g, linha++, "CPF:", tfCpf, "Salário:", tfSalario);
        LeitorPanel.addPar(p, g, linha++, "E-mail:", tfEmail, "Telefone:", tfTelefone);
        LeitorPanel.addPar(p, g, linha++, "Admissão (yyyy-MM-dd):", tfDataAdmissao, " ", new JLabel());
        return p;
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
        UIUtils.executar(this, "Erro ao salvar funcionário", () -> {
            Funcionario f = new Funcionario();
            if (idSelecionado != null) f.setId(idSelecionado);
            f.setNome(UIUtils.obrigatorio(tfNome.getText(), "Nome"));
            f.setCpf(UIUtils.obrigatorio(tfCpf.getText(), "CPF"));
            f.setCargo(UIUtils.obrigatorio(tfCargo.getText(), "Cargo"));
            f.setEmail(tfEmail.getText().trim());
            f.setTelefone(tfTelefone.getText().trim());

            try {
                f.setSalario(tfSalario.getText().isBlank()
                        ? BigDecimal.ZERO
                        : new BigDecimal(tfSalario.getText().trim().replace(",", ".")));
            } catch (NumberFormatException ex) {
                throw new br.edu.biblioteca.exception.RegraNegocioException(
                        "Salário inválido. Use número com ponto decimal (ex.: 3500.00).");
            }
            LocalDate admissao = tfDataAdmissao.getText().isBlank()
                    ? LocalDate.now()
                    : UIUtils.parseData(tfDataAdmissao.getText(), "Data de admissão");
            f.setDataAdmissao(admissao);

            if (idSelecionado == null) dao.inserir(f); else dao.atualizar(f);
            limpar();
            recarregar();
        });
    }

    private void remover() {
        if (idSelecionado == null) {
            UIUtils.mostrarInfo(this, "Selecione um funcionário na tabela.");
            return;
        }
        if (!UIUtils.confirmar(this, "Remover este funcionário?")) return;
        UIUtils.executar(this, "Erro ao remover funcionário", () -> {
            dao.remover(idSelecionado);
            limpar();
            recarregar();
        });
    }

    private void limpar() {
        idSelecionado = null;
        tfNome.setText(""); tfCpf.setText(""); tfCargo.setText("");
        tfSalario.setText(""); tfEmail.setText(""); tfTelefone.setText("");
        tfDataAdmissao.setText("");
        tabela.clearSelection();
    }

    private void recarregar() {
        UIUtils.executar(this, "Erro ao listar funcionários", () -> {
            List<Funcionario> lista = dao.listar();
            modelo.setRowCount(0);
            for (Funcionario f : lista) {
                modelo.addRow(new Object[]{
                        f.getId(), f.getNome(), f.getCpf(), f.getCargo(),
                        f.getSalario(), f.getEmail(), f.getTelefone(),
                        f.getDataAdmissao() != null ? f.getDataAdmissao().toString() : ""
                });
            }
        });
    }
}
