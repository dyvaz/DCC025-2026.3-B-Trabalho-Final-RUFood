/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.servico;

import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.excecao.OperacaoInvalidaException;
import br.ufjf.rufood.excecao.PersistenciaException;
import br.ufjf.rufood.excecao.TransicaoInvalidaException;
import br.ufjf.rufood.modelo.cliente.Cliente;
import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.modelo.pedido.situacao.AguardandoAceite;
import br.ufjf.rufood.modelo.restaurante.Cupom;
import br.ufjf.rufood.modelo.restaurante.CupomPercentual;
import br.ufjf.rufood.modelo.restaurante.CupomValorFixo;
import br.ufjf.rufood.modelo.restaurante.ItemCardapio;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.persistencia.BancoDados;
import br.ufjf.rufood.util.Validador;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Regras do perfil Restaurante: cardápio, funcionamento, cupons e
 * aceite/recusa de pedidos.
 */
public class ServicoRestaurante extends Servico {

    public ServicoRestaurante(BancoDados banco) {
        super(banco);
    }

    // ------------------------------------------------------------------
    // Cardápio (cadastro, edição e remoção)
    // ------------------------------------------------------------------

    public ItemCardapio adicionarItem(Restaurante restaurante, String nome, String descricao, String preco,
            String secao, boolean disponivel, boolean pratoDoDia) throws DadoInvalidoException, PersistenciaException {
        validarNaOrdem(nome, descricao);
        ItemCardapio item = new ItemCardapio(nome, descricao, Validador.valorPositivo("Preço", preco),
                secao, disponivel, pratoDoDia);
        restaurante.adicionarItem(item);
        salvar();
        return item;
    }

    /**
     * Edita um item. Os novos dados são validados em um objeto temporário;
     * só depois de tudo certo os valores são copiados para o item real.
     */
    public void editarItem(Restaurante restaurante, ItemCardapio item, String nome, String descricao,
            String preco, String secao, boolean disponivel, boolean pratoDoDia)
            throws DadoInvalidoException, OperacaoInvalidaException, PersistenciaException {
        exigirItemDoRestaurante(restaurante, item);
        validarNaOrdem(nome, descricao);
        ItemCardapio validado = new ItemCardapio(nome, descricao, Validador.valorPositivo("Preço", preco),
                secao, disponivel, pratoDoDia);
        item.setNome(validado.getNome());
        item.setDescricao(validado.getDescricao());
        item.setPreco(validado.getPreco());
        item.setSecao(validado.getSecao());
        item.setDisponivel(disponivel);
        item.setPratoDoDia(pratoDoDia);
        salvar();
    }

    public void removerItem(Restaurante restaurante, ItemCardapio item)
            throws OperacaoInvalidaException, PersistenciaException {
        exigirItemDoRestaurante(restaurante, item);
        restaurante.removerItem(item.getId());
        salvar();
    }

    /** Atalho da lista do cardápio: liga/desliga a disponibilidade. */
    public void definirDisponibilidade(Restaurante restaurante, ItemCardapio item, boolean disponivel)
            throws OperacaoInvalidaException, PersistenciaException {
        exigirItemDoRestaurante(restaurante, item);
        item.setDisponivel(disponivel);
        salvar();
    }

    /** Atalho da lista do cardápio: marca/desmarca como prato do dia. */
    public void definirPratoDoDia(Restaurante restaurante, ItemCardapio item, boolean pratoDoDia)
            throws OperacaoInvalidaException, PersistenciaException {
        exigirItemDoRestaurante(restaurante, item);
        item.setPratoDoDia(pratoDoDia);
        salvar();
    }

    /** Valida nome e descrição antes do preço, na ordem do formulário. */
    private void validarNaOrdem(String nome, String descricao) throws DadoInvalidoException {
        Validador.nome("Nome do item", nome);
        Validador.obrigatorio("Descrição", descricao);
    }

    private void exigirItemDoRestaurante(Restaurante restaurante, ItemCardapio item) throws OperacaoInvalidaException {
        if (item == null || restaurante.buscarItem(item.getId()) != item) {
            throw new OperacaoInvalidaException("Item não encontrado no seu cardápio.");
        }
    }

    // ------------------------------------------------------------------
    // Funcionamento
    // ------------------------------------------------------------------

    public void configurarFuncionamento(Restaurante restaurante, String tipoComida, String horario,
            String limite) throws DadoInvalidoException, PersistenciaException {
        String tipoValido = Validador.nome("Tipo de comida", tipoComida);
        String horarioValido = Validador.obrigatorio("Horário de funcionamento", horario);
        int limiteValido = Validador.inteiroPositivo("Limite de pedidos", limite);
        restaurante.setTipoComida(tipoValido);
        restaurante.setHorarioFuncionamento(horarioValido);
        restaurante.setLimitePedidos(limiteValido);
        salvar();
    }

    /** Abre ou fecha o restaurante (só abertos recebem pedidos). */
    public void definirAberto(Restaurante restaurante, boolean aberto) throws PersistenciaException {
        restaurante.setAberto(aberto);
        salvar();
    }

    // ------------------------------------------------------------------
    // Cupons
    // ------------------------------------------------------------------

    /**
     * Cria um cupom de valor fixo ou percentual. A validade não pode estar
     * no passado (o cupom já nasceria vencido).
     */
    public Cupom criarCupom(Restaurante restaurante, String codigo, boolean percentual, String valor,
            String validade) throws DadoInvalidoException, PersistenciaException {
        LocalDate data = Validador.data("Validade", validade);
        if (data.isBefore(LocalDate.now())) {
            throw new DadoInvalidoException("Validade", "A validade não pode ser uma data passada.");
        }
        BigDecimal desconto = Validador.valorPositivo("Desconto", valor);
        Cupom cupom = percentual
                ? new CupomPercentual(codigo, data, desconto)
                : new CupomValorFixo(codigo, data, desconto);
        restaurante.adicionarCupom(cupom);
        salvar();
        return cupom;
    }

    // ------------------------------------------------------------------
    // Pedidos
    // ------------------------------------------------------------------

    public List<Pedido> pedidosDoRestaurante(Restaurante restaurante) {
        return filtrarPedidos(p -> p.getIdRestaurante() == restaurante.getId());
    }

    /** Pedidos novos, que aguardam aceite ou recusa (exibidos primeiro ao entrar). */
    public List<Pedido> pendencias(Restaurante restaurante) {
        return filtrarPedidos(p -> p.getIdRestaurante() == restaurante.getId()
                && p.getSituacao() instanceof AguardandoAceite);
    }

    public void aceitarPedido(Restaurante restaurante, Pedido pedido)
            throws TransicaoInvalidaException, OperacaoInvalidaException, PersistenciaException {
        exigirParticipante(pedido.getIdRestaurante() == restaurante.getId());
        pedido.aceitar();
        salvar();
    }

    /** Recusa o pedido e devolve o valor pago ao saldo do cliente. */
    public void recusarPedido(Restaurante restaurante, Pedido pedido)
            throws TransicaoInvalidaException, OperacaoInvalidaException, PersistenciaException {
        exigirParticipante(pedido.getIdRestaurante() == restaurante.getId());
        pedido.recusar();
        Cliente cliente = buscarCliente(pedido.getIdCliente());
        if (cliente != null) {
            cliente.estornar(pedido.getTotal());
        }
        salvar();
    }

    /** Valor recebido em itens (sem frete) nos pedidos aceitos, já com o desconto. */
    public BigDecimal faturamento(Restaurante restaurante) {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Pedido p : pedidosDoRestaurante(restaurante)) {
            if (p.getSituacao().getEtapa() >= 1) {
                total = total.add(p.getSubtotal().subtract(p.getDesconto()));
            }
        }
        return total;
    }
}
