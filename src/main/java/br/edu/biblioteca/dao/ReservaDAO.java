package br.edu.biblioteca.dao;

import br.edu.biblioteca.exception.DAOException;
import br.edu.biblioteca.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAO implements DAO<Reserva> {

    private static final String SQL_BASE =
        "SELECT r.id, r.data_reserva, r.status, " +
        "       l.id AS l_id, l.nome AS l_nome, l.cpf AS l_cpf, l.email AS l_email, " +
        "       l.telefone AS l_tel, l.matricula AS l_mat, l.data_inscricao AS l_di, " +
        "       o.id AS o_id, o.titulo, o.autor, o.editora, o.ano_publicacao, o.isbn " +
        "FROM reserva r " +
        "JOIN leitor l ON l.id = r.leitor_id " +
        "JOIN obra o   ON o.id = r.obra_id";

    @Override
    public Reserva inserir(Reserva r) throws DAOException {
        String sql = "INSERT INTO reserva (leitor_id, obra_id, data_reserva, status) "
                   + "VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection con = ConnectionFactory.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getLeitor().getId());
            ps.setInt(2, r.getObra().getId());
            ps.setDate(3, Date.valueOf(r.getDataReserva()));
            ps.setString(4, r.getStatus().name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) r.setId(rs.getInt(1));
            }
            return r;
        } catch (SQLException ex) {
            throw new DAOException("Erro ao inserir reserva: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void atualizar(Reserva r) throws DAOException {
        String sql = "UPDATE reserva SET leitor_id=?, obra_id=?, data_reserva=?, status=? WHERE id=?";
        try (Connection con = ConnectionFactory.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getLeitor().getId());
            ps.setInt(2, r.getObra().getId());
            ps.setDate(3, Date.valueOf(r.getDataReserva()));
            ps.setString(4, r.getStatus().name());
            ps.setInt(5, r.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DAOException("Erro ao atualizar reserva: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void remover(int id) throws DAOException {
        try (Connection con = ConnectionFactory.get();
             PreparedStatement ps = con.prepareStatement("DELETE FROM reserva WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DAOException("Erro ao remover reserva: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Reserva buscarPorId(int id) throws DAOException {
        try (Connection con = ConnectionFactory.get();
             PreparedStatement ps = con.prepareStatement(SQL_BASE + " WHERE r.id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DAOException("Erro ao buscar reserva: " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Reserva> listar() throws DAOException {
        List<Reserva> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.get();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(SQL_BASE + " ORDER BY r.data_reserva DESC")) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException ex) {
            throw new DAOException("Erro ao listar reservas: " + ex.getMessage(), ex);
        }
        return lista;
    }

    private Reserva mapear(ResultSet rs) throws SQLException {
        Leitor l = new Leitor();
        l.setId(rs.getInt("l_id"));
        l.setNome(rs.getString("l_nome"));
        l.setCpf(rs.getString("l_cpf"));
        l.setEmail(rs.getString("l_email"));
        l.setTelefone(rs.getString("l_tel"));
        l.setMatricula(rs.getString("l_mat"));
        Date di = rs.getDate("l_di");
        if (di != null) l.setDataInscricao(di.toLocalDate());

        Obra o = new Obra();
        o.setId(rs.getInt("o_id"));
        o.setTitulo(rs.getString("titulo"));
        o.setAutor(rs.getString("autor"));
        o.setEditora(rs.getString("editora"));
        int ano = rs.getInt("ano_publicacao");
        o.setAnoPublicacao(rs.wasNull() ? null : ano);
        o.setIsbn(rs.getString("isbn"));

        Reserva r = new Reserva();
        r.setId(rs.getInt("id"));
        r.setLeitor(l);
        r.setObra(o);
        r.setDataReserva(rs.getDate("data_reserva").toLocalDate());
        r.setStatus(StatusReserva.valueOf(rs.getString("status")));
        return r;
    }
}
