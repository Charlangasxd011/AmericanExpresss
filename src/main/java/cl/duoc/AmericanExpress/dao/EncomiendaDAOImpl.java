package cl.duoc.AmericanExpress.dao;

import cl.duoc.AmericanExpress.conexion.ConexionBD;
import cl.duoc.AmericanExpress.model.Encomienda;
import cl.duoc.AmericanExpress.model.Nave;
import cl.duoc.AmericanExpress.model.Paquete;
import cl.duoc.AmericanExpress.model.Criatura;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EncomiendaDAOImpl implements EncomiendaDAO
{
    private static final int TIPO_PAQUETE = 1;
    private static final int TIPO_CRIATURA = 2;
    @Override
    public List<Nave> obtenerNaves() throws PersistenciaException
    {
        String sql = """
            SELECT tipoNave, nombreNave, nombreCapitan,
                   tonelaje, tieneEscudo, tieneArmas
            FROM Nave
            ORDER BY tipoNave
            """;

        List<Nave> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                Nave nave = new Nave(
                        rs.getInt("tipoNave"),
                        rs.getString("nombreNave"),
                        rs.getString("nombreCapitan"),
                        rs.getInt("tonelaje"),
                        rs.getBoolean("tieneEscudo"),
                        rs.getBoolean("tieneArmas")
                );

                lista.add(nave);
            }

            return lista;
        }
        catch (SQLException e)
        {
            throw new PersistenciaException(
                    "No fue posible obtener las naves: " + e.getMessage(), e);
        }
    }
    private Nave buscarNave(int tipoNave) throws PersistenciaException
    {
        String sql = """
        SELECT tipoNave, nombreNave, nombreCapitan,
               tonelaje, tieneEscudo, tieneArmas
        FROM Nave
        WHERE tipoNave = ?
        """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1, tipoNave);

            try (ResultSet rs = ps.executeQuery())
            {
                if (rs.next())
                {
                    // 1. Recuperar los atributos de Nave.
                    String nombreNave = rs.getString("nombreNave");
                    String nombreCapitan = rs.getString("nombreCapitan");
                    int tonelaje  = rs.getInt("tonelaje");
                    boolean tieneEscudo = rs.getBoolean("tieneEscudo");
                    boolean tieneArmas = rs.getBoolean("tieneArmas");
                    // 2. Construir el objeto Nave.
                    Nave nave = new Nave(tipoNave, nombreNave,
                            nombreCapitan, tonelaje,
                            tieneEscudo, tieneArmas);
                    // 3. Retornar el objeto Nave.
                    return nave;
                }
            }
            // Controlar el caso en que no exista la nave.
            throw new PersistenciaException("La nave solicitada no existe.");
        }
        catch (SQLException e)
        {
            throw new PersistenciaException("No fue posible obtener la nave (Fallo en la conexción con la base de datos).", e);
        }
    }
    private void actualizarNave(Connection conn, Encomienda encomienda)
            throws SQLException
    {
        String sql = """
        UPDATE Nave
        SET nombreNave = ?, nombreCapitan = ?
        WHERE tipoNave = ?
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, encomienda.getNombreNaveEnvio());
            ps.setString(2, encomienda.getNombreCapitanEnvio());
            ps.setInt(3, encomienda.getNave().getTipoNave());

            ps.executeUpdate();
        }
    }
    @Override
    public List<Encomienda> obtenerTodos() throws PersistenciaException {
        String sql = """
            SELECT id, id_tipo, codigo, destino, tipoNave, estado, peligrosidadDestino, aniosLuzFueraGalaxia,
                   activarEscudo, activarArmas, nombreNaveEnvio, nombreCapitanEnvio,
                   peso, fragilidad, cantidadCriatura, tipoCriatura, hostilidadCriatura
            FROM encomienda
            ORDER BY id
            """;
        List<Encomienda> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                int id_tipo = rs.getInt("id_tipo");
                String codigo = rs.getString("codigo");
                String destino = rs.getString("destino");
                int tipoNave = rs.getInt("tipoNave");
                Nave nave = buscarNave(tipoNave);
                String estado = rs.getString("estado");
                String peligrosidadDestino = rs.getString("peligrosidadDestino");
                int aniosLuzFueraGalaxia = rs.getInt("aniosLuzFueraGalaxia");
                Encomienda encomienda;
                if (id_tipo == TIPO_PAQUETE)
                {
                    encomienda = new Paquete(
                            id,
                            codigo,
                            destino,
                            nave,
                            estado,
                            peligrosidadDestino,
                            aniosLuzFueraGalaxia,
                            rs.getInt("peso"),
                            rs.getBoolean("fragilidad")
                    );
                }
                else if (id_tipo == TIPO_CRIATURA)
                {
                    encomienda = new Criatura(
                            id,
                            codigo,
                            destino,
                            nave,
                            estado,
                            peligrosidadDestino,
                            aniosLuzFueraGalaxia,
                            rs.getInt("cantidadCriatura"),
                            rs.getString("tipoCriatura"),
                            rs.getBoolean("hostilidadCriatura")
                    );
                }
                else
                {
                    throw new PersistenciaException("Tipo de encomienda desconocido.");
                }
                encomienda.setActivarEscudo(rs.getBoolean("activarEscudo"));
                encomienda.setActivarArmas(rs.getBoolean("activarArmas"));
                encomienda.setNombreNaveEnvio(rs.getString("nombreNaveEnvio"));
                encomienda.setNombreCapitanEnvio(rs.getString("nombreCapitanEnvio"));

                lista.add(encomienda);
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener las listas de las encomiendas (Fallo en la conexción con la base de datos).", e);
        }
    }
    @Override
    public void insertar(Encomienda encomienda) throws PersistenciaException {
        String sql = """
            INSERT INTO encomienda (id_tipo, codigo, destino, tipoNave, estado, peligrosidadDestino, aniosLuzFueraGalaxia,
                   peso, fragilidad, cantidadCriatura, tipoCriatura, hostilidadCriatura,
                   activarEscudo, activarArmas, nombreNaveEnvio, nombreCapitanEnvio)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            conn.setAutoCommit(false);

            try {
                if (encomienda instanceof Paquete paquete) {
                    ps.setInt(1, TIPO_PAQUETE);
                    ps.setString(2, paquete.getCodigo());
                    ps.setString(3, paquete.getDestino());
                    ps.setInt(4, paquete.getNave().getTipoNave());
                    ps.setString(5, paquete.getEstado());
                    ps.setString(6, paquete.getPeligrosidadDestino());
                    ps.setInt(7, paquete.getAniosLuzFueraGalaxia());
                    ps.setInt(8, paquete.getPeso());
                    ps.setBoolean(9, paquete.isFragilidad());
                    ps.setNull(10, Types.INTEGER);
                    ps.setNull(11, Types.VARCHAR);
                    ps.setNull(12, Types.BOOLEAN);

                } else if (encomienda instanceof Criatura criatura) {
                    ps.setInt(1, TIPO_CRIATURA);
                    ps.setString(2, criatura.getCodigo());
                    ps.setString(3, criatura.getDestino());
                    ps.setInt(4, criatura.getNave().getTipoNave());
                    ps.setString(5, criatura.getEstado());
                    ps.setString(6, criatura.getPeligrosidadDestino());
                    ps.setInt(7, criatura.getAniosLuzFueraGalaxia());
                    ps.setNull(8, Types.INTEGER);
                    ps.setNull(9, Types.BOOLEAN);
                    ps.setInt(10, criatura.getCantidadCriatura());
                    ps.setString(11, criatura.getTipoCriatura());
                    ps.setBoolean(12, criatura.getHostilidadCriatura());

                } else {
                    throw new SQLException("Tipo de encomienda desconocido.");
                }

                ps.setBoolean(13, encomienda.isActivarEscudo());
                ps.setBoolean(14, encomienda.isActivarArmas());
                ps.setString(15, encomienda.getNombreNaveEnvio());
                ps.setString(16, encomienda.getNombreCapitanEnvio());

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        encomienda.setId(keys.getInt(1));
                    } else {
                        throw new SQLException("No se obtuvo el ID generado de la encomienda.");
                    }
                }

                actualizarNave(conn, encomienda);
                conn.commit();

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la encomienda.", e);
        }
    }
    @Override
    public void actualizar(Encomienda encomienda) throws PersistenciaException {
        String sql = """
        UPDATE encomienda
        SET    destino = ?, tipoNave = ?, estado = ?, peligrosidadDestino = ?, aniosLuzFueraGalaxia = ?,
               peso = ?, fragilidad = ?, cantidadCriatura = ?, tipoCriatura = ?, hostilidadCriatura = ?,
               activarEscudo = ?, activarArmas = ?, nombreNaveEnvio = ?, nombreCapitanEnvio = ?
        WHERE id = ?
        """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);

            try {
                if (encomienda instanceof Paquete paquete) {
                    ps.setString(1, paquete.getDestino());
                    ps.setInt(2, paquete.getNave().getTipoNave());
                    ps.setString(3, paquete.getEstado());
                    ps.setString(4, paquete.getPeligrosidadDestino());
                    ps.setInt(5, paquete.getAniosLuzFueraGalaxia());
                    ps.setInt(6, paquete.getPeso());
                    ps.setBoolean(7, paquete.isFragilidad());
                    ps.setNull(8, Types.INTEGER);
                    ps.setNull(9, Types.VARCHAR);
                    ps.setNull(10, Types.BOOLEAN);

                } else if (encomienda instanceof Criatura criatura) {
                    ps.setString(1, criatura.getDestino());
                    ps.setInt(2, criatura.getNave().getTipoNave());
                    ps.setString(3, criatura.getEstado());
                    ps.setString(4, criatura.getPeligrosidadDestino());
                    ps.setInt(5, criatura.getAniosLuzFueraGalaxia());
                    ps.setNull(6, Types.INTEGER);
                    ps.setNull(7, Types.BOOLEAN);
                    ps.setInt(8, criatura.getCantidadCriatura());
                    ps.setString(9, criatura.getTipoCriatura());
                    ps.setBoolean(10, criatura.getHostilidadCriatura());

                } else {
                    throw new SQLException("Tipo de encomienda desconocido.");
                }

                ps.setBoolean(11, encomienda.isActivarEscudo());
                ps.setBoolean(12, encomienda.isActivarArmas());
                ps.setString(13, encomienda.getNombreNaveEnvio());
                ps.setString(14, encomienda.getNombreCapitanEnvio());

                ps.setInt(15, encomienda.getId());
                ps.executeUpdate();

                if (!"Entregado".equals(encomienda.getEstado())) {
                    actualizarNave(conn, encomienda);
                }

                conn.commit();

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos de la encomienda.", e);
        }
    }
    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM encomienda WHERE id = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la encomienda.", e);
        }
    }
}
