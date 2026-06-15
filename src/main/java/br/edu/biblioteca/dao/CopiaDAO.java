package br.edu.biblioteca.dao;

import br.edu.biblioteca.exception.DAOException;
import br.edu.biblioteca.model.Copia;
import br.edu.biblioteca.model.Obra;
import br.edu.biblioteca.model.StatusCopia;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CopiaDAO implements DAO<Copia> {

    @Override
    public Copia inserir(Copia c) throws DAOException {
        String sql = "INSERT INTO copia (obra_id, codigo_tombo, status) VALUES (?, ?, ?) RETURNING id";
        try (Connection con = ConnectionFactory.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getObra().getId());
            ps.setString(2, c.getCodigoTombo());
            ps.setString(3, c.getStatus().name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) c.setId(rs.getInt(1));
            }
            return c;
        } catch (SQLException e) {
            throw new DAOException("Erro ao inserir cópia: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Copia c) throws DAOException {
        String sql = "UPDATE copia SET obra_id=?, codigo_tombo=?, status=? WHERE id=?";
        try (Connection con = ConnectionFactory.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getObra().getId());
            ps.setString(2, c.getCodigoTombo());
            ps.setString(3, c.getStatus().name());
            ps.setInt(4, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar cópia: " + e.getMessage(), e);
        }
    }

    public void atualizarStatus(int copiaId, StatusCopia status, Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE copia SET status=? WHERE id=?")) {
            ps.setString(1, status.name());
            ps.setInt(2, copiaId);
            ps.executeUpdate();
        }
    }

    @Override
    public void remover(int id) throws DAOException {
        try (Connection con = ConnectionFactory.get();
             PreparedStatement ps = con.prepareStatement("DELETE FROM copia WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao remover cópia: " + e.getMessage(), e);
        }
    }

    @Override
    public Copia buscarPorId(int id) throws DAOException {
        String sql = "SELECT c.*, o.id AS o_id, o.titulo, o.autor, o.editora, o.ano_publicacao, o.isbn "
                   + "FROM copia c JOIN obra o ON o.id = c.obra_id WHERE c.id=?";
        try (Connection con = ConnectionFactory.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar cópia: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Copia> listar() throws DAOException {
        return listar(null);
    }

    public List<Copia> listar(StatusCopia statusFiltro) throws DAOException {
        StringBuilder sql = new StringBuilder(
            "SELECT c.*, o.id AS o_id, o.titulo, o.autor, o.editora, o.ano_publicacao, o.isbn "
          + "FROM copia c JOIN obra o ON o.id = c.obra_id");
        if (statusFiltro != null) sql.append(" WHERE c.status = ?");
        sql.append(" ORDER BY o.titulo, c.codigo_tombo");

        List<Copia> copias = new ArrayList<>();
        try (Connection con = ConnectionFactory.get();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            if (statusFiltro != null) ps.setString(1, statusFiltro.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) copias.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar cópias: " + e.getMessage(), e);
        }
        return copias;
    }

    static Copia mapear(ResultSet rs) throws SQLException {
        Obra o = new Obra();
        o.setId(rs.getInt("o_id"));
        o.setTitulo(rs.getString("titulo"));
        o.setAutor(rs.getString("autor"));
        o.setEditora(rs.getString("editora"));
        int ano = rs.getInt("ano_publicacao");
        o.setAnoPublicacao(rs.wasNull() ? null : ano);
        o.setIsbn(rs.getString("isbn"));

        Copia c = new Copia();
        c.setId(rs.getInt("id"));
        c.setObra(o);
        c.setCodigoTombo(rs.getString("codigo_tombo"));
        c.setStatus(StatusCopia.valueOf(rs.getString("status")));
        return c;
    }
}
