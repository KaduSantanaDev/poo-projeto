package br.edu.biblioteca.dao;

import br.edu.biblioteca.exception.DAOException;
import br.edu.biblioteca.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoDAO implements DAO<Emprestimo> {

    private static final String SQL_SELECT_BASE =
        "SELECT e.id, e.data_emprestimo, e.data_devolucao_prevista, e.data_devolucao_real, " +
        "       l.id AS l_id, l.nome AS l_nome, l.cpf AS l_cpf, l.email AS l_email, " +
        "       l.telefone AS l_tel, l.matricula AS l_mat, l.data_inscricao AS l_di, " +
        "       f.id AS f_id, f.nome AS f_nome, f.cpf AS f_cpf, f.email AS f_email, " +
        "       f.telefone AS f_tel, f.cargo AS f_cargo, f.salario AS f_sal, " +
        "       f.data_admissao AS f_da, " +
        "       c.id AS c_id, c.codigo_tombo AS c_tombo, c.status AS c_status, " +
        "       o.id AS o_id, o.titulo, o.autor, o.editora, o.ano_publicacao, o.isbn " +
        "FROM emprestimo e " +
        "JOIN leitor l       ON l.id = e.leitor_id " +
        "JOIN funcionario f  ON f.id = e.funcionario_id " +
        "JOIN copia c        ON c.id = e.copia_id " +
        "JOIN obra o         ON o.id = c.obra_id";

    @Override
    public Emprestimo inserir(Emprestimo e) throws DAOException {
        String sql = "INSERT INTO emprestimo (leitor_id, copia_id, funcionario_id, "
                   + "data_emprestimo, data_devolucao_prevista, data_devolucao_real) "
                   + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection con = ConnectionFactory.get()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, e.getLeitor().getId());
                ps.setInt(2, e.getCopia().getId());
                ps.setInt(3, e.getFuncionario().getId());
                ps.setDate(4, Date.valueOf(e.getDataEmprestimo()));
                ps.setDate(5, Date.valueOf(e.getDataDevolucaoPrevista()));
                if (e.getDataDevolucaoReal() != null)
                    ps.setDate(6, Date.valueOf(e.getDataDevolucaoReal()));
                else
                    ps.setNull(6, Types.DATE);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) e.setId(rs.getInt(1));
                }
            }
            new CopiaDAO().atualizarStatus(e.getCopia().getId(), StatusCopia.EMPRESTADA, con);
            con.commit();
            return e;
        } catch (SQLException ex) {
            throw new DAOException("Erro ao registrar empréstimo: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void atualizar(Emprestimo e) throws DAOException {
        String sql = "UPDATE emprestimo SET leitor_id=?, copia_id=?, funcionario_id=?, "
                   + "data_emprestimo=?, data_devolucao_prevista=?, data_devolucao_real=? WHERE id=?";
        try (Connection con = ConnectionFactory.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, e.getLeitor().getId());
            ps.setInt(2, e.getCopia().getId());
            ps.setInt(3, e.getFuncionario().getId());
            ps.setDate(4, Date.valueOf(e.getDataEmprestimo()));
            ps.setDate(5, Date.valueOf(e.getDataDevolucaoPrevista()));
            if (e.getDataDevolucaoReal() != null)
                ps.setDate(6, Date.valueOf(e.getDataDevolucaoReal()));
            else
                ps.setNull(6, Types.DATE);
            ps.setInt(7, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DAOException("Erro ao atualizar empréstimo: " + ex.getMessage(), ex);
        }
    }

    public void registrarDevolucao(Emprestimo e) throws DAOException {
        try (Connection con = ConnectionFactory.get()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE emprestimo SET data_devolucao_real=? WHERE id=?")) {
                ps.setDate(1, Date.valueOf(e.getDataDevolucaoReal()));
                ps.setInt(2, e.getId());
                ps.executeUpdate();
            }
            new CopiaDAO().atualizarStatus(e.getCopia().getId(), StatusCopia.DISPONIVEL, con);
            con.commit();
        } catch (SQLException ex) {
            throw new DAOException("Erro ao registrar devolução: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void remover(int id) throws DAOException {
        try (Connection con = ConnectionFactory.get();
             PreparedStatement ps = con.prepareStatement("DELETE FROM emprestimo WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DAOException("Erro ao remover empréstimo: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Emprestimo buscarPorId(int id) throws DAOException {
        try (Connection con = ConnectionFactory.get();
             PreparedStatement ps = con.prepareStatement(SQL_SELECT_BASE + " WHERE e.id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DAOException("Erro ao buscar empréstimo: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Emprestimo> listar() throws DAOException {
        List<Emprestimo> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.get();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(SQL_SELECT_BASE + " ORDER BY e.data_emprestimo DESC")) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException ex) {
            throw new DAOException("Erro ao listar empréstimos: " + ex.getMessage(), ex);
        }
        return lista;
    }

    private Emprestimo mapear(ResultSet rs) throws SQLException {
        Leitor l = new Leitor();
        l.setId(rs.getInt("l_id"));
        l.setNome(rs.getString("l_nome"));
        l.setCpf(rs.getString("l_cpf"));
        l.setEmail(rs.getString("l_email"));
        l.setTelefone(rs.getString("l_tel"));
        l.setMatricula(rs.getString("l_mat"));
        Date di = rs.getDate("l_di");
        if (di != null) l.setDataInscricao(di.toLocalDate());

        Funcionario f = new Funcionario();
        f.setId(rs.getInt("f_id"));
        f.setNome(rs.getString("f_nome"));
        f.setCpf(rs.getString("f_cpf"));
        f.setEmail(rs.getString("f_email"));
        f.setTelefone(rs.getString("f_tel"));
        f.setCargo(rs.getString("f_cargo"));
        f.setSalario(rs.getBigDecimal("f_sal"));
        Date da = rs.getDate("f_da");
        if (da != null) f.setDataAdmissao(da.toLocalDate());

        Obra o = new Obra();
        o.setId(rs.getInt("o_id"));
        o.setTitulo(rs.getString("titulo"));
        o.setAutor(rs.getString("autor"));
        o.setEditora(rs.getString("editora"));
        int ano = rs.getInt("ano_publicacao");
        o.setAnoPublicacao(rs.wasNull() ? null : ano);
        o.setIsbn(rs.getString("isbn"));

        Copia c = new Copia();
        c.setId(rs.getInt("c_id"));
        c.setObra(o);
        c.setCodigoTombo(rs.getString("c_tombo"));
        c.setStatus(StatusCopia.valueOf(rs.getString("c_status")));

        Emprestimo e = new Emprestimo();
        e.setId(rs.getInt("id"));
        e.setLeitor(l);
        e.setFuncionario(f);
        e.setCopia(c);
        e.setDataEmprestimo(rs.getDate("data_emprestimo").toLocalDate());
        e.setDataDevolucaoPrevista(rs.getDate("data_devolucao_prevista").toLocalDate());
        Date real = rs.getDate("data_devolucao_real");
        if (real != null) e.setDataDevolucaoReal(real.toLocalDate());
        return e;
    }
}
