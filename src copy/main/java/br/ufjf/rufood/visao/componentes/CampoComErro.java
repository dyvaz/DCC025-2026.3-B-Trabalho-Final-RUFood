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

/**
 * Contrato dos campos de digitação que podem ser destacados em vermelho
 * quando a validação falha (CampoTexto e CampoSenha).
 */
public interface CampoComErro {

    void setErro(boolean erro);

    String getTexto();

    void setTexto(String texto);
}
