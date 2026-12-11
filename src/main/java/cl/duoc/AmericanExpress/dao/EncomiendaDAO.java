package cl.duoc.AmericanExpress.dao;

import cl.duoc.AmericanExpress.model.Encomienda;

import java.util.List;

public interface EncomiendaDAO
{
    List<Encomienda> obtenerTodos() throws PersistenciaException;

    void insertar(Encomienda encomienda) throws PersistenciaException;

    void actualizar(Encomienda encomienda) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
