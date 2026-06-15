package br.edu.biblioteca.ui;

import br.edu.biblioteca.dao.LeitorDAO;
import br.edu.biblioteca.dao.ObraDAO;
import br.edu.biblioteca.dao.ReservaDAO;
import br.edu.biblioteca.exception.RegraNegocioException;
import br.edu.biblioteca.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class ReservaPanel extends JPanel {

    private final ReservaDAO dao = new ReservaDAO();
    private final LeitorDAO leitorDAO = new LeitorDAO();
    private final ObraDAO obraDAO = new ObraDAO();

    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Leitor", "Obra", "Data", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabela = new JTable(modelo);

    private final JComboBox<Leitor> cbLeitor = new JComboBox<>();
    private final JComboBox<Obra> cbObra = new JComboBox<>();
    private final JComboBox<StatusReserva> cbStatus = new JComboBox<>(StatusReserva.values());
    private final JTextField tfData = new JTextField(10);
    private Integer idSelecionado;

    public ReservaPanel() {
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
            tfData.setText((String) modelo.getValueAt(row, 3));
            cbStatus.setSelectedItem(StatusReserva.valueOf((String) modelo.getValueAt(row, 4)));
        });

        carregarRelacionados();
        recarregar();
        tfData.setText(LocalDate.now().toString());
    }

    private JPanel criarFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Dados da reserva"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 5, 3, 5);
        g.anchor = GridBagConstraints.WEST;
        int l = 0;
        LeitorPanel.addPar(p, g, l++, "Leitor:", cbLeitor, "Obra:", cbObra);
        LeitorPanel.addPar(p, g, l++, "Data:", tfData, "Status:", cbStatus);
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
        bAtualizar.addActionListener(e -> { carregarRelacionados(); recarregar(); });

        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.add(bNovo); p.add(bSalvar); p.add(bRemover); p.add(bAtualizar);
        return p;
    }

    private void salvar() {
        UIUtils.executar(this, "Erro ao salvar reserva", () -> {
            Leitor l = (Leitor) cbLeitor.getSelectedItem();
            Obra o = (Obra) cbObra.getSelectedItem();
            if (l == null) throw new RegraNegocioException("Selecione um leitor.");
            if (o == null) throw new RegraNegocioException("Selecione uma obra.");

            Reserva r = new Reserva();
            if (idSelecionado != null) r.setId(idSelecionado);
            r.setLeitor(l);
            r.setObra(o);
            r.setDataReserva(UIUtils.parseData(tfData.getText(), "Data de reserva"));
            r.setStatus((StatusReserva) cbStatus.getSelectedItem());

            if (idSelecionado == null) dao.inserir(r); else dao.atualizar(r);
            limpar();
            recarregar();
        });
    }

    private void remover() {
        if (idSelecionado == null) {
            UIUtils.mostrarInfo(this, "Selecione uma reserva na tabela.");
            return;
        }
        if (!UIUtils.confirmar(this, "Remover esta reserva?")) return;
        UIUtils.executar(this, "Erro ao remover reserva", () -> {
            dao.remover(idSelecionado);
            limpar();
            recarregar();
        });
    }

    private void limpar() {
        idSelecionado = null;
        tfData.setText(LocalDate.now().toString());
        cbStatus.setSelectedItem(StatusReserva.ATIVA);
        tabela.clearSelection();
    }

    private void carregarRelacionados() {
        UIUtils.executar(this, "Erro ao carregar relacionados", () -> {
            cbLeitor.removeAllItems();
            for (Leitor l : leitorDAO.listar()) cbLeitor.addItem(l);
            cbObra.removeAllItems();
            for (Obra o : obraDAO.listar()) cbObra.addItem(o);
        });
    }

    private void recarregar() {
        UIUtils.executar(this, "Erro ao listar reservas", () -> {
            List<Reserva> reservas = dao.listar();
            modelo.setRowCount(0);
            for (Reserva r : reservas) {
                modelo.addRow(new Object[]{
                        r.getId(),
                        r.getLeitor().getNome(),
                        r.getObra().getTitulo(),
                        r.getDataReserva().toString(),
                        r.getStatus().name()
                });
            }
        });
    }
}
