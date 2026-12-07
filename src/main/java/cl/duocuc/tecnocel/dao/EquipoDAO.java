package cl.duocuc.tecnocel.dao;

import cl.duocuc.tecnocel.conexion.PersistenciaException;
import cl.duocuc.tecnocel.model.Equipo;

import java.util.List;

public interface EquipoDAO {

    List<Equipo> obtenerTodos() throws PersistenciaException;

    void insertar(Equipo equipo) throws PersistenciaException;

    void actualizar(Equipo equipo) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;

    int contarPorCliente(String rutCliente) throws PersistenciaException;

    int contarNoEntregadosPorTipo(String tipo) throws PersistenciaException;
}
