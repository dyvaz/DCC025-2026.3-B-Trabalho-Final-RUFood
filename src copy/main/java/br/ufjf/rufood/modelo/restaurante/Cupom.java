/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo.restaurante;

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.util.Validador;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Cupom de desconto criado por um restaurante (classe abstrata).
 *
 * Cada subclasse sabe calcular o próprio desconto - polimorfismo:
 * quem fecha o pedido apenas chama cupom.calcularDesconto(subtotal),
 * sem precisar saber se o cupom é de valor fixo ou percentual.
 */
public abstract class Cupom {

    private String codigo;
    private LocalDate validade;
    private int idRestaurante;

    protected Cupom(String codigo, LocalDate validade) throws DadoInvalidoException {
        setCodigo(codigo);
        if (validade == null) {
            throw new DadoInvalidoException("Validade", "A data de validade é obrigatória.");
        }
        this.validade = validade;
    }

    /** Valor do desconto para um subtotal de itens. Nunca maior que o subtotal. */
    public abstract BigDecimal calcularDesconto(BigDecimal subtotal);

    /** Nome do tipo de cupom ("Valor fixo" ou "Percentual"). */
    public abstract String getTipo();

    /** Texto curto do benefício (ex.: "R$ 10,00 OFF" ou "15% OFF"). */
    public abstract String getDescricaoDesconto();

    /** Valor configurado (reais para fixo, percentual para percentual). */
    public abstract BigDecimal getValor();

    /** O cupom vale até o fim do dia da validade (inclusive). */
    public boolean estaValidoEm(LocalDate data) {
        return !data.isAfter(validade);
    }

    public String getCodigo() {
        return codigo;
    }

    /** Código sem espaços, em maiúsculas, com 3 a 20 caracteres. */
    private void setCodigo(String codigo) throws DadoInvalidoException {
        String limpo = Validador.obrigatorio("Código", codigo).toUpperCase();
        if (limpo.contains(" ") || limpo.length() < 3 || limpo.length() > 20) {
            throw new DadoInvalidoException("Código", "O código deve ter de 3 a 20 caracteres, sem espaços.");
        }
        this.codigo = limpo;
    }

    public LocalDate getValidade() {
        return validade;
    }

    public int getIdRestaurante() {
        return idRestaurante;
    }

    void setIdRestaurante(int idRestaurante) {
        this.idRestaurante = idRestaurante;
    }

    @Override
    public String toString() {
        return codigo + " - " + getDescricaoDesconto();
    }
}
