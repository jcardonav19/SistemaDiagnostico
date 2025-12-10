package com.juancamilocardona.sistemadiagnostico;

import java.sql.SQLException;
import java.util.List;

public class FactsBuilder {

    /**
     * Construye y carga dinámicamente los hechos de tipo enfermedad en Prolog.
     *
     * Esta función obtiene todas las enfermedades almacenadas en la base de datos
     * y, por cada una, construye un hecho en formato Prolog del tipo:
     *
     *   enfermedad(nombre, [lista_sintomas], 'recomendacion').
     *
     * Cada hecho generado se inserta dinámicamente en el motor de Prolog utilizando
     * el método createDynamicFact del PrologQueryExecutor. De esta forma, el sistema
     * experto puede trabajar con información proveniente directamente de la base
     * de datos, sin necesidad de definir los hechos de forma manual en el archivo .pl.
     *
     * @return true si el proceso finaliza correctamente.
     */
    public static boolean construirFactsEnfermedad(){

        EnfermedadDAO dao = new EnfermedadDAO();

        try{
            List<Enfermedad> lista = dao.obtenerTodas();

            for(Enfermedad e : lista){

                StringBuilder sb = new StringBuilder();
                sb.append("assertz(enfermedad(")
                        .append(e.getNombre().toLowerCase()).append(",")
                        .append("[").append(e.getSintomas()).append("],")
                        .append("'").append(e.getRecomendacion()).append("'))");

                PrologQueryExecutor.createDynamicFact(sb.toString());
            }

        } catch(SQLException e){
            System.out.println("Error cargando enfermedades");
        }

        return true;
    }
}

