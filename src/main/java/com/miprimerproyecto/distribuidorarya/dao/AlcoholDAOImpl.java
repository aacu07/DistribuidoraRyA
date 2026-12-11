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
                       lupulo, color, tiene_gas, es_rectificada, ano_anejamiento, es_enviado_frecuentemente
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
                            rs.getBoolean("es_rectificada"),
                            rs.getBoolean("es_enviado_frecuentemente")
                    );
                } else {
                    alcohol = new Ron(
                            marca,
                            nombre,
                            mililitros,
                            porc_alcohol,
                            rs.getInt("ano_anejamiento"),
                            rs.getBoolean("es_enviado_frecuentemente")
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
                       lupulo, color, tiene_gas, es_rectificada, ano_anejamiento, es_enviado_frecuentemente)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (alcohol instanceof Cerveza cerveza) {
                ps.setInt(1, TIPO_CERVEZA);
                ps.setString(2, cerveza.getMarca());
                ps.setString(3, cerveza.getNombre());
                ps.setInt(4, cerveza.getMililitros());
                ps.setDouble(5, cerveza.getPorcentaje_alcohol());
                ps.setString(6, cerveza.getLupulo());
                ps.setString(7, cerveza.getColor());
                ps.setBoolean(8, cerveza.getTiene_gas());
                ps.setNull(9, Types.BOOLEAN);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.BOOLEAN);
            } else if (alcohol instanceof Pisco pisco) {
                ps.setInt(1, TIPO_PISCO);
                ps.setString(2, pisco.getMarca());
                ps.setString(3, pisco.getNombre());
                ps.setInt(4, pisco.getMililitros());
                ps.setDouble(5, pisco.getPorcentaje_alcohol());
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.BOOLEAN);
                ps.setBoolean(9, pisco.getEsRectificado());
                ps.setNull(10, Types.INTEGER);
                ps.setBoolean(11, pisco.isEnviadofrecuentemente());
            } else if (alcohol instanceof Ron ron) {
                ps.setInt(1, TIPO_RON);
                ps.setString(2, ron.getMarca());
                ps.setString(3, ron.getNombre());
                ps.setInt(4, ron.getMililitros());
                ps.setDouble(5, ron.getPorcentaje_alcohol());
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.BOOLEAN);
                ps.setNull(9, Types.BOOLEAN);
                ps.setInt(10, ron.getAno_anejamiento());
                ps.setBoolean(11, ron.isEnviadofrecuentemente());
            }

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
                       lupulo = ?, color = ?, tiene_gas = ?, es_rectificada = ?, ano_anejamiento = ?, es_enviado_frecuentemente = ?
                WHERE id = ?
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (alcohol instanceof Cerveza cerveza) {
                ps.setInt(1, TIPO_CERVEZA);
                ps.setString(2, cerveza.getMarca());
                ps.setString(3, cerveza.getNombre());
                ps.setInt(4, cerveza.getMililitros());
                ps.setDouble(5, cerveza.getPorcentaje_alcohol());
                ps.setString(6, cerveza.getLupulo());
                ps.setString(7, cerveza.getColor());
                ps.setBoolean(8, cerveza.getTiene_gas());
                ps.setNull(9, Types.BOOLEAN);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.BOOLEAN);
            } else if (alcohol instanceof Pisco pisco) {
                ps.setInt(1, TIPO_PISCO);
                ps.setString(2, pisco.getMarca());
                ps.setString(3, pisco.getNombre());
                ps.setInt(4, pisco.getMililitros());
                ps.setDouble(5, pisco.getPorcentaje_alcohol());
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.BOOLEAN);
                ps.setBoolean(9, pisco.getEsRectificado());
                ps.setNull(10, Types.INTEGER);
                ps.setBoolean(11, pisco.isEnviadofrecuentemente());
            } else if (alcohol instanceof Ron ron) {
                ps.setInt(1, TIPO_RON);
                ps.setString(2, ron.getMarca());
                ps.setString(3, ron.getNombre());
                ps.setInt(4, ron.getMililitros());
                ps.setDouble(5, ron.getPorcentaje_alcohol());
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.BOOLEAN);
                ps.setNull(9, Types.BOOLEAN);
                ps.setInt(10, ron.getAno_anejamiento());
                ps.setBoolean(11, ron.isEnviadofrecuentemente());
            }
            ps.setInt(12, alcohol.getId());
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
}