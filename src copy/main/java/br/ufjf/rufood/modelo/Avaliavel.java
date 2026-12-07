/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo;

import br.ufjf.rufood.excecao.DadoInvalidoException;

/**
 * Contrato de quem pode receber avaliações de 1 a 5 estrelas do Cliente.
 * No RUFood, Restaurante e Motoboy são avaliáveis.
 */
public interface Avaliavel {

    /** Nota mínima e máxima aceitas (constantes implicitamente public static final). */
    int ESTRELAS_MINIMAS = 1;
    int ESTRELAS_MAXIMAS = 5;

    /** Registra uma nova avaliação (1 a 5). */
    void registrarAvaliacao(int estrelas) throws DadoInvalidoException;

    /** Média das avaliações recebidas (0 quando ainda não há avaliações). */
    double getMediaAvaliacoes();

    int getQuantidadeAvaliacoes();
}
