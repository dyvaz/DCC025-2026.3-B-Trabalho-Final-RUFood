/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: Dyanna Vasconcelos Azevedo
 */
package br.ufjf.rufood.visao.componentes;

import br.ufjf.rufood.excecao.RUFoodException;

/**
 * Ação disparada pela interface que pode falhar por uma regra de negócio.
 * Interface de um único método: as telas passam lambdas como
 *   () -> servico.aceitarPedido(restaurante, pedido)
 * e o Dialogos.executar trata a exceção mostrando uma notificação.
 */
public interface Acao {

    void executar() throws RUFoodException;
}
