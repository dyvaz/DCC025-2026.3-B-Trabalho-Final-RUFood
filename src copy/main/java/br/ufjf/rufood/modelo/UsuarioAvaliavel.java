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
import br.ufjf.rufood.util.Validador;

/**
 * Classe abstrata intermediária para os usuários que recebem avaliações
 * (Restaurante e Motoboy). Implementa a interface Avaliavel uma única vez,
 * evitando código repetido nas duas subclasses.
 *
 * Guarda a soma das estrelas e a quantidade de avaliações; a média é uma
 * propriedade derivada (calculada, não armazenada).
 */
public abstract class UsuarioAvaliavel extends Usuario implements Avaliavel {

    private int somaEstrelas;
    private int quantidadeAvaliacoes;

    protected UsuarioAvaliavel(String nome, String email, String senha) throws DadoInvalidoException {
        super(nome, email, senha);
    }

    @Override
    public void registrarAvaliacao(int estrelas) throws DadoInvalidoException {
        Validador.estrelas(getTipo(), estrelas);
        somaEstrelas += estrelas;
        quantidadeAvaliacoes++;
    }

    @Override
    public double getMediaAvaliacoes() {
        if (quantidadeAvaliacoes == 0) {
            return 0;
        }
        return (double) somaEstrelas / quantidadeAvaliacoes;
    }

    @Override
    public int getQuantidadeAvaliacoes() {
        return quantidadeAvaliacoes;
    }

    public int getSomaEstrelas() {
        return somaEstrelas;
    }

    /** Restaura os contadores lidos do arquivo de dados. */
    public void restaurarAvaliacoes(int somaEstrelas, int quantidadeAvaliacoes) {
        this.somaEstrelas = Math.max(0, somaEstrelas);
        this.quantidadeAvaliacoes = Math.max(0, quantidadeAvaliacoes);
    }
}
