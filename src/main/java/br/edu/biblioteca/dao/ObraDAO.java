package br.edu.biblioteca.dao;

import br.edu.biblioteca.exception.DAOException;
import br.edu.biblioteca.model.Obra;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ObraDAO implements DAO<Obra> {

    @Override
    public Obra inserir(Obra o) throws DAOException {
        String sql = "INSERT INTO obra (titulo, autor, editora, ano_publicacao, isbn) "
                   + "VALUES (?, ?, ?, ?, ?) RETURNING id";
        try (Connection c = ConnectionFactory.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, o.getTitulo());
            ps.setString(2, o.getAutor());
            ps.setString(3, o.getEditora());
            if (o.getAnoPublicacao() != null) ps.setInt(4, o.getAnoPublicacao());
            else ps.setNull(4, Types.INTEGER);
            ps.setString(5, o.getIsbn());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) o.setId(rs.getInt(1));
            }
            return o;
        } catch (SQLException e) {
            throw new DAOException("Erro ao inserir obra: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Obra o) throws DAOException {
        String sql = "UPDATE obra SET titulo=?, autor=?, editora=?, ano_publicacao=?, isbn=? WHERE id=?";
        try (Connection c = ConnectionFactory.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, o.getTitulo());
            ps.setString(2, o.getAutor());
            ps.setString(3, o.getEditora());
            if (o.getAnoPublicacao() != null) ps.setInt(4, o.getAnoPublicacao());
            else ps.setNull(4, Types.INTEGER);
            ps.setString(5, o.getIsbn());
            ps.setInt(6, o.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar obra: " + e.getMessage(), e);
        }
    }

    @Override
    public void remover(int id) throws DAOException {
        try (Connection c = ConnectionFactory.get();
             PreparedStatement ps = c.prepareStatement("DELETE FROM obra WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao remover obra: " + e.getMessage(), e);
        }
    }

    @Override
    public Obra buscarPorId(int id) throws DAOException {
        try (Connection c = ConnectionFactory.get();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM obra WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar obra: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Obra> listar() throws DAOException {
        List<Obra> obras = new ArrayList<>();
        try (Connection c = ConnectionFactory.get();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM obra ORDER BY titulo")) {
            while (rs.next()) obras.add(mapear(rs));
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar obras: " + e.getMessage(), e);
        }
        return obras;
    }

    static Obra mapear(ResultSet rs) throws SQLException {
        Obra o = new Obra();
        o.setId(rs.getInt("id"));
        o.setTitulo(rs.getString("titulo"));
        o.setAutor(rs.getString("autor"));
        o.setEditora(rs.getString("editora"));
        int ano = rs.getInt("ano_publicacao");
        o.setAnoPublicacao(rs.wasNull() ? null : ano);
        o.setIsbn(rs.getString("isbn"));
        return o;
    }
}
