/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo.pedido;

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.util.Validador;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Avaliação feita pelo Cliente após a entrega: estrelas para o restaurante
 * e para o motoboy, e uma gorjeta opcional (zero quando não houver).
 * É criada uma única vez e depois apenas consultada (imutável).
 */
public class Avaliacao {

    private final int estrelasRestaurante;
    private final int estrelasMotoboy;
    private final BigDecimal gorjeta;
    private final LocalDateTime data;

    public Avaliacao(int estrelasRestaurante, int estrelasMotoboy, BigDecimal gorjeta, LocalDateTime data)
            throws DadoInvalidoException {
        this.estrelasRestaurante = Validador.estrelas("restaurante", estrelasRestaurante);
        this.estrelasMotoboy = Validador.estrelas("motoboy", estrelasMotoboy);
        this.gorjeta = Validador.naoNegativo("Gorjeta", gorjeta == null ? BigDecimal.ZERO : gorjeta);
        this.data = data;
    }

    public int getEstrelasRestaurante() {
        return estrelasRestaurante;
    }

    public int getEstrelasMotoboy() {
        return estrelasMotoboy;
    }

    public BigDecimal getGorjeta() {
        return gorjeta;
    }

    public boolean temGorjeta() {
        return gorjeta.compareTo(BigDecimal.ZERO) > 0;
    }

    public LocalDateTime getData() {
        return data;
    }
}
