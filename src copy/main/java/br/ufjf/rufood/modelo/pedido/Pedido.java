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

import br.ufjf.rufood.excecao.CodigoEntregaInvalidoException;
import br.ufjf.rufood.excecao.OperacaoInvalidaException;
import br.ufjf.rufood.excecao.TransicaoInvalidaException;
import br.ufjf.rufood.modelo.Endereco;
import br.ufjf.rufood.modelo.Identificavel;
import br.ufjf.rufood.modelo.motoboy.Motoboy;
import br.ufjf.rufood.modelo.pedido.situacao.AguardandoAceite;
import br.ufjf.rufood.modelo.pedido.situacao.EmPreparo;
import br.ufjf.rufood.modelo.pedido.situacao.Entregue;
import br.ufjf.rufood.modelo.pedido.situacao.SituacaoPedido;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Pedido feito por um Cliente a um Restaurante e entregue por um Motoboy.
 *
 * O pedido guarda os ids dos participantes e uma cópia dos dados que
 * importam para o histórico (nomes, endereços, preços). Assim o histórico
 * continua consistente mesmo que alguém edite o perfil depois.
 *
 * Todas as mudanças de situação passam pelo objeto SituacaoPedido, que
 * decide (polimorficamente) se a transição é permitida.
 */
public class Pedido implements Identificavel {

    private int id;
    private final int idCliente;
    private final String nomeCliente;
    private final int idRestaurante;
    private final String nomeRestaurante;
    private final Endereco enderecoRetirada;
    private final Endereco enderecoEntrega;
    private final List<ItemPedido> itens;
    private final String codigoCupom;
    private final BigDecimal subtotal;
    private final BigDecimal desconto;
    private final BigDecimal frete;
    private final int distancia;
    private final String codigoEntrega;
    private final LocalDateTime dataCriacao;

    private SituacaoPedido situacao = new AguardandoAceite();
    private int idMotoboy;
    private String nomeMotoboy = "";
    private LocalDateTime dataEntrega;
    private Avaliacao avaliacao;

    public Pedido(int idCliente, String nomeCliente, int idRestaurante, String nomeRestaurante,
            Endereco enderecoRetirada, Endereco enderecoEntrega, List<ItemPedido> itens,
            String codigoCupom, BigDecimal subtotal, BigDecimal desconto, BigDecimal frete,
            int distancia, String codigoEntrega, LocalDateTime dataCriacao) {
        this.idCliente = idCliente;
        this.nomeCliente = nomeCliente;
        this.idRestaurante = idRestaurante;
        this.nomeRestaurante = nomeRestaurante;
        this.enderecoRetirada = enderecoRetirada;
        this.enderecoEntrega = enderecoEntrega;
        this.itens = new ArrayList<>(itens);
        this.codigoCupom = codigoCupom == null ? "" : codigoCupom;
        this.subtotal = subtotal;
        this.desconto = desconto;
        this.frete = frete;
        this.distancia = distancia;
        this.codigoEntrega = codigoEntrega;
        this.dataCriacao = dataCriacao;
    }

    // ------------------------------------------------------------------
    // Transições de situação
    // ------------------------------------------------------------------

    public void aceitar() throws TransicaoInvalidaException {
        situacao = situacao.aceitar();
    }

    public void recusar() throws TransicaoInvalidaException {
        situacao = situacao.recusar();
    }

    /** Um motoboy assume o pedido. Só vale para pedidos em preparo e ainda sem entregador. */
    public void atribuirMotoboy(Motoboy motoboy) throws OperacaoInvalidaException {
        if (!(situacao instanceof EmPreparo)) {
            throw new OperacaoInvalidaException("Só é possível assumir pedidos que estão em preparo.");
        }
        if (temMotoboy()) {
            throw new OperacaoInvalidaException("Este pedido já foi assumido por outro motoboy.");
        }
        this.idMotoboy = motoboy.getId();
        this.nomeMotoboy = motoboy.getNome();
    }

    /** O motoboy retira o pedido no restaurante. */
    public void sairParaEntrega() throws TransicaoInvalidaException, OperacaoInvalidaException {
        if (!temMotoboy()) {
            throw new OperacaoInvalidaException("O pedido ainda não tem motoboy.");
        }
        situacao = situacao.sairParaEntrega();
    }

    /**
     * Encerra a entrega. A situação é verificada antes do código, então não
     * dá para encerrar um pedido que não saiu do restaurante.
     */
    public void concluirEntrega(String codigoInformado)
            throws TransicaoInvalidaException, CodigoEntregaInvalidoException {
        SituacaoPedido proxima = situacao.concluirEntrega();
        if (codigoInformado == null || !codigoEntrega.equals(codigoInformado.trim())) {
            throw new CodigoEntregaInvalidoException();
        }
        situacao = proxima;
        dataEntrega = LocalDateTime.now();
    }

    /** Registra a avaliação do cliente (uma única vez, após a entrega). */
    public void registrarAvaliacao(Avaliacao avaliacao) throws OperacaoInvalidaException {
        if (!(situacao instanceof Entregue)) {
            throw new OperacaoInvalidaException("Só é possível avaliar pedidos entregues.");
        }
        if (foiAvaliado()) {
            throw new OperacaoInvalidaException("Este pedido já foi avaliado.");
        }
        this.avaliacao = avaliacao;
    }

    // ------------------------------------------------------------------
    // Valores derivados
    // ------------------------------------------------------------------

    /** Total pago pelo cliente (itens - desconto + frete). */
    public BigDecimal getTotal() {
        return subtotal.subtract(desconto).add(frete);
    }

    /** Volume = quantidade total de itens do pedido. */
    public int getVolume() {
        int volume = 0;
        for (ItemPedido item : itens) {
            volume += item.getQuantidade();
        }
        return volume;
    }

    public BigDecimal getGorjeta() {
        return avaliacao == null ? BigDecimal.ZERO.setScale(2) : avaliacao.getGorjeta();
    }

    /** Ganho do motoboy nesta entrega: frete + gorjeta. */
    public BigDecimal getGanhoMotoboy() {
        return frete.add(getGorjeta());
    }

    public boolean estaEmAndamento() {
        return situacao.estaEmAndamento();
    }

    public boolean temMotoboy() {
        return idMotoboy != 0;
    }

    public boolean foiAvaliado() {
        return avaliacao != null;
    }

    /** Resumo textual dos itens: "2x Pizza, 1x Refrigerante". */
    public String getDescricaoItens() {
        StringBuilder sb = new StringBuilder();
        for (ItemPedido item : itens) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(item);
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // Restauração a partir do arquivo
    // ------------------------------------------------------------------

    public void restaurarSituacao(SituacaoPedido situacao) {
        this.situacao = situacao;
    }

    public void restaurarMotoboy(int idMotoboy, String nomeMotoboy) {
        this.idMotoboy = idMotoboy;
        this.nomeMotoboy = nomeMotoboy == null ? "" : nomeMotoboy;
    }

    public void restaurarDataEntrega(LocalDateTime dataEntrega) {
        this.dataEntrega = dataEntrega;
    }

    public void restaurarAvaliacao(Avaliacao avaliacao) {
        this.avaliacao = avaliacao;
    }

    // ------------------------------------------------------------------
    // Getters
    // ------------------------------------------------------------------

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public int getIdRestaurante() {
        return idRestaurante;
    }

    public String getNomeRestaurante() {
        return nomeRestaurante;
    }

    public Endereco getEnderecoRetirada() {
        return enderecoRetirada;
    }

    public Endereco getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public List<ItemPedido> getItens() {
        return new ArrayList<>(itens);
    }

    public String getCodigoCupom() {
        return codigoCupom;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public BigDecimal getFrete() {
        return frete;
    }

    public int getDistancia() {
        return distancia;
    }

    public String getCodigoEntrega() {
        return codigoEntrega;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public SituacaoPedido getSituacao() {
        return situacao;
    }

    public int getIdMotoboy() {
        return idMotoboy;
    }

    public String getNomeMotoboy() {
        return nomeMotoboy;
    }

    public LocalDateTime getDataEntrega() {
        return dataEntrega;
    }

    public Avaliacao getAvaliacao() {
        return avaliacao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Pedido)) {
            return false;
        }
        return id == ((Pedido) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "Pedido " + id + " - " + nomeRestaurante + " (" + situacao.getNome() + ")";
    }
}
