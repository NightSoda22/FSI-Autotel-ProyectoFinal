
import java.sql.*;

public class Vehiculo {

    static String todos = "SELECT matricula AS Matricula, propietario AS Dueño, marca_carro AS Marca, modelo_carro AS Modelo FROM vehiculos ORDER BY matricula";

    String matricula, dueño, marca, modelo;

    public Vehiculo() {

    }

    public Vehiculo(String matricula, String dueño, String marca, String modelo) {
        this.matricula = matricula;
        this.dueño = dueño;
        this.marca = marca;
        this.modelo = modelo;
    }

    public int insertar(Connection con) {
        int resultado = 0;
        try {
            String sql = "INSERT INTO vehiculos (matricula, propietario, marca_carro, modelo_carro) VALUES(?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, matricula);
            ps.setString(2, dueño);
            ps.setString(3, marca);
            ps.setString(4, modelo);
            return ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            return resultado;
        }
    }

    public int borrar(Connection con) {
        int resultado = 0;
        try {
            String sql = "DELETE FROM vehiculos WHERE matricula = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, matricula);
            return ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            return resultado;
        }
    }

    public int actualizar(Connection con) {
        int resultado = 0;
        try {
            String sql = "UPDATE vehiculos SET propietario = ?, marca_carro = ?, modelo_carro = ? WHERE matricula = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, dueño.trim());
            ps.setString(2, marca.trim());
            ps.setString(3, modelo.trim());
            ps.setString(4, matricula.trim());
            return ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            return resultado;
        }
    }

}
