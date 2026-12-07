/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.modelo.pedido.situacao;

import br.ufjf.rufood.excecao.TransicaoInvalidaException;

/**
 * Situação (estado) de um pedido - classe abstrata.
 *
 * Fluxo permitido:
 *   Aguardando aceite -> Em preparo -> Em entrega -> Entregue
 *   Aguardando aceite -> Recusado
 *
 * Por padrão, TODA transição é inválida e lança TransicaoInvalidaException.
 * Cada subclasse sobrescreve (polimorfismo) apenas as transições que ela
 * permite. Assim é impossível, por exemplo, encerrar a entrega de um pedido
 * que ainda está em preparo: EmPreparo não sobrescreve concluirEntrega().
 */
public abstract class SituacaoPedido {

    /** Nome exibido para o usuário e gravado no arquivo. */
    public abstract String getNome();

    /**
     * Posição na linha do tempo do pedido (0 a 3) para a barra de progresso.
     * Recusado devolve -1 (fora do fluxo normal).
     */
    public abstract int getEtapa();

    /** Restaurante aceita o pedido. */
    public SituacaoPedido aceitar() throws TransicaoInvalidaException {
        throw new TransicaoInvalidaException(getNome(), "aceitar o pedido");
    }

    /** Restaurante recusa o pedido. */
    public SituacaoPedido recusar() throws TransicaoInvalidaException {
        throw new TransicaoInvalidaException(getNome(), "recusar o pedido");
    }

    /** Motoboy retira o pedido no restaurante: o pedido sai para entrega. */
    public SituacaoPedido sairParaEntrega() throws TransicaoInvalidaException {
        throw new TransicaoInvalidaException(getNome(), "sair para entrega");
    }

    /** Motoboy encerra a entrega com o código do cliente. */
    public SituacaoPedido concluirEntrega() throws TransicaoInvalidaException {
        throw new TransicaoInvalidaException(getNome(), "encerrar a entrega");
    }

    /** Pedidos em andamento contam para o limite do restaurante. */
    public boolean estaEmAndamento() {
        return true;
    }

    /**
     * Fábrica usada pela persistência: recria a situação a partir do nome
     * gravado no arquivo. Método estático: pertence à classe, não a um objeto.
     */
    public static SituacaoPedido criarPorNome(String nome) {
        if (EmPreparo.NOME.equals(nome)) {
            return new EmPreparo();
        }
        if (EmEntrega.NOME.equals(nome)) {
            return new EmEntrega();
        }
        if (Entregue.NOME.equals(nome)) {
            return new Entregue();
        }
        if (Recusado.NOME.equals(nome)) {
            return new Recusado();
        }
        return new AguardandoAceite();
    }

    @Override
    public String toString() {
        return getNome();
    }
}
