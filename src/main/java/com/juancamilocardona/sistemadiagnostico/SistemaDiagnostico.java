/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.juancamilocardona.sistemadiagnostico;

import org.jpl7.Query;

/**
 *
 * @author GEIDG
 */
public class SistemaDiagnostico {

    public static void main(String[] args) {
        String rules = "consult('prolog.pl')";
        Query q = new Query(rules);

        if (q.hasSolution()) {
            System.out.println("Prolog cargado correctamente");
        }

        FactsBuilder.construirFactsEnfermedad();

        new Ventana();
    }
}
