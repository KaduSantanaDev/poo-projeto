package br.edu.biblioteca.ui;

import br.edu.biblioteca.dao.ObraDAO;
import br.edu.biblioteca.exception.RegraNegocioException;
import br.edu.biblioteca.model.Obra;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ObraPanel extends JPanel {

    private final ObraDAO dao = new ObraDAO();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Título", "Autor", "Editora", "Ano", "ISBN"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabela = new JTable(modelo);

    private final JTextField tfTitulo = new JTextField(30);
    private final JTextField tfAutor = new JTextField(20);
    private final JTextField tfEditora = new JTextField(20);
    private final JTextField tfAno = new JTextField(6);
    private final JTextField tfIsbn = new JTextField(20);
    private Integer idSelecionado;

    public ObraPanel() {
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
            tfTitulo.setText(str(modelo.getValueAt(row, 1)));
            tfAutor.setText(str(modelo.getValueAt(row, 2)));
            tfEditora.setText(str(modelo.getValueAt(row, 3)));
            tfAno.setText(str(modelo.getValueAt(row, 4)));
            tfIsbn.setText(str(modelo.getValueAt(row, 5)));
        });
        recarregar();
    }

    private static String str(Object o) { return o == null ? "" : o.toString(); }

    private JPanel criarFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Dados da obra"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 5, 3, 5);
        g.anchor = GridBagConstraints.WEST;
        int l = 0;
        LeitorPanel.addPar(p, g, l++, "Título:", tfTitulo, "Autor:", tfAutor);
        LeitorPanel.addPar(p, g, l++, "Editora:", tfEditora, "Ano:", tfAno);
        LeitorPanel.addPar(p, g, l++, "ISBN:", tfIsbn, " ", new JLabel());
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
        UIUtils.executar(this, "Erro ao salvar obra", () -> {
            Obra o = new Obra();
            if (idSelecionado != null) o.setId(idSelecionado);
            o.setTitulo(UIUtils.obrigatorio(tfTitulo.getText(), "Título"));
            o.setAutor(UIUtils.obrigatorio(tfAutor.getText(), "Autor"));
            o.setEditora(tfEditora.getText().trim());
            o.setIsbn(tfIsbn.getText().trim());
            if (!tfAno.getText().isBlank()) {
                try {
                    o.setAnoPublicacao(Integer.parseInt(tfAno.getText().trim()));
                } catch (NumberFormatException ex) {
                    throw new RegraNegocioException("Ano de publicação inválido.");
                }
            }
            if (idSelecionado == null) dao.inserir(o); else dao.atualizar(o);
            limpar();
            recarregar();
        });
    }

    private void remover() {
        if (idSelecionado == null) {
            UIUtils.mostrarInfo(this, "Selecione uma obra na tabela.");
            return;
        }
        if (!UIUtils.confirmar(this, "Remover esta obra? Suas cópias também serão removidas.")) return;
        UIUtils.executar(this, "Erro ao remover obra", () -> {
            dao.remover(idSelecionado);
            limpar();
            recarregar();
        });
    }

    private void limpar() {
        idSelecionado = null;
        tfTitulo.setText(""); tfAutor.setText(""); tfEditora.setText("");
        tfAno.setText(""); tfIsbn.setText("");
        tabela.clearSelection();
    }

    private void recarregar() {
        UIUtils.executar(this, "Erro ao listar obras", () -> {
            List<Obra> obras = dao.listar();
            modelo.setRowCount(0);
            for (Obra o : obras) {
                modelo.addRow(new Object[]{
                        o.getId(), o.getTitulo(), o.getAutor(),
                        o.getEditora(), o.getAnoPublicacao(), o.getIsbn()
                });
            }
        });
    }
}
