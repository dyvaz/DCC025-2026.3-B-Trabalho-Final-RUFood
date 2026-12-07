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

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Cartão com um número em destaque (saldo gasto, avaliação, ganhos...):
 * ícone e nome em cima, o valor grande no meio e uma observação embaixo.
 * Herda de Cartao. É só texto, sem animação.
 */
public class CartaoNumero extends Cartao {

    public CartaoNumero(String icone, Color cor, String titulo, String valor, String observacao) {
        super(new BorderLayout(0, 10));
        comMargem(18, 20, 18, 20);
        JLabel rotulo = Ui.comIcone(titulo, icone, Tema.PEQUENO + 0.5f, Tema.TEXTO_2);
        rotulo.setIcon(new Icone(icone, 18, cor)); // ícone na cor do assunto, texto na cor de tinta
        add(rotulo, BorderLayout.NORTH);

        JPanel base = Ui.coluna();
        base.add(Ui.esquerda(Ui.titulo(valor, Tema.TITULO_1)));
        if (observacao != null) {
            base.add(Ui.espacoV(4));
            base.add(Ui.esquerda(Ui.texto(observacao, Tema.MINIMO + 0.5f, Tema.TEXTO_3)));
        }
        add(base, BorderLayout.CENTER);
    }
}
