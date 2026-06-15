package br.edu.biblioteca.dao;

import br.edu.biblioteca.exception.DAOException;

import java.util.List;

public interface DAO<T> {
    T inserir(T entidade) throws DAOException;
    void atualizar(T entidade) throws DAOException;
    void remover(int id) throws DAOException;
    T buscarPorId(int id) throws DAOException;
    List<T> listar() throws DAOException;
}
