package br.edu.biblioteca.ui;

import br.edu.biblioteca.dao.CopiaDAO;
import br.edu.biblioteca.dao.ObraDAO;
import br.edu.biblioteca.model.Copia;
import br.edu.biblioteca.model.Obra;
import br.edu.biblioteca.model.StatusCopia;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CopiaPanel extends JPanel {

    private final CopiaDAO dao = new CopiaDAO();
    private final ObraDAO obraDAO = new ObraDAO();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Obra", "Tombo", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabela = new JTable(modelo);

    private final JComboBox<Obra> cbObra = new JComboBox<>();
    private final JTextField tfTombo = new JTextField(15);
    private final JComboBox<StatusCopia> cbStatus = new JComboBox<>(StatusCopia.values());
    private Integer idSelecionado;

    public CopiaPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(criarFormulario(), BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(criarBotoes(), BorderLayout.SOUTH);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = tabela.getSelectedRow();
            if (row < 0) return;
            idSelecionado = (Integer) modelo.getValueAt(row, 0);
            tfTombo.setText((String) modelo.getValueAt(row, 2));
            cbStatus.setSelectedItem(StatusCopia.valueOf((String) modelo.getValueAt(row, 3)));
        });
        carregarObras();
        recarregar();
    }

    private JPanel criarFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Dados da cópia"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 5, 3, 5);
        g.anchor = GridBagConstraints.WEST;
        int l = 0;
        LeitorPanel.addPar(p, g, l++, "Obra:", cbObra, "Tombo:", tfTombo);
        LeitorPanel.addPar(p, g, l++, "Status:", cbStatus, " ", new JLabel());
        return p;
    }

    private JPanel criarBotoes() {
        JButton bNovo = new JButton("Novo");
        JButton bSalvar = new JButton("Salvar");
        JButton bRemover = new JButton("Remover");
        JButton bAtualizar = new JButton("Atualizar listas");

        bNovo.addActionListener(e -> limpar());
        bSalvar.addActionListener(e -> salvar());
        bRemover.addActionListener(e -> remover());
        bAtualizar.addActionListener(e -> { carregarObras(); recarregar(); });

        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.add(bNovo); p.add(bSalvar); p.add(bRemover); p.add(bAtualizar);
        return p;
    }

    private void salvar() {
        UIUtils.executar(this, "Erro ao salvar cópia", () -> {
            Obra obra = (Obra) cbObra.getSelectedItem();
            if (obra == null)
                throw new br.edu.biblioteca.exception.RegraNegocioException("Selecione uma obra.");

            Copia c = new Copia();
            if (idSelecionado != null) c.setId(idSelecionado);
            c.setObra(obra);
            c.setCodigoTombo(UIUtils.obrigatorio(tfTombo.getText(), "Tombo"));
            c.setStatus((StatusCopia) cbStatus.getSelectedItem());

            if (idSelecionado == null) dao.inserir(c); else dao.atualizar(c);
            limpar();
            recarregar();
        });
    }

    private void remover() {
        if (idSelecionado == null) {
            UIUtils.mostrarInfo(this, "Selecione uma cópia na tabela.");
            return;
        }
        if (!UIUtils.confirmar(this, "Remover esta cópia?")) return;
        UIUtils.executar(this, "Erro ao remover cópia", () -> {
            dao.remover(idSelecionado);
            limpar();
            recarregar();
        });
    }

    private void limpar() {
        idSelecionado = null;
        tfTombo.setText("");
        cbStatus.setSelectedItem(StatusCopia.DISPONIVEL);
        tabela.clearSelection();
    }

    private void carregarObras() {
        UIUtils.executar(this, "Erro ao carregar obras", () -> {
            List<Obra> obras = obraDAO.listar();
            cbObra.removeAllItems();
            for (Obra o : obras) cbObra.addItem(o);
        });
    }

    private void recarregar() {
        UIUtils.executar(this, "Erro ao listar cópias", () -> {
            List<Copia> copias = dao.listar();
            modelo.setRowCount(0);
            for (Copia c : copias) {
                modelo.addRow(new Object[]{
                        c.getId(),
                        c.getObra() != null ? c.getObra().getTitulo() : "",
                        c.getCodigoTombo(),
                        c.getStatus().name()
                });
            }
        });
    }
}
