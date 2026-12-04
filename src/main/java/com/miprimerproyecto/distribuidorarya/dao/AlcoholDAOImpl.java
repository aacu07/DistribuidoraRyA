package com.miprimerproyecto.distribuidorarya.dao;

import com.miprimerproyecto.distribuidorarya.conexion.ConexionBD;
import com.miprimerproyecto.distribuidorarya.model.Alcohol;
import com.miprimerproyecto.distribuidorarya.model.Cerveza;
import com.miprimerproyecto.distribuidorarya.model.Pisco;
import com.miprimerproyecto.distribuidorarya.model.Ron;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AlcoholDAOImpl implements AlcoholDAO {

    private static final int TIPO_CERVEZA = 1;
    private static final int TIPO_PISCO = 2;
    private static final int TIPO_RON = 3;

    @Override
    public List<Alcohol> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT id, id_tipo, marca, nombre, mililitros, porcentaje_alcohol,
                       lupulo, color, tiene_gas, es_rectificada, ano_anejamiento
                FROM alcohol
                ORDER BY id
                """;

        List<Alcohol> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String marca = rs.getString("marca");
                String nombre = rs.getString("nombre");
                int mililitros = rs.getInt("mililitros");
                double porc_alcohol = rs.getDouble("porcentaje_alcohol");

                Alcohol alcohol;
                if (idTipo == TIPO_CERVEZA) {
                    alcohol = new Cerveza(
                            marca,
                            nombre,
                            mililitros,
                            porc_alcohol,
                            rs.getString("lupulo"),
                            rs.getString("color"),
                            rs.getBoolean("tiene_gas")
                    );
                } else if (idTipo == TIPO_PISCO) {
                    alcohol = new Pisco(
                            marca,
                            nombre,
                            mililitros,
                            porc_alcohol,
                            rs.getBoolean("es_rectificada")
                    );
                } else {
                    alcohol = new Ron(
                            marca,
                            nombre,
                            mililitros,
                            porc_alcohol,
                            rs.getInt("ano_anejamiento")
                    );
                }
                alcohol.setId(id);
                lista.add(alcohol);
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de alcohol desde la base de datos.", e);
        }
    }

    @Override
    public void insertar(Alcohol alcohol) throws PersistenciaException {
        String sql = """
                INSERT INTO alcohol (id_tipo, marca, nombre, mililitros, porcentaje_alcohol,
                                     lupulo, color, tiene_gas, es_rectificada, ano_anejamiento)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            cargarParametros(ps, alcohol);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    alcohol.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado del alcohol.");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el alcohol en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Alcohol alcohol) throws PersistenciaException {
        String sql = """
                UPDATE alcohol
                SET id_tipo = ?, marca = ?, nombre = ?, mililitros = ?, porcentaje_alcohol = ?,
                    lupulo = ?, color = ?, tiene_gas = ?, es_rectificada = ?, ano_anejamiento = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            cargarParametros(ps, alcohol);
            ps.setInt(11, alcohol.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos del alcohol.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM alcohol WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el alcohol.", e);
        }
    }

    private void cargarParametros(PreparedStatement ps, Alcohol alcohol) throws SQLException {
        ps.setString(2, alcohol.getMarca());
        ps.setString(3, alcohol.getNombre());
        ps.setInt(4, alcohol.getMililitros());
        ps.setDouble(5, alcohol.getPorcentaje_alcohol());

        if (alcohol instanceof Cerveza cerveza) {
            ps.setInt(1, TIPO_CERVEZA);
            ps.setString(6, cerveza.getLupulo());
            ps.setString(7, cerveza.getColor());
            ps.setBoolean(8, Boolean.TRUE.equals(cerveza.getTiene_gas()));
            ps.setNull(9, Types.BOOLEAN);
            ps.setNull(10, Types.INTEGER);
        } else if (alcohol instanceof Pisco pisco) {
            ps.setInt(1, TIPO_PISCO);
            ps.setNull(6, Types.VARCHAR);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.BOOLEAN);
            ps.setBoolean(9, Boolean.TRUE.equals(pisco.getEsRectificado()));
            ps.setNull(10, Types.INTEGER);
        } else if (alcohol instanceof Ron ron) {
            ps.setInt(1, TIPO_RON);
            ps.setNull(6, Types.VARCHAR);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.BOOLEAN);
            ps.setNull(9, Types.BOOLEAN);
            ps.setInt(10, ron.getAno_anejamiento());
        }
    }
}