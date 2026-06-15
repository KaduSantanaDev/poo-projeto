package br.edu.biblioteca.dao;

import br.edu.biblioteca.exception.DAOException;
import br.edu.biblioteca.model.Funcionario;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FuncionarioDAO implements DAO<Funcionario> {

    @Override
    public Funcionario inserir(Funcionario f) throws DAOException {
        String sql = "INSERT INTO funcionario (nome, cpf, email, telefone, cargo, salario, data_admissao) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection c = ConnectionFactory.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, f.getNome());
            ps.setString(2, f.getCpf());
            ps.setString(3, f.getEmail());
            ps.setString(4, f.getTelefone());
            ps.setString(5, f.getCargo());
            ps.setBigDecimal(6, f.getSalario() == null ? BigDecimal.ZERO : f.getSalario());
            ps.setDate(7, Date.valueOf(f.getDataAdmissao()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) f.setId(rs.getInt(1));
            }
            return f;
        } catch (SQLException e) {
            throw new DAOException("Erro ao inserir funcionário: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Funcionario f) throws DAOException {
        String sql = "UPDATE funcionario SET nome=?, cpf=?, email=?, telefone=?, cargo=?, "
                   + "salario=?, data_admissao=? WHERE id=?";
        try (Connection c = ConnectionFactory.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, f.getNome());
            ps.setString(2, f.getCpf());
            ps.setString(3, f.getEmail());
            ps.setString(4, f.getTelefone());
            ps.setString(5, f.getCargo());
            ps.setBigDecimal(6, f.getSalario() == null ? BigDecimal.ZERO : f.getSalario());
            ps.setDate(7, Date.valueOf(f.getDataAdmissao()));
            ps.setInt(8, f.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar funcionário: " + e.getMessage(), e);
        }
    }

    @Override
    public void remover(int id) throws DAOException {
        try (Connection c = ConnectionFactory.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM funcionario WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao remover funcionário: " + e.getMessage(), e);
        }
    }

    @Override
    public Funcionario buscarPorId(int id) throws DAOException {
        String sql = "SELECT * FROM funcionario WHERE id=?";
        try (Connection c = ConnectionFactory.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar funcionário: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Funcionario> listar() throws DAOException {
        List<Funcionario> lista = new ArrayList<>();
        try (Connection c = ConnectionFactory.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM funcionario ORDER BY nome")) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar funcionários: " + e.getMessage(), e);
        }
        return lista;
    }

    static Funcionario mapear(ResultSet rs) throws SQLException {
        Funcionario f = new Funcionario();
        f.setId(rs.getInt("id"));
        f.setNome(rs.getString("nome"));
        f.setCpf(rs.getString("cpf"));
        f.setEmail(rs.getString("email"));
        f.setTelefone(rs.getString("telefone"));
        f.setCargo(rs.getString("cargo"));
        f.setSalario(rs.getBigDecimal("salario"));
        Date d = rs.getDate("data_admissao");
        if (d != null) f.setDataAdmissao(d.toLocalDate());
        return f;
    }
}
