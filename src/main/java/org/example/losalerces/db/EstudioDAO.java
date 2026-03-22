package org.example.losalerces.db;

import org.example.losalerces.model.Estudio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EstudioDAO {

    // 🔗 Conexión SQLite
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:losalerces.db");
    }

    // =========================
    // CREAR TABLA
    // =========================
    public void crearTabla() {
        String sql = """
                CREATE TABLE IF NOT EXISTS estudios (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    paciente_id INTEGER NOT NULL,
                    tipo_estudio TEXT NOT NULL,
                    motivo TEXT,
                    fecha TEXT,
                    informe TEXT,
                    carpeta TEXT,
                    FOREIGN KEY (paciente_id) REFERENCES pacientes(id)
                )
                """;

        try (Connection c = getConnection();
             Statement st = c.createStatement()) {

            st.execute(sql);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // =========================
    // INSERTAR ESTUDIO
    // =========================
    public void insertar(Estudio e) {
        String sql = """
                INSERT INTO estudios 
                (paciente_id, tipo_estudio, motivo, fecha, informe, carpeta)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, e.getPacienteId());
            ps.setString(2, e.getTipoEstudio());
            ps.setString(3, e.getMotivo());
            ps.setString(4, e.getFecha());
            ps.setString(5, e.getInforme());
            ps.setString(6, e.getCarpeta());

            ps.executeUpdate();

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // =========================
    // LISTAR POR PACIENTE
    // =========================
    public List<Estudio> listarPorPaciente(int pacienteId) {
        List<Estudio> lista = new ArrayList<>();

        String sql = """
                SELECT * FROM estudios
                WHERE paciente_id = ?
                ORDER BY fecha DESC
                """;

        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, pacienteId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapear(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    // =========================
    // OBTENER POR ID
    // =========================
    public Estudio buscarPorId(int id) {
        String sql = "SELECT * FROM estudios WHERE id = ?";

        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapear(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // =========================
    // ELIMINAR ESTUDIO
    // =========================
    public void eliminar(int id) {
        String sql = "DELETE FROM estudios WHERE id = ?";

        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // =========================
    // MAPPER
    // =========================
    private Estudio mapear(ResultSet rs) throws SQLException {
        Estudio e = new Estudio();
        e.setId(rs.getInt("id"));
        e.setPacienteId(rs.getInt("paciente_id"));
        e.setTipoEstudio(rs.getString("tipo_estudio"));
        e.setMotivo(rs.getString("motivo"));
        e.setFecha(rs.getString("fecha"));
        e.setInforme(rs.getString("informe"));
        e.setCarpeta(rs.getString("carpeta"));
        return e;
    }
}
