/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.excecao;

/**
 * Lançada quando um dado de entrada não passa na validação
 * (nome curto, CPF/CNPJ inválido, preço negativo, campo vazio etc.).
 * Guarda o nome do campo para a tela destacar exatamente onde está o erro.
 */
public class DadoInvalidoException extends RUFoodException {

    private final String campo;

    public DadoInvalidoException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    /** Nome do campo que gerou o erro (ex.: "CPF", "Preço"). */
    public String getCampo() {
        return campo;
    }
}
