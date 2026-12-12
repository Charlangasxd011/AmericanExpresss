package cl.duoc.AmericanExpress.repository;
import cl.duoc.AmericanExpress.dao.EncomiendaDAO;
import cl.duoc.AmericanExpress.dao.PersistenciaException;
import cl.duoc.AmericanExpress.model.Encomienda;
import cl.duoc.AmericanExpress.model.Nave;
import java.util.List;
public class EncomiendaRepository
{
    private final EncomiendaDAO dao;

    public EncomiendaRepository(EncomiendaDAO dao)
    {
        this.dao = dao;
    }

    public List<Encomienda> obtenerTodos() throws PersistenciaException
    {
        return dao.obtenerTodos();
    }
    public void insertar(Encomienda encomienda) throws PersistenciaException
    {
        dao.insertar(encomienda);
    }
    public void actualizar(Encomienda encomienda) throws PersistenciaException
    {
        dao.actualizar(encomienda);
    }

    public void eliminar(int id) throws PersistenciaException
    {
        dao.eliminar(id);
    }
    public List<Nave> obtenerNaves() throws PersistenciaException
    {
        return dao.obtenerNaves();
    }
}
