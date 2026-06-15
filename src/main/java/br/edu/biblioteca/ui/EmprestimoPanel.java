package br.edu.biblioteca.ui;

import br.edu.biblioteca.dao.*;
import br.edu.biblioteca.exception.RegraNegocioException;
import br.edu.biblioteca.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class EmprestimoPanel extends JPanel {

    private final EmprestimoDAO dao = new EmprestimoDAO();
    private final LeitorDAO leitorDAO = new LeitorDAO();
    private final FuncionarioDAO funcionarioDAO = new FuncionarioDAO();
    private final CopiaDAO copiaDAO = new CopiaDAO();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Leitor", "Cópia", "Funcionário",
                         "Empréstimo", "Prev. devolução", "Devolvido em", "Multa"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabela = new JTable(modelo);

    private final JComboBox<Leitor> cbLeitor = new JComboBox<>();
    private final JComboBox<Copia> cbCopia = new JComboBox<>();
    private final JComboBox<Funcionario> cbFuncionario = new JComboBox<>();
    private final JTextField tfDataEmp = new JTextField(10);
    private final JTextField tfDataPrev = new JTextField(10);
    private Emprestimo selecionado;

    public EmprestimoPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(criarFormulario(), BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(criarBotoes(), BorderLayout.SOUTH);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = tabela.getSelectedRow();
            if (row < 0) return;
            int id = (int) modelo.getValueAt(row, 0);
            UIUtils.executar(this, "Erro ao carregar empréstimo", () -> {
                selecionado = dao.buscarPorId(id);
            });
        });

        carregarRelacionados();
        recarregar();
        tfDataEmp.setText(LocalDate.now().toString());
        tfDataPrev.setText(LocalDate.now().plusDays(14).toString());
    }

    private JPanel criarFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Novo empréstimo"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 5, 3, 5);
        g.anchor = GridBagConstraints.WEST;
        int l = 0;
        LeitorPanel.addPar(p, g, l++, "Leitor:", cbLeitor, "Cópia:", cbCopia);
        LeitorPanel.addPar(p, g, l++, "Funcionário:", cbFuncionario, " ", new JLabel());
        LeitorPanel.addPar(p, g, l++, "Data empréstimo:", tfDataEmp,
                                       "Devolução prevista:", tfDataPrev);
        return p;
    }

    private JPanel criarBotoes() {
        JButton bRegistrar = new JButton("Registrar empréstimo");
        JButton bDevolver = new JButton("Registrar devolução");
        JButton bRemover = new JButton("Remover");
        JButton bAtualizar = new JButton("Atualizar listas");

        bRegistrar.addActionListener(e -> registrar());
        bDevolver.addActionListener(e -> devolver());
        bRemover.addActionListener(e -> remover());
        bAtualizar.addActionListener(e -> { carregarRelacionados(); recarregar(); });

        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.add(bRegistrar); p.add(bDevolver); p.add(bRemover); p.add(bAtualizar);
        return p;
    }

    private void registrar() {
        UIUtils.executar(this, "Erro ao registrar empréstimo", () -> {
            Leitor l = (Leitor) cbLeitor.getSelectedItem();
            Copia c = (Copia) cbCopia.getSelectedItem();
            Funcionario f = (Funcionario) cbFuncionario.getSelectedItem();
            if (l == null) throw new RegraNegocioException("Selecione um leitor.");
            if (c == null) throw new RegraNegocioException("Selecione uma cópia disponível.");
            if (f == null) throw new RegraNegocioException("Selecione um funcionário.");
            if (c.getStatus() != StatusCopia.DISPONIVEL)
                throw new RegraNegocioException("Cópia não está disponível: status=" + c.getStatus());

            LocalDate dEmp = UIUtils.parseData(tfDataEmp.getText(), "Data de empréstimo");
            LocalDate dPrev = UIUtils.parseData(tfDataPrev.getText(), "Devolução prevista");
            if (!dPrev.isAfter(dEmp))
                throw new RegraNegocioException("Devolução prevista deve ser posterior ao empréstimo.");

            Emprestimo e = new Emprestimo();
            e.setLeitor(l); e.setCopia(c); e.setFuncionario(f);
            e.setDataEmprestimo(dEmp);
            e.setDataDevolucaoPrevista(dPrev);
            dao.inserir(e);

            carregarRelacionados();
            recarregar();
            UIUtils.mostrarInfo(this, "Empréstimo registrado.");
        });
    }

    private void devolver() {
        if (selecionado == null) {
            UIUtils.mostrarInfo(this, "Selecione um empréstimo na tabela.");
            return;
        }
        if (selecionado.estaDevolvido()) {
            UIUtils.mostrarInfo(this, "Este empréstimo já foi devolvido.");
            return;
        }
        UIUtils.executar(this, "Erro ao registrar devolução", () -> {
            selecionado.setDataDevolucaoReal(LocalDate.now());
            dao.registrarDevolucao(selecionado);
            UIUtils.mostrarInfo(this,
                    "Devolução registrada. Multa: R$ " +
                    selecionado.calcularMulta(selecionado.getDataDevolucaoReal()));
            selecionado = null;
            carregarRelacionados();
            recarregar();
        });
    }

    private void remover() {
        if (selecionado == null) {
            UIUtils.mostrarInfo(this, "Selecione um empréstimo na tabela.");
            return;
        }
        if (!UIUtils.confirmar(this, "Remover este empréstimo?")) return;
        UIUtils.executar(this, "Erro ao remover empréstimo", () -> {
            dao.remover(selecionado.getId());
            selecionado = null;
            recarregar();
        });
    }

    private void carregarRelacionados() {
        UIUtils.executar(this, "Erro ao carregar relacionados", () -> {
            cbLeitor.removeAllItems();
            for (Leitor l : leitorDAO.listar()) cbLeitor.addItem(l);

            cbFuncionario.removeAllItems();
            for (Funcionario f : funcionarioDAO.listar()) cbFuncionario.addItem(f);

            cbCopia.removeAllItems();
            for (Copia c : copiaDAO.listar(StatusCopia.DISPONIVEL)) cbCopia.addItem(c);
        });
    }

    private void recarregar() {
        UIUtils.executar(this, "Erro ao listar empréstimos", () -> {
            List<Emprestimo> lista = dao.listar();
            modelo.setRowCount(0);
            LocalDate hoje = LocalDate.now();
            for (Emprestimo e : lista) {
                LocalDate ref = e.estaDevolvido() ? e.getDataDevolucaoReal() : hoje;
                modelo.addRow(new Object[]{
                        e.getId(),
                        e.getLeitor().getNome(),
                        e.getCopia().getCodigoTombo() + " - " + e.getCopia().getObra().getTitulo(),
                        e.getFuncionario().getNome(),
                        e.getDataEmprestimo().toString(),
                        e.getDataDevolucaoPrevista().toString(),
                        e.estaDevolvido() ? e.getDataDevolucaoReal().toString() : "",
                        e.calcularMulta(ref).toPlainString()
                });
            }
        });
    }
}
