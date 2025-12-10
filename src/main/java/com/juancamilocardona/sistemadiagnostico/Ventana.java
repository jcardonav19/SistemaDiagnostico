package com.juancamilocardona.sistemadiagnostico;

import javax.swing.*;
import java.awt.*;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class Ventana extends JFrame {

    JTextField txtDocumento = new JTextField();
    JTextField txtUsuario = new JTextField();
    JTextField txtEdad = new JTextField();

    private List<JCheckBox> checkboxesSintomas = new ArrayList<>();
    DiagnosticoDAO dao = new DiagnosticoDAO();

    
    /**
    * Constructor de la ventana principal del Sistema Experto Médico.
    * 
    * Se encarga de:
    * - Configurar el título, tamaño y distribución (layout) de la ventana.
    * - Agregar los campos de entrada para documento, nombre y edad.
    * - Cargar los síntomas desde la base de datos en la interfaz gráfica.
    * - Crear los botones principales: Diagnosticar, Ver Historial, Ver Resumen y Exportar CSV.
    * - Asignar las acciones a cada botón.
    * - Configurar el cierre de la ventana y mostrarla en pantalla.
    */
    public Ventana() {

        setTitle("Sistema Experto Médico");
        setSize(400, 600);
        setLayout(new GridLayout(0, 2));

        add(new JLabel("Documento:"));
        add(txtDocumento);

        add(new JLabel("Nombre:"));
        add(txtUsuario);

        add(new JLabel("Edad:"));
        add(txtEdad);

        cargarSintomasEnUI();

        JButton btn = new JButton("Diagnosticar");
        JButton ver = new JButton("Ver Historial");
        JButton btnResumen = new JButton("Ver resumen");
        JButton btnExportar = new JButton("Exportar CSV");

        add(btn);
        add(ver);
        add(btnResumen);
        add(btnExportar);

        btn.addActionListener(e -> {
            guardarUsuarioSiNoExiste();
            diagnosticar();
        });
        ver.addActionListener(e -> verHistorial());
        btnResumen.addActionListener(e -> verResumen());
        btnExportar.addActionListener(e -> exportarCSV());

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    /**
    * Carga los síntomas desde la base de datos y los muestra en la interfaz gráfica.
    * 
    * - Obtiene la lista de síntomas usando el DAO.
    * - Crea un JCheckBox por cada síntoma.
    * - Asigna el código del síntoma como propiedad interna del checkbox.
    * - Agrega cada checkbox a la ventana.
    * - Actualiza la interfaz al finalizar.
    * 
    * Si ocurre un error, muestra una alerta indicando que no se pudieron cargar los síntomas.
    */
    private void cargarSintomasEnUI() {
        try {
            SintomaDAO dao = new SintomaDAO();
            List<Sintoma> lista = dao.obtenerTodos();

            for (Sintoma s : lista) {
                JCheckBox cb = new JCheckBox(s.getDescripcion());

                cb.putClientProperty("codigo", s.getCodigo());

                checkboxesSintomas.add(cb);
                add(cb);
            }

            revalidate();
            repaint();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error cargando síntomas desde la base de datos");
        }
    }

    /**
    * Realiza el diagnóstico del paciente según los síntomas seleccionados.
    * 
    * - Obtiene los síntomas marcados por el usuario.
    * - Envía los síntomas a Prolog para obtener un diagnóstico.
    * - Si no hay resultado, muestra un mensaje de alerta.
    * - Si hay resultado, muestra la enfermedad y la recomendación.
    * - Guarda el diagnóstico en la base de datos junto con el documento del usuario.
    */
    private void diagnosticar() {
        String sintomasSeleccionados = obtenerSintomasSeleccionados();
        System.out.println("Síntomas enviados a Prolog: " + sintomasSeleccionados);

        String respuesta = PrologQueryExecutor.diagnosticar(sintomasSeleccionados);

        if (respuesta == null) {
            mostrarAlerta("No se encontró diagnóstico.");
        } else {
            String[] partes = respuesta.split("\\|");

            mostrarAlerta("Enfermedad: " + partes[0] +
                            "\nRecomendación: " + partes[1]);

            dao.guardar(txtDocumento.getText(), partes[0], sintomasSeleccionados);
        }
    }

    /**
    * Obtiene los síntomas que el usuario ha seleccionado en la interfaz.
    * 
    * - Recorre todos los checkboxes de síntomas.
    * - Toma el código de cada síntoma que esté marcado.
    * - Construye una lista en formato compatible con Prolog.
    * 
    * Retorna una cadena con los síntomas seleccionados
    */
    private String obtenerSintomasSeleccionados() {
        StringBuilder sb = new StringBuilder("[");

        for (JCheckBox cb : checkboxesSintomas) {
            if (cb.isSelected()) {
                String codigo = (String) cb.getClientProperty("codigo");
                sb.append(codigo).append(",");
            }
        }
        if (sb.length() > 1 && sb.charAt(sb.length() - 1) == ',') {
            sb.deleteCharAt(sb.length() - 1);
        }

        sb.append("]");
        return sb.toString();
    }


    /**
    * Muestra el historial de diagnósticos de un usuario.
    * 
    * - Toma el documento ingresado por el usuario.
    * - Valida que no esté vacío.
    * - Consulta los datos del usuario y su historial de diagnósticos.
    * - Muestra en pantalla el nombre del usuario y todas sus enfermedades con síntomas.
    * 
    * Si ocurre un error durante la consulta, muestra un mensaje de alerta.
    */
    private void verHistorial() {

        String documento = txtDocumento.getText().trim().toUpperCase();
        if (documento.isEmpty()) {
            mostrarAlerta("Ingrese un documento");
            return;
        }

        DiagnosticoDAO dao = new DiagnosticoDAO();
        UsuarioDAO usuarioDao = new UsuarioDAO();
        ResultSet rs = dao.obtenerPorUsuario(documento);


        StringBuilder sb = new StringBuilder("Historial de " + documento + ":\n");

        try {
            Usuario usuario = usuarioDao.obtenerPorDocumento(documento);
            if (usuario != null) {
                sb.append(usuario.getNombre() + "\n\n");
            }
            while (rs != null && rs.next()) {
                String enf = rs.getString("enfermedad");
                String sin = rs.getString("sintomas");
                sb.append("Enfermedad: ").append(enf)
                        .append("\nSíntomas: ").append(sin)
                        .append("\n------------------------\n");
            }
            mostrarAlerta(sb.toString());

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error al leer historial");
        }
    }

    /**
    * Muestra un resumen general de los diagnósticos de un usuario.
    * 
    * - Obtiene el documento ingresado.
    * - Valida que no esté vacío.
    * - Consulta un resumen de diagnósticos del usuario.
    * - Muestra por cada enfermedad su categoría, recomendación y cuántas veces ha sido diagnosticada.
    * - También muestra el nombre del usuario si existe en la base de datos.
    * 
    * Si no hay diagnósticos registrados, muestra un mensaje de alerta.
    */
    private void verResumen() {
        String documento = txtDocumento.getText().trim();
        if (documento.isEmpty()) {
            mostrarAlerta("Ingrese un documento");
            return;
        }

        DiagnosticoDAO dao = new DiagnosticoDAO();
        List<ResumenDiagnostico> lista = dao.obtenerResumenPorUsuario(documento);

        if (lista.isEmpty()) {
            mostrarAlerta("No hay diagnósticos para este usuario");
            return;
        }

        try {
            UsuarioDAO usuarioDao = new UsuarioDAO();
            Usuario usuario = usuarioDao.obtenerPorDocumento(documento);
            StringBuilder sb = new StringBuilder("Resumen de diagnósticos de " + documento + ":\n");
            if (usuario != null) {
                sb.append(usuario.getNombre() + "\n\n");
            }
            for (ResumenDiagnostico r : lista) {
                sb.append("Enfermedad: ").append(r.getEnfermedad()).append("\n")
                        .append("Categoría: ").append(r.getCategoria()).append("\n")
                        .append("Recomendación: ").append(r.getRecomendacion()).append("\n")
                        .append("Veces diagnosticada: ").append(r.getVeces()).append("\n")
                        .append("---------------------------------\n");
            }

            mostrarAlerta(sb.toString());
        } catch (Exception e) {

        }

    }

    /**
    * Exporta el historial de diagnósticos de un usuario en un archivo CSV.
    * 
    * - Obtiene el documento ingresado por el usuario.
    * - Valida que no esté vacío.
    * - Genera un archivo CSV con el historial del usuario.
    * - Muestra la ruta donde se guardó el archivo.
    */
    private void exportarCSV() {
        String documento = txtDocumento.getText().trim().toUpperCase();
        if (documento.isEmpty()) {
            mostrarAlerta("Ingrese un documento");
            return;
        }

        String ruta = "historial_" + documento + ".csv";

        DiagnosticoDAO dao = new DiagnosticoDAO();
        dao.exportarHistorialCSV(documento, ruta);

        mostrarAlerta("CSV generado en:\n" + new java.io.File(ruta).getAbsolutePath());
    }

    /**
    * Guarda un usuario en la base de datos solo si no existe previamente.
    * 
    * - Obtiene los datos ingresados: documento, nombre y edad.
    * - Valida que el documento y el nombre no estén vacíos.
    * - Valida que la edad sea un número correcto si fue ingresada.
    * - Consulta si el usuario ya existe en la base de datos.
    * - Si no existe, crea y guarda el nuevo usuario.
    * 
    * Si ocurre algún error, muestra un mensaje de alerta.
    */
    private void guardarUsuarioSiNoExiste() {
        String documento = txtDocumento.getText().trim();
        String nombre = txtUsuario.getText().trim();
        String edadTexto = txtEdad.getText().trim();

        if (documento.isEmpty()) {
            mostrarAlerta("Por favor ingresa el documento del usuario.");
            return;
        }

        if (nombre.isEmpty()) {
            mostrarAlerta("Por favor ingresa el nombre del usuario.");
            return;
        }

        Integer edad = null;
        if (!edadTexto.isEmpty()) {
            try {
                edad = Integer.parseInt(edadTexto);
            } catch (NumberFormatException e) {
                mostrarAlerta("La edad debe ser un número entero.");
                return;
            }
        }

        try {
            UsuarioDAO usuarioDAO = new UsuarioDAO();

            Usuario existente = usuarioDAO.obtenerPorDocumento(documento);

            if (existente == null) {
                Usuario nuevo = new Usuario(documento, nombre, edad);
                usuarioDAO.insertar(nuevo);
            }
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error al guardar el usuario: " + e.getMessage());
        }
    }

    /**
    * Muestra un mensaje de alerta en una ventana emergente.
    * 
    * - Recibe un texto como mensaje.
    * - Muestra el mensaje usando un cuadro de diálogo.
    */
    private void mostrarAlerta(String mensaje) {
        JOptionPane.showMessageDialog(this,
                mensaje);
    }
}
