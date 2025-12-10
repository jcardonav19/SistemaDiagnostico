package com.juancamilocardona.sistemadiagnostico;

import org.jpl7.Query;
import org.jpl7.Term;

import java.util.Map;

public class PrologQueryExecutor {

    public static void createDynamicFact(String fact){

        Query q = new Query(fact);

        if (q.hasSolution()) {
            System.out.println("Hecho dinámico agregado: " + fact);
        }

        q.close();
    }

    /**
     * Realiza un diagnóstico utilizando el sistema experto en Prolog.
     *
     * Esta función recibe una lista de síntomas en formato Prolog (por ejemplo:
     * [fiebre,tos,dolor_cabeza]) y consulta primero la regla:
     *
     *     coincide_sintomas/3
     *
     * Esta regla verifica si TODOS los síntomas ingresados por el usuario coinciden
     * completamente con los síntomas de alguna enfermedad registrada.
     *
     * En caso de que NO se encuentre ninguna coincidencia exacta con todos los síntomas,
     * la función llama automáticamente al método:
     *
     *     diagnostico(sintomas)
     *
     * el cual utiliza la regla 'diagnostico/3' definida en el archivo Prolog para
     * encontrar una enfermedad que coincida con AL MENOS UNO de los síntomas ingresados.
     *
     * De esta manera, el sistema siempre intenta dar un resultado, ya sea por coincidencia
     * completa o por coincidencia parcial.
     *
     * El resultado retornado tiene el siguiente formato:
     *
     *     enfermedad|recomendacion
     *
     * @param sintomas Lista de síntomas en formato Prolog.
     * @return Cadena con el nombre de la enfermedad y su recomendación separadas por "|".
     */
    public static String diagnosticar(String sintomas){

        String rule = "coincide_sintomas(" + sintomas + ",Enfermedad,Recomendacion)";
        Query q = new Query(rule);

        if (!q.hasSolution()) {
            q.close();
            return diagnostico(sintomas);
        }

        Map<String, Term> sol = q.nextSolution();

        String enfermedad = sol.get("Enfermedad").toString();
        String recomendacion = sol.get("Recomendacion").toString().replace("'", "");

        q.close();

        return enfermedad + "|" + recomendacion;
    }


    /**
     * Realiza un diagnóstico por coincidencia parcial de síntomas.
     *
     * Esta función consulta el sistema experto en Prolog utilizando la regla:
     *
     *     diagnostico/3
     *
     * La cual permite encontrar una enfermedad que coincida con AL MENOS UNO
     * de los síntomas ingresados por el usuario. Esta función se utiliza como
     * alternativa cuando no se encuentra una coincidencia exacta con todos
     * los síntomas.
     *
     * El resultado retornado tiene el siguiente formato:
     *
     *     enfermedad|recomendacion
     *
     * Si no se encuentra ninguna enfermedad que coincida parcial o totalmente,
     * la función retorna null.
     *
     * @param sintomas Lista de síntomas en formato Prolog
     *                 (por ejemplo: [fiebre,tos,dolor_cabeza]).
     * @return Cadena con el nombre de la enfermedad y su recomendación separadas
     *         por "|", o null si no se encuentra ningún resultado.
     */
    private static String diagnostico(String sintomas) {
        String rule = "diagnostico(" + sintomas + ",Enfermedad,Recomendacion)";
        Query q = new Query(rule);

        if (!q.hasSolution()) {
            q.close();
            return null;
        }

        Map<String, Term> sol = q.nextSolution();

        String enfermedad = sol.get("Enfermedad").toString();
        String recomendacion = sol.get("Recomendacion").toString().replace("'", "");

        q.close();

        return enfermedad + "|" + recomendacion;
    }
}
