package com.juancamilocardona.sistemadiagnostico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DiagnosticoDAO {


    /**
     * Guarda un diagnóstico en la base de datos.
     *
     * Esta función permite registrar un nuevo diagnóstico realizado por el sistema experto.
     * Inserta en la tabla 'diagnosticos' el documento del usuario, la enfermedad detectada
     * y la lista de síntomas que fueron seleccionados en la interfaz.
     *
     * La información almacenada se utiliza posteriormente para:
     *  - Consultar el historial de diagnósticos por usuario.
     *  - Generar resúmenes estadísticos.
     *  - Exportar reportes en formato CSV.
     *
     * @param usuario   Documento del usuario que realiza el diagnóstico.
     * @param enfermedad Nombre de la enfermedad diagnosticada por el sistema.
     * @param sintomas  Lista de síntomas seleccionados por el usuario
     */
    public void guardar(String usuario, String enfermedad, String sintomas) {
        try {
            // Se obtiene la conexión a la base de datos
            Connection con = MySQLConnection.getInstance().getConnection();

            // Se crea un objeto Statement para ejecutar la consulta SQL
            Statement st = con.createStatement();

            // Se ejecuta la sentencia INSERT para guardar el diagnóstico
            st.executeUpdate(
                    "INSERT INTO diagnosticos(usuario_documento,enfermedad,sintomas) VALUES (" +
                            "'" + usuario + "','" + enfermedad + "','" + sintomas + "')"
            );

        } catch (Exception e) {
            // En caso de error, se imprime la traza para facilitar la depuración
            e.printStackTrace();
        }
    }

    /**
     * Obtiene el historial de diagnósticos de un usuario específico.
     *
     * Esta función consulta la tabla 'diagnosticos' de la base de datos y retorna
     * todos los registros que estén asociados al documento del usuario recibido
     * como parámetro.
     *
     * El resultado de esta consulta se utiliza para:
     *  - Mostrar el historial de diagnósticos en la interfaz.
     *  - Exportar el historial a un archivo CSV.
     *  - Consultar diagnósticos anteriores del usuario.
     *
     * @param usuario Documento del usuario del cual se desea obtener el historial.
     * @return ResultSet que contiene todos los diagnósticos del usuario.
     *         Retorna null si ocurre un error durante la consulta.
     */
    public ResultSet obtenerPorUsuario(String usuario) {
        try {
            // Se obtiene la conexión a la base de datos
            Connection con = MySQLConnection.getInstance().getConnection();

            // Se crea el objeto Statement para ejecutar la consulta SQL
            Statement st = con.createStatement();

            // Se ejecuta la consulta para obtener los diagnósticos del usuario
            return st.executeQuery(
                    "SELECT * FROM diagnosticos WHERE usuario_documento='" + usuario + "'"
            );

        } catch (Exception e) {
            // En caso de error, se imprime la traza y se retorna null
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Obtiene un resumen estadístico de los diagnósticos de un usuario.
     *
     * Esta función consulta la base de datos para contar cuántas veces ha sido
     * diagnosticada cada enfermedad a un usuario específico, agrupando los
     * resultados por enfermedad, categoría y recomendación.
     *
     * El resumen generado se utiliza principalmente para:
     *  - Mostrar estadísticas en la interfaz.
     *  - Generar reportes de resumen por usuario.
     *  - Exportar información consolidada en formato CSV.
     *
     * Los resultados se ordenan de forma descendente según la cantidad de veces
     * que aparece cada enfermedad.
     *
     * @param usuarioDocumento Documento del usuario del cual se desea obtener
     *                          el resumen de diagnósticos.
     * @return Lista de objetos ResumenDiagnostico con la enfermedad, su categoría,
     *         la recomendación asociada y la cantidad de veces diagnosticada.
     *         Retorna una lista vacía si no existen registros o si ocurre un error.
     */
    public List<ResumenDiagnostico> obtenerResumenPorUsuario(String usuarioDocumento) {

        List<ResumenDiagnostico> lista = new ArrayList<>();

        String sql = """
                SELECT 
                    e.nombre,
                    e.categoria,
                    e.recomendacion,
                    COUNT(*) AS veces
                FROM diagnosticos d, enfermedades e
                WHERE d.enfermedad = e.nombre
                AND d.usuario_documento = ?
                GROUP BY e.nombre, e.categoria, e.recomendacion
                ORDER BY veces DESC
                """;

        try {
            // Se obtiene la conexión a la base de datos
            Connection con = MySQLConnection.getInstance().getConnection();
            // Se prepara la consulta con un parámetro (documento del usuario)
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, usuarioDocumento);

            // Se ejecuta la consulta
            ResultSet rs = ps.executeQuery();

            // Se recorren los resultados y se construyen los objetos ResumenDiagnostico
            while (rs.next()) {
                String enf = rs.getString("nombre");
                String cat = rs.getString("categoria");
                String rec = rs.getString("recomendacion");
                int veces = rs.getInt("veces");

                lista.add(new ResumenDiagnostico(enf, cat, rec, veces));
            }

        } catch (Exception e) {
            // En caso de error, se imprime la traza de la excepción
            e.printStackTrace();
        }

        return lista;
    }


    /**
     * Exporta el historial de diagnósticos de un usuario a un archivo CSV.
     *
     * Esta función consulta la base de datos para obtener todos los diagnósticos
     * asociados a un usuario específico, utilizando su documento como identificador.
     * Además, obtiene el nombre del usuario a partir de la tabla 'usuarios'.
     *
     * La información se guarda en un archivo con formato CSV, lo cual permite:
     *  - Visualizar el historial en programas como Excel.
     *  - Generar reportes descargables.
     *  - Almacenar un respaldo de los diagnósticos realizados.
     *
     * El archivo generado contiene las siguientes columnas:
     *  - id del diagnóstico
     *  - documento del usuario
     *  - nombre del usuario
     *  - enfermedad diagnosticada
     *  - síntomas asociados al diagnóstico
     *
     * @param documento   Documento del usuario del cual se desea exportar el historial.
     * @param rutaArchivo Ruta completa donde se guardará el archivo CSV.
     */
    public void exportarHistorialCSV(String documento, String rutaArchivo) {

        String sql =
                "SELECT " +
                        "    d.id, " +
                        "    d.usuario_documento, " +
                        "    u.nombre AS nombre_usuario, " +
                        "    d.enfermedad, " +
                        "    d.sintomas " +
                        "FROM diagnosticos d, usuarios u " +
                        "WHERE d.usuario_documento = u.documento " +
                        "  AND d.usuario_documento = ?";

        try {
            // Se obtiene la conexión a la base de datos
            Connection con = MySQLConnection.getInstance().getConnection();
            // Se prepara la consulta SQL con el documento del usuario como parámetro
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, documento);

            // Se ejecuta la consulta (usando execute por compatibilidad con el driver)
            ps.execute();
            ResultSet rs = ps.getResultSet();

            // Se crea el archivo CSV en la ruta indicada
            try (java.io.PrintWriter pw = new java.io.PrintWriter(rutaArchivo)) {
                // Se escribe la cabecera del archivo
                pw.println("id,usuario,nombre,enfermedad,sintomas");

                // Se recorren los resultados y se escriben en el archivo
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String user = rs.getString("usuario_documento");
                    String nombre = rs.getString("nombre_usuario");
                    String enf = rs.getString("enfermedad");
                    String sin = rs.getString("sintomas");

                    // Se escriben los datos en formato CSV
                    pw.printf("%d,%s,%s,%s,%s%n",
                            id,
                            user,
                            nombre,
                            enf,
                            sin == null ? "" : sin.replace(",", " "));
                }
            }

            // Cerramos los recursos utilizados
            rs.close();
            ps.close();

        } catch (Exception e) {
            // En caso de error, se imprime la traza para depuración
            e.printStackTrace();
        }
    }

}
