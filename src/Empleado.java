import java.sql.*;

public class Empleado {

    static String todos = "SELECT curp_emp AS curp, nombre_emp AS Nombre, sexo_emp AS sexo, fecha_nac_emp AS nacimiento, rol_emp AS rol, turno_emp AS turno, estado_emp AS estado, usr_emp AS usuario FROM empleados ORDER BY curp_emp";
    static String ids = "SELECT curp_emp FROM empleados ORDER BY curp_emp";

    String curp, nombre, sexo, fechaNacimiento, rol, turno, estado, usuario, nip;
    byte[] foto;

    public Empleado() {

    }

    public Empleado(String curp, String nombre, String sexo, String fechaNacimiento, String rol, String turno, String estado, String usuario, String nip, byte[] foto) {
        this.curp = curp;
        this.nombre = nombre;
        this.sexo = sexo;
        this.fechaNacimiento = fechaNacimiento;
        this.rol = rol;
        this.turno = turno;
        this.estado = estado;
        this.usuario = usuario;
        this.nip = nip;
        this.foto = foto;
    }

    public int insertar(Connection con){
        int resultado = 0;
        try {
            String sql = "INSERT INTO empleados (curp_emp, nombre_emp, sexo_emp, fecha_nac_emp, rol_emp, turno_emp, estado_emp, usr_emp, nip_emp, foto_emp) VALUES(?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, curp);
            ps.setString(2, nombre);
            ps.setString(3, sexo);
            ps.setString(4, fechaNacimiento);
            ps.setString(5, rol);
            ps.setString(6, turno);
            ps.setString(7, estado);
            ps.setString(8, usuario);
            ps.setString(9, nip);
            ps.setBytes(10, foto);
            return ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("ERROR: "+e.getMessage());
            return resultado;
        }
    }

    public int borrar(Connection con){
        int resultado = 0;
        try {
            String sql = "DELETE FROM empleados WHERE curp_emp = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, curp);
            return ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("ERROR: "+e.getMessage());
            return resultado;
        }
    }

    public int actualizar(Connection con){
        int resultado = 0;
        try {
            String sql = "UPDATE empleados SET nombre_emp = ?, sexo_emp = ?, fecha_nac_emp = ?, rol_emp = ?, turno_emp = ?, estado_emp = ?, usr_emp = ?, nip_emp = ?, foto_emp = ? WHERE curp_emp = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, nombre);
            ps.setString(2, sexo);
            ps.setString(3, fechaNacimiento);
            ps.setString(4, rol);
            ps.setString(5, turno);
            ps.setString(6, estado);
            ps.setString(7, usuario);
            ps.setString(8, nip);
            ps.setBytes(9, foto);
            ps.setString(10, curp);
            return ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("ERROR: "+e.getMessage());
            return resultado;
        }
    }

}
