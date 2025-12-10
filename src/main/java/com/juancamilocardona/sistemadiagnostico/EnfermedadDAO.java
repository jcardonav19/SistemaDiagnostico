package com.juancamilocardona.sistemadiagnostico;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EnfermedadDAO {

    /**
     * Obtiene todas las enfermedades registradas en la base de datos.
     *
     * Esta función consulta la tabla 'enfermedades' y recupera todas las
     * enfermedades almacenadas junto con sus síntomas y recomendaciones.
     *
     * @return Lista de objetos Enfermedad con el nombre, los síntomas
     *         y la recomendación de cada registro almacenado.
     * @throws SQLException Si ocurre un error durante la consulta a la base de datos.
     */
    public List<Enfermedad> obtenerTodas() throws SQLException {

        // Lista donde se almacenarán todas las enfermedades obtenidas
        List<Enfermedad> lista = new ArrayList<>();
        // Se obtiene la conexión a la base de datos
        Connection con = MySQLConnection.getInstance().getConnection();
        // Se crea el objeto Statement para ejecutar la consulta SQL
        Statement st = con.createStatement();

        // Se ejecuta la consulta para obtener todas las enfermedades
        ResultSet rs = st.executeQuery("SELECT * FROM enfermedades");

        // Se recorren los resultados y se convierten en objetos Enfermedad
        while (rs.next()) {
            lista.add(new Enfermedad(
                    rs.getString("nombre"),
                    rs.getString("sintomas"),
                    rs.getString("recomendacion")
            ));
        }

        // Se retorna la lista con todas las enfermedades
        return lista;
    }
}
