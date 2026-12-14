package com.example.ejerciciotipoprueba.dao;

import com.example.ejerciciotipoprueba.database.DatabaseConnection;
import com.example.ejerciciotipoprueba.model.Cliente;
import com.example.ejerciciotipoprueba.model.OrdenPortatil;
import com.example.ejerciciotipoprueba.model.OrdenServicio;
import com.example.ejerciciotipoprueba.model.OrdenSobremesa;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenMysqlDao implements OrdenDao {

    @Override
    public List<OrdenServicio> listarOrdenes() throws SQLException {
        List<OrdenServicio> ordenes = new ArrayList<>();
        String sql = "SELECT * FROM orden_servicio o JOIN cliente c ON o.rut_cliente = c.rut ORDER BY o.codigo";

        try(Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){
            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono")
                );
                if ("Sobremesa".equals(rs.getString("tipo"))) {
                    ordenes.add(new OrdenSobremesa(
                            rs.getString("codigo"),
                            cliente,
                            rs.getString("marca"),
                            rs.getString("modelo"),
                            rs.getInt("anio_lanzamiento"),
                            rs.getString("descripcion_falla"),
                            rs.getString("estado"),
                            rs.getInt("almacenamiento"),
                            rs.getString("fuente_poder")
                    ));
                }else{
                    ordenes.add(new OrdenPortatil(
                            rs.getString("codigo"),
                            cliente,
                            rs.getString("marca"),
                            rs.getString("modelo"),
                            rs.getInt("anio_lanzamiento"),
                            rs.getString("descripcion_falla"),
                            rs.getString("estado"),
                            rs.getString("tipo_pantalla"),
                            rs.getBoolean("incluye_cargador")
                    ));
                }
            }
        }
        return ordenes;
    }

    @Override
    public boolean insertar(OrdenServicio orden) throws SQLException {
        String sql = "INSERT INTO orden_servicio (tipo, rut_cliente, marca, modelo, anio_lanzamiento, descripcion_falla, estado, almacenamiento, fuente_poder, tipo_pantalla, incluye_cargador, codigo) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";

        try(Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){

            guardarCliente(con, orden.getCliente());
            cargarParametros(ps, orden);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM orden_servicio WHERE codigo=?";

        try(Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){

            ps.setString(1,codigo);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean editar(OrdenServicio orden) throws SQLException {
        String sql = "UPDATE orden_servicio SET tipo=?, rut_cliente=?, marca=?, modelo=?, anio_lanzamiento=?, descripcion_falla=?, estado=?, almacenamiento=?, fuente_poder=?, tipo_pantalla=?, incluye_cargador=? WHERE codigo=?";

        try(Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){

            guardarCliente(con, orden.getCliente());
            cargarParametros(ps, orden);
            return ps.executeUpdate() == 1;
        }
    }

    private void guardarCliente(Connection con, Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?,?,?) ON DUPLICATE KEY UPDATE nombre=VALUES(nombre), telefono=VALUES(telefono)";

        try(PreparedStatement ps = con.prepareStatement(sql)){
            ps.setString(1,cliente.getRut());
            ps.setString(2,cliente.getNombre());
            ps.setString(3,cliente.getTelefono());
            ps.executeUpdate();
        }
    }

    private void cargarParametros(PreparedStatement ps, OrdenServicio orden) throws SQLException {
        ps.setString(2,orden.getCliente().getRut());
        ps.setString(3,orden.getMarca());
        ps.setString(4,orden.getModelo());
        ps.setInt(5,orden.getAnioLanzamiento());
        ps.setString(6,orden.getDescripcionFalla());
        ps.setString(7,orden.getEstado());

        if (orden instanceof OrdenSobremesa){
            OrdenSobremesa sobremesa = (OrdenSobremesa) orden;
            ps.setString(1,"Sobremesa");
            ps.setInt(8,sobremesa.getAlmacenamiento());
            ps.setString(9,sobremesa.getFuentePoder());
            ps.setNull(10,Types.VARCHAR);
            ps.setNull(11,Types.BOOLEAN);
        }else{
            OrdenPortatil portatil = (OrdenPortatil) orden;
            ps.setString(1,"Portatil");
            ps.setNull(8,Types.INTEGER);
            ps.setNull(9,Types.VARCHAR);
            ps.setString(10,portatil.getTipoPantalla());
            ps.setBoolean(11,portatil.isIncluyeCargador());
        }
        ps.setString(12,orden.getCodigo());
    }
}
