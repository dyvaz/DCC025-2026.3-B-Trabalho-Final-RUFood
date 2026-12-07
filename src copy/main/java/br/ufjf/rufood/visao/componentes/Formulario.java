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

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.excecao.RUFoodException;
import java.awt.Component;
import java.util.HashMap;
import java.util.Map;

/**
 * Liga os campos da tela aos nomes de campo usados nas validações.
 *
 * Quando o serviço lança DadoInvalidoException("CPF", ...), o formulário
 * procura no dicionário o campo registrado como "CPF" e mostra o erro
 * exatamente embaixo dele. Outros erros de regra viram notificação.
 */
public class Formulario {

    private final Map<String, CampoFormulario> campos = new HashMap<>();

    /** Registra um campo; aceita vários nomes (ex.: "Nome" e "Nome do item"). */
    public CampoFormulario registrar(CampoFormulario campo, String... nomes) {
        for (String nome : nomes) {
            campos.put(nome, campo);
        }
        return campo;
    }

    public void limparErros() {
        for (CampoFormulario campo : campos.values()) {
            campo.limparErro();
        }
    }

    /** Exibe o erro no campo certo (ou em uma notificação, se não houver campo). */
    public void tratar(RUFoodException erro, Component origem) {
        limparErros();
        if (erro instanceof DadoInvalidoException) {
            CampoFormulario campo = campos.get(((DadoInvalidoException) erro).getCampo());
            if (campo != null) {
                campo.mostrarErro(erro.getMessage());
                campo.getCampo().requestFocusInWindow();
                return;
            }
        }
        Notificacao.erro(origem, erro.getMessage());
    }
}
