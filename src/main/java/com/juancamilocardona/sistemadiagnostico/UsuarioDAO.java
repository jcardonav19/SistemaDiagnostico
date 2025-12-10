package com.juancamilocardona.sistemadiagnostico;

import java.sql.*;

public class UsuarioDAO {

    /**
     * Inserta un nuevo usuario en la base de datos.
     *
     * Esta función permite registrar un usuario en la tabla 'usuarios' utilizando
     * como llave primaria el documento de identificación. También almacena el
     * nombre y la edad del usuario.
     *
     * @param usuario Objeto de tipo Usuario que contiene el documento, nombre
     *                y edad del usuario a registrar en la base de datos.
     */
    public void insertar(Usuario usuario) {
        try {
            // Se obtiene la conexión a la base de datos
            Connection con = MySQLConnection.getInstance().getConnection();

            // Se crea el objeto Statement para ejecutar la consulta SQL
            Statement st = con.createStatement();

            // Se ejecuta la sentencia INSERT para almacenar el usuario
            st.executeUpdate(
                    "INSERT INTO usuarios(documento, nombre,edad) VALUES (" +
                            "'" + usuario.getDocumento()+ "', '" + usuario.getNombre() + "'," + usuario.getEdad() + ")"
            );

        } catch (Exception e) {
            // En caso de error, se imprime la traza para depuración
            e.printStackTrace();
        }
    }

    /**
     * Obtiene un usuario a partir de su documento de identificación.
     *
     * Esta función consulta la tabla 'usuarios' de la base de datos y busca
     * un registro que coincida con el documento recibido como parámetro.
     *
     * Si el usuario no se encuentra registrado, la función retorna null.
     *
     * @param documento Documento de identificación del usuario que se desea buscar.
     * @return Objeto Usuario con los datos del registro encontrado,
     *         o null si el usuario no existe.
     * @throws SQLException Si ocurre un error durante la consulta a la base de datos.
     */
    public Usuario obtenerPorDocumento(String documento) throws SQLException {
        // Se obtiene la conexión a la base de datos
        Connection con = MySQLConnection.getInstance().getConnection();

        // Se crea el objeto Statement para ejecutar la consulta
        Statement st = con.createStatement();

        // Se ejecuta la consulta para buscar el usuario por su documento
        ResultSet rs = st.executeQuery("SELECT * FROM usuarios WHERE documento='" + documento + "'");

        // Si se encuentra un registro, se construye el objeto Usuario
        if (rs.next()) {
            return new Usuario(
                    rs.getString("documento"),
                    rs.getString("nombre"),
                    rs.getInt("edad")
            );
        }

        // Si no se encuentra el usuario, se retorna null
        return null;
    }
}
