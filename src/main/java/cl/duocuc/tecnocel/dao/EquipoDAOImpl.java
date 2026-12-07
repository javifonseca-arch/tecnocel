package cl.duocuc.tecnocel.dao;

import cl.duocuc.tecnocel.conexion.ConexionBD;
import cl.duocuc.tecnocel.conexion.PersistenciaException;
import cl.duocuc.tecnocel.model.Cliente;
import cl.duocuc.tecnocel.model.Equipo;
import cl.duocuc.tecnocel.model.Estado;
import cl.duocuc.tecnocel.model.Smartphone;
import cl.duocuc.tecnocel.model.TelefonoBasico;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipoDAOImpl implements EquipoDAO {

    @Override
    public List<Equipo> obtenerTodos() throws PersistenciaException {
        List<Equipo> equipos = new ArrayList<>();

        String sql = "SELECT e.id, e.id_tipo, e.imei, e.marca, e.modelo, e.anio_fabricacion, e.falla, e.estado, " +
                "e.almacenamiento_gb, e.sistema_operativo, e.tipo_teclado, e.cantidad_sim, " +
                "c.rut, c.nombre, c.telefono " +
                "FROM equipo e INNER JOIN cliente c ON c.rut = e.rut_cliente " +
                "ORDER BY e.id";

        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql);
                ResultSet resultSet = preparedStatement.executeQuery()
        ){
            while (resultSet.next()){
                Cliente cliente = new Cliente(
                        resultSet.getString("rut"),
                        resultSet.getString("nombre"),
                        resultSet.getString("telefono")
                );
                Equipo equipo;
                if (resultSet.getInt("id_tipo") == 1){
                    equipo = new Smartphone(
                            cliente,
                            resultSet.getString("imei"),
                            resultSet.getString("marca"),
                            resultSet.getString("modelo"),
                            resultSet.getInt("anio_fabricacion"),
                            resultSet.getString("falla"),
                            resultSet.getInt("almacenamiento_gb"),
                            resultSet.getString("sistema_operativo")
                    );
                }else {
                    equipo = new TelefonoBasico(
                            cliente,
                            resultSet.getString("imei"),
                            resultSet.getString("marca"),
                            resultSet.getString("modelo"),
                            resultSet.getInt("anio_fabricacion"),
                            resultSet.getString("falla"),
                            resultSet.getString("tipo_teclado"),
                            resultSet.getInt("cantidad_sim")
                    );
                }
                equipo.setEstado(new Estado(resultSet.getString("estado")));
                equipo.setId(resultSet.getInt("id"));
                equipos.add(equipo);
            }

        }catch (SQLException e){
            throw new PersistenciaException("Error al ejecutar la consulta de lectura de equipos", e);
        }
        return equipos;
    }

    @Override
    public void insertar(Equipo equipo) throws PersistenciaException {
        // Primero se guarda el cliente, porque el equipo depende de él
        guardarCliente(equipo.getCliente());

        String sql = "INSERT INTO equipo (id_tipo, imei, marca, modelo, anio_fabricacion, falla, estado, rut_cliente, " +
                "almacenamiento_gb, sistema_operativo, tipo_teclado, cantidad_sim) " +
                "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ){
            preparedStatement.setString(2, equipo.getImei());
            preparedStatement.setString(3, equipo.getMarca());
            preparedStatement.setString(4, equipo.getModelo());
            preparedStatement.setInt(5, equipo.getAnioFabricacion());
            preparedStatement.setString(6, equipo.getFalla());
            preparedStatement.setString(7, equipo.getEstado().getNombre());
            preparedStatement.setString(8, equipo.getCliente().getRut());
            if (equipo instanceof Smartphone smartphone){
                preparedStatement.setInt(1, 1);
                preparedStatement.setInt(9, smartphone.getAlmacenamientoGb());
                preparedStatement.setString(10, smartphone.getSistemaOperativo());
                preparedStatement.setNull(11, Types.VARCHAR);
                preparedStatement.setNull(12, Types.INTEGER);
            }else if (equipo instanceof TelefonoBasico basico){
                preparedStatement.setInt(1, 2);
                preparedStatement.setNull(9, Types.INTEGER);
                preparedStatement.setNull(10, Types.VARCHAR);
                preparedStatement.setString(11, basico.getTipoTeclado());
                preparedStatement.setInt(12, basico.getCantidadSim());
            }
            preparedStatement.executeUpdate();
        }catch (SQLException e){
            throw new PersistenciaException("Error al ejecutar la consulta de creación de equipos: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Equipo equipo) throws PersistenciaException {
        guardarCliente(equipo.getCliente());

        String sql = "UPDATE equipo SET imei = ?, marca = ?, modelo = ?, anio_fabricacion = ?, falla = ?, estado = ?, " +
                "rut_cliente = ?, almacenamiento_gb = ?, sistema_operativo = ?, tipo_teclado = ?, cantidad_sim = ? " +
                "WHERE id = ?";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ){
            preparedStatement.setString(1, equipo.getImei());
            preparedStatement.setString(2, equipo.getMarca());
            preparedStatement.setString(3, equipo.getModelo());
            preparedStatement.setInt(4, equipo.getAnioFabricacion());
            preparedStatement.setString(5, equipo.getFalla());
            preparedStatement.setString(6, equipo.getEstado().getNombre());
            preparedStatement.setString(7, equipo.getCliente().getRut());
            if (equipo instanceof Smartphone smartphone){
                preparedStatement.setInt(8, smartphone.getAlmacenamientoGb());
                preparedStatement.setString(9, smartphone.getSistemaOperativo());
                preparedStatement.setNull(10, Types.VARCHAR);
                preparedStatement.setNull(11, Types.INTEGER);
            }else if (equipo instanceof TelefonoBasico basico){
                preparedStatement.setNull(8, Types.INTEGER);
                preparedStatement.setNull(9, Types.VARCHAR);
                preparedStatement.setString(10, basico.getTipoTeclado());
                preparedStatement.setInt(11, basico.getCantidadSim());
            }
            preparedStatement.setInt(12, equipo.getId());
            preparedStatement.executeUpdate();
        }catch (SQLException e){
            throw new PersistenciaException("Error al ejecutar la consulta de actualizar un equipo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM equipo WHERE id = ?";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ){
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
        }catch (SQLException e){
            throw new PersistenciaException("Error al ejecutar la consulta de eliminar un equipo", e);
        }
    }

    @Override
    public int contarPorCliente(String rutCliente) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM equipo WHERE rut_cliente = ?";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ){
            preparedStatement.setString(1, rutCliente);
            ResultSet resultSet = preparedStatement.executeQuery();
            resultSet.next();
            return resultSet.getInt(1);
        }catch (SQLException e){
            throw new PersistenciaException("Error al contar los equipos del cliente", e);
        }
    }

    @Override
    public int contarNoEntregadosPorTipo(String tipo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM equipo WHERE id_tipo = ? AND estado <> 'Entregado'";
        int idTipo = 2;
        if (tipo.equals(Smartphone.TIPO)){
            idTipo = 1;
        }
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ){
            preparedStatement.setInt(1, idTipo);
            ResultSet resultSet = preparedStatement.executeQuery();
            resultSet.next();
            return resultSet.getInt(1);
        }catch (SQLException e){
            throw new PersistenciaException("Error al contar los equipos sin entregar", e);
        }
    }

    // Si el cliente no existe lo crea, y si ya existe actualiza su nombre y teléfono
    private void guardarCliente(Cliente cliente) throws PersistenciaException {
        String sqlBuscar = "SELECT COUNT(*) FROM cliente WHERE rut = ?";
        String sqlInsertar = "INSERT INTO cliente (rut, nombre, telefono) values (?, ?, ?)";
        String sqlActualizar = "UPDATE cliente SET nombre = ?, telefono = ? WHERE rut = ?";
        try (Connection connection = ConexionBD.obtenerConexion()){
            PreparedStatement buscar = connection.prepareStatement(sqlBuscar);
            buscar.setString(1, cliente.getRut());
            ResultSet resultSet = buscar.executeQuery();
            resultSet.next();

            if (resultSet.getInt(1) == 0){
                PreparedStatement insertar = connection.prepareStatement(sqlInsertar);
                insertar.setString(1, cliente.getRut());
                insertar.setString(2, cliente.getNombre());
                insertar.setString(3, cliente.getTelefono());
                insertar.executeUpdate();
            }else {
                PreparedStatement actualizar = connection.prepareStatement(sqlActualizar);
                actualizar.setString(1, cliente.getNombre());
                actualizar.setString(2, cliente.getTelefono());
                actualizar.setString(3, cliente.getRut());
                actualizar.executeUpdate();
            }
        }catch (SQLException e){
            throw new PersistenciaException("Error al guardar el cliente", e);
        }
    }
}