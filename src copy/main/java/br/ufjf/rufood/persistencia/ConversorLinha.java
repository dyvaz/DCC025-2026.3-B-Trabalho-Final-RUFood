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

import br.ufjf.rufood.excecao.DadoInvalidoException;

/**
 * Contrato genérico para transformar um objeto em uma linha de texto e
 * vice-versa. Cada entidade gravada em arquivo tem o seu conversor
 * (pacote persistencia.conversor); o ArquivoTexto só conhece esta interface.
 *
 * @param <T> tipo do objeto convertido
 */
public interface ConversorLinha<T> {

    /** Gera a linha que será gravada no arquivo. */
    String paraLinha(T objeto);

    /**
     * Reconstrói o objeto a partir dos campos da linha.
     * Pode devolver null para indicar que a linha deve ser ignorada.
     */
    T deLinha(String[] campos) throws DadoInvalidoException;
}
