/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.persistencia.conversor;

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.modelo.Endereco;
import br.ufjf.rufood.modelo.pedido.Avaliacao;
import br.ufjf.rufood.modelo.pedido.ItemPedido;
import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.modelo.pedido.situacao.SituacaoPedido;
import br.ufjf.rufood.persistencia.ConversorLinha;
import br.ufjf.rufood.persistencia.Linha;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Converte os pedidos (arquivo pedidos.txt), um por linha. Formato:
 *   id;idCliente;nomeCliente;idRestaurante;nomeRestaurante;
 *   retirada;xRetirada;yRetirada;entrega;xEntrega;yEntrega;
 *   itens;cupom;subtotal;desconto;frete;distancia;codigoEntrega;dataCriacao;
 *   situacao;idMotoboy;nomeMotoboy;dataEntrega;avaliacao
 *
 * Os campos "itens" e "avaliacao" são listas aninhadas, também montadas com
 * a classe Linha (o escape garante que os separadores internos não se
 * confundem com os da linha principal).
 */
public class ConversorPedido implements ConversorLinha<Pedido> {

    @Override
    public String paraLinha(Pedido p) {
        List<String> itens = new ArrayList<>();
        for (ItemPedido item : p.getItens()) {
            itens.add(Linha.juntar(String.valueOf(item.getIdItem()), item.getNome(),
                    item.getPrecoUnitario().toPlainString(), String.valueOf(item.getQuantidade())));
        }
        String avaliacao = "";
        if (p.foiAvaliado()) {
            Avaliacao a = p.getAvaliacao();
            avaliacao = Linha.juntar(String.valueOf(a.getEstrelasRestaurante()),
                    String.valueOf(a.getEstrelasMotoboy()), a.getGorjeta().toPlainString(),
                    a.getData().toString());
        }
        return Linha.juntar(String.valueOf(p.getId()),
                String.valueOf(p.getIdCliente()), p.getNomeCliente(),
                String.valueOf(p.getIdRestaurante()), p.getNomeRestaurante(),
                p.getEnderecoRetirada().getDescricao(), String.valueOf(p.getEnderecoRetirada().getX()),
                String.valueOf(p.getEnderecoRetirada().getY()),
                p.getEnderecoEntrega().getDescricao(), String.valueOf(p.getEnderecoEntrega().getX()),
                String.valueOf(p.getEnderecoEntrega().getY()),
                Linha.juntar(itens), p.getCodigoCupom(),
                p.getSubtotal().toPlainString(), p.getDesconto().toPlainString(), p.getFrete().toPlainString(),
                String.valueOf(p.getDistancia()), p.getCodigoEntrega(), p.getDataCriacao().toString(),
                p.getSituacao().getNome(), String.valueOf(p.getIdMotoboy()), p.getNomeMotoboy(),
                p.getDataEntrega() == null ? "" : p.getDataEntrega().toString(),
                avaliacao);
    }

    @Override
    public Pedido deLinha(String[] c) throws DadoInvalidoException {
        Endereco retirada = new Endereco(c[5], Integer.parseInt(c[6]), Integer.parseInt(c[7]));
        Endereco entrega = new Endereco(c[8], Integer.parseInt(c[9]), Integer.parseInt(c[10]));

        List<ItemPedido> itens = new ArrayList<>();
        for (String itemCodificado : Linha.separar(c[11])) {
            if (itemCodificado.isEmpty()) {
                continue;
            }
            String[] i = Linha.separar(itemCodificado);
            itens.add(new ItemPedido(Integer.parseInt(i[0]), i[1], new BigDecimal(i[2]), Integer.parseInt(i[3])));
        }

        Pedido pedido = new Pedido(Integer.parseInt(c[1]), c[2], Integer.parseInt(c[3]), c[4],
                retirada, entrega, itens, c[12], new BigDecimal(c[13]), new BigDecimal(c[14]),
                new BigDecimal(c[15]), Integer.parseInt(c[16]), c[17], LocalDateTime.parse(c[18]));
        pedido.setId(Integer.parseInt(c[0]));
        pedido.restaurarSituacao(SituacaoPedido.criarPorNome(c[19]));
        pedido.restaurarMotoboy(Integer.parseInt(c[20]), c[21]);
        if (!c[22].isEmpty()) {
            pedido.restaurarDataEntrega(LocalDateTime.parse(c[22]));
        }
        if (c.length > 23 && !c[23].isEmpty()) {
            String[] a = Linha.separar(c[23]);
            pedido.restaurarAvaliacao(new Avaliacao(Integer.parseInt(a[0]), Integer.parseInt(a[1]),
                    new BigDecimal(a[2]), LocalDateTime.parse(a[3])));
        }
        return pedido;
    }
}
