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

/**
 * Contrato de toda entidade que possui um identificador numérico único.
 * O Repositorio genérico (Repositorio&lt;T extends Identificavel&gt;) só aceita
 * classes que assinam este contrato - assim ele consegue gerar e buscar ids
 * sem conhecer a classe concreta (Usuario, Pedido...).
 */
public interface Identificavel {

    int getId();

    void setId(int id);
}
