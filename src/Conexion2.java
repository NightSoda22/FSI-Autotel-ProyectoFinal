// Si tus otros archivos del proyecto tienen una línea "package ...;" hasta arriba,
// pon aquí la misma línea (en NetBeans se agrega sola si creas la clase con New > Java Class).

import java.awt.Image;
import java.io.InputStream;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class Conexion2 {

    Connection con;

    // Se conecta a la base de datos. Devuelve 1 si se pudo conectar y 0 si no.
    public int conectar(String servidor, String baseDatos, String usuario, String clave) {
        try {
            String direccion = "jdbc:mysql://" + servidor + ":3306/" + baseDatos + "?serverTimezone=UTC";
            con = DriverManager.getConnection(direccion, usuario, clave);
            return 1;
        } catch (SQLException ex) {
            System.out.println("Error al conectar: " + ex.getMessage());
            return 0;
        }
    }

    // Ejecuta un SELECT y muestra el resultado en una JTable (soporta imágenes BLOB)
    public void entablar(String consulta, JTable tabla) {
        try {
            Statement sentencia = con.createStatement();
            ResultSet resultado = sentencia.executeQuery(consulta);
            ResultSetMetaData metadatos = resultado.getMetaData();
            int totalColumnas = metadatos.getColumnCount();

            // Tamaño deseado para las miniaturas dentro de la tabla
            int anchoImagen = 60;
            int altoImagen = 60;
            boolean contieneImagenes = false;

            // Modelo de la tabla que no permite editar celdas y reconoce ImageIcon
            DefaultTableModel modelo = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int fila, int columna) {
                    return false;
                }

                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    for (int fila = 0; fila < getRowCount(); fila++) {
                        Object valor = getValueAt(fila, columnIndex);
                        if (valor != null) {
                            return valor.getClass();
                        }
                    }
                    return super.getColumnClass(columnIndex);
                }
            };

            // Nombres de las columnas
            for (int columna = 1; columna <= totalColumnas; columna++) {
                modelo.addColumn(metadatos.getColumnLabel(columna));
            }

            // Filas
            while (resultado.next()) {
                Object[] fila = new Object[totalColumnas];
                for (int columna = 1; columna <= totalColumnas; columna++) {
                    Object dato = resultado.getObject(columna);

                    // Si el dato es un arreglo de bytes (BLOB), lo convertimos a ImageIcon
                    if (dato instanceof byte[]) {
                        byte[] bytesImagen = (byte[]) dato;
                        if (bytesImagen.length > 0) {
                            ImageIcon iconoOriginal = new ImageIcon(bytesImagen);
                            Image imgEscalada = escalarImagen(iconoOriginal.getImage(), anchoImagen, altoImagen);
                            fila[columna - 1] = new ImageIcon(imgEscalada);
                            contieneImagenes = true;
                        } else {
                            fila[columna - 1] = null;
                        }
                    } else {
                        fila[columna - 1] = dato;
                    }
                }
                modelo.addRow(fila);
            }

            tabla.setModel(modelo);

            // Si la consulta trajo imágenes, ajustamos el alto de las filas para que se vean bien
            if (contieneImagenes) {
                tabla.setRowHeight(altoImagen + 8);
            } else {
                tabla.setRowHeight(22); // Alto normal si no hay imágenes
            }

            resultado.close();
            sentencia.close();
        } catch (SQLException ex) {
            System.out.println("Error al llenar la tabla: " + ex.getMessage());
        }
    }

    // Cambia el tamaño de una imagen (se usa en la etiqueta de la foto y en la tabla)
    public static Image escalarImagen(Image imagen, int ancho, int alto) {
        return imagen.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
    }

    // Llama a cualquier procedimiento almacenado.
    // Devuelve un arreglo: posición 0 = estado (1 o 0), posición 1 = mensaje
    public Object[] ejecutarCRUD(String nombreProcedimiento, Object[] valores) {

        // Se suman 2 porque el procedimiento tiene 2 parámetros de salida (estado y mensaje)
        int totalParametros = valores.length + 2;
        String marcadores = String.join(", ", Collections.nCopies(totalParametros, "?"));
        String sql = "{CALL " + nombreProcedimiento + "(" + marcadores + ")}";

        try {
            CallableStatement llamada = con.prepareCall(sql);

            // 1. Asignar los parámetros de entrada según su tipo en Java
            for (int i = 0; i < valores.length; i++) {
                int indice = i + 1;
                Object valor = valores[i];

                if (valor == null) {
                    llamada.setNull(indice, Types.NULL);
                } else if (valor instanceof byte[]) {
                    llamada.setBytes(indice, (byte[]) valor);
                } else if (valor instanceof InputStream) {
                    llamada.setBinaryStream(indice, (InputStream) valor);
                } else if (valor instanceof LocalDate) {
                    llamada.setDate(indice, java.sql.Date.valueOf((LocalDate) valor));
                } else if (valor instanceof LocalDateTime) {
                    llamada.setTimestamp(indice, Timestamp.valueOf((LocalDateTime) valor));
                } else {
                    llamada.setObject(indice, valor);
                }
            }

            // 2. Registrar los 2 parámetros de salida (los últimos)
            int posicionEstado = valores.length + 1;
            int posicionMensaje = valores.length + 2;
            llamada.registerOutParameter(posicionEstado, Types.INTEGER);
            llamada.registerOutParameter(posicionMensaje, Types.VARCHAR);

            // 3. Ejecutar y leer los resultados
            llamada.execute();
            Object[] resultado = new Object[2];
            resultado[0] = llamada.getInt(posicionEstado);
            resultado[1] = llamada.getString(posicionMensaje);

            llamada.close();
            return resultado;

        } catch (SQLException ex) {
            return new Object[]{0, "Error de conexión o del procedimiento: " + ex.getMessage()};
        }
    }

    public String obtenerDato(String consulta) {
        String resultado = "";
        try {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(consulta);
            while (rs.next()) {
                resultado = rs.getString(1);
            }
            return resultado;
        } catch (Exception e) {
            return resultado;
        }
    }

    public int desconectar() {
        try {
            con.close();
            return 1;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return 0;
        }
    }

    public void seleccionar(String consulta, JComboBox box) {
        ArrayList<String> datos = new ArrayList<>();
        try {
            Statement ps = con.createStatement();
            ResultSet rs = ps.executeQuery(consulta);
            while (rs.next()) {
                datos.add(rs.getString(1));
            }
            if (datos.size() > 0) {
                DefaultComboBoxModel cbm = new DefaultComboBoxModel(datos.toArray());
                box.setModel(cbm);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

}
