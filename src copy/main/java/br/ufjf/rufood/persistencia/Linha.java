/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.persistencia;

import java.util.ArrayList;
import java.util.List;

/**
 * Monta e desmonta linhas de texto com campos separados por ponto e vírgula.
 *
 * Se o usuário digitar ";" ou quebrar linha em algum campo (ex.: descrição
 * do prato), o caractere é "escapado" com barra invertida para não quebrar
 * o arquivo:  ;  vira  \;   -   quebra de linha vira  \n   -   \  vira  \\
 * Como o escape é reversível, dá até para guardar uma lista dentro de um
 * campo (é assim que os itens de um pedido ficam na mesma linha do pedido).
 */
public final class Linha {

    public static final char SEPARADOR = ';';
    private static final char ESCAPE = '\\';

    private Linha() {
        // classe utilitária
    }

    /** Junta os campos em uma única linha, escapando os caracteres especiais. */
    public static String juntar(String... campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                sb.append(SEPARADOR);
            }
            sb.append(escapar(campos[i] == null ? "" : campos[i]));
        }
        return sb.toString();
    }

    /** Versão que recebe uma lista (útil para listas de tamanho variável). */
    public static String juntar(List<String> campos) {
        String[] vetor = new String[campos.size()];
        for (int i = 0; i < campos.size(); i++) {
            vetor[i] = campos.get(i);
        }
        return juntar(vetor);
    }

    /** Separa uma linha nos campos originais, desfazendo o escape. */
    public static String[] separar(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean escapando = false;
        for (int i = 0; i < linha.length(); i++) {
            char c = linha.charAt(i);
            if (escapando) {
                atual.append(c == 'n' ? '\n' : c);
                escapando = false;
            } else if (c == ESCAPE) {
                escapando = true;
            } else if (c == SEPARADOR) {
                campos.add(atual.toString());
                atual.setLength(0);
            } else {
                atual.append(c);
            }
        }
        campos.add(atual.toString());
        String[] vetor = new String[campos.size()];
        for (int i = 0; i < campos.size(); i++) {
            vetor[i] = campos.get(i);
        }
        return vetor;
    }

    private static String escapar(String texto) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c == ESCAPE || c == SEPARADOR) {
                sb.append(ESCAPE).append(c);
            } else if (c == '\n') {
                sb.append(ESCAPE).append('n');
            } else if (c != '\r') {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
