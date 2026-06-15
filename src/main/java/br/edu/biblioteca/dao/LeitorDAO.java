package br.edu.biblioteca.dao;

import br.edu.biblioteca.exception.DAOException;
import br.edu.biblioteca.model.Leitor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeitorDAO implements DAO<Leitor> {

    @Override
    public Leitor inserir(Leitor leitor) throws DAOException {
        String sql = "INSERT INTO leitor (nome, cpf, email, telefone, matricula, data_inscricao) "
                   + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection c = ConnectionFactory.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, leitor.getNome());
            ps.setString(2, leitor.getCpf());
            ps.setString(3, leitor.getEmail());
            ps.setString(4, leitor.getTelefone());
            ps.setString(5, leitor.getMatricula());
            ps.setDate(6, Date.valueOf(leitor.getDataInscricao()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) leitor.setId(rs.getInt(1));
            }
            return leitor;
        } catch (SQLException e) {
            throw new DAOException("Erro ao inserir leitor: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Leitor leitor) throws DAOException {
        String sql = "UPDATE leitor SET nome=?, cpf=?, email=?, telefone=?, matricula=?, "
                   + "data_inscricao=? WHERE id=?";
        try (Connection c = ConnectionFactory.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, leitor.getNome());
            ps.setString(2, leitor.getCpf());
            ps.setString(3, leitor.getEmail());
            ps.setString(4, leitor.getTelefone());
            ps.setString(5, leitor.getMatricula());
            ps.setDate(6, Date.valueOf(leitor.getDataInscricao()));
            ps.setInt(7, leitor.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar leitor: " + e.getMessage(), e);
        }
    }

    @Override
    public void remover(int id) throws DAOException {
        try (Connection c = ConnectionFactory.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM leitor WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao remover leitor: " + e.getMessage(), e);
        }
    }

    @Override
    public Leitor buscarPorId(int id) throws DAOException {
        String sql = "SELECT * FROM leitor WHERE id=?";
        try (Connection c = ConnectionFactory.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar leitor: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Leitor> listar() throws DAOException {
        List<Leitor> leitores = new ArrayList<>();
        try (Connection c = ConnectionFactory.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM leitor ORDER BY nome")) {
            while (rs.next()) leitores.add(mapear(rs));
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar leitores: " + e.getMessage(), e);
        }
        return leitores;
    }

    static Leitor mapear(ResultSet rs) throws SQLException {
        Leitor l = new Leitor();
        l.setId(rs.getInt("id"));
        l.setNome(rs.getString("nome"));
        l.setCpf(rs.getString("cpf"));
        l.setEmail(rs.getString("email"));
        l.setTelefone(rs.getString("telefone"));
        l.setMatricula(rs.getString("matricula"));
        Date d = rs.getDate("data_inscricao");
        if (d != null) l.setDataInscricao(d.toLocalDate());
        return l;
    }
}
