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

import br.ufjf.rufood.excecao.CupomInvalidoException;
import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.excecao.OperacaoInvalidaException;
import br.ufjf.rufood.excecao.PersistenciaException;
import br.ufjf.rufood.excecao.SaldoInsuficienteException;
import br.ufjf.rufood.modelo.cliente.Carrinho;
import br.ufjf.rufood.modelo.cliente.Cliente;
import br.ufjf.rufood.modelo.motoboy.Motoboy;
import br.ufjf.rufood.modelo.pedido.Avaliacao;
import br.ufjf.rufood.modelo.pedido.CalculadoraFrete;
import br.ufjf.rufood.modelo.pedido.ItemPedido;
import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.modelo.pedido.ResumoPedido;
import br.ufjf.rufood.modelo.pedido.situacao.EmEntrega;
import br.ufjf.rufood.modelo.pedido.situacao.Entregue;
import br.ufjf.rufood.modelo.restaurante.Cupom;
import br.ufjf.rufood.modelo.restaurante.ItemCardapio;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.persistencia.BancoDados;
import br.ufjf.rufood.util.Validador;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Regras do perfil Cliente: buscar restaurantes, montar e confirmar
 * pedidos, gerenciar o saldo e avaliar entregas.
 */
public class ServicoCliente extends Servico {

    /** Gera os códigos de entrega (4 dígitos) - um único gerador para a classe. */
    private static final Random GERADOR = new Random();

    public ServicoCliente(BancoDados banco) {
        super(banco);
    }

    // ------------------------------------------------------------------
    // Busca
    // ------------------------------------------------------------------

    /**
     * Busca restaurantes pelo nome OU pelo tipo de comida (sem diferenciar
     * maiúsculas). Termo vazio devolve todos. Restaurantes que recebem
     * pedidos aparecem primeiro.
     */
    public List<Restaurante> buscarRestaurantes(String termo) {
        String busca = termo == null ? "" : termo.trim().toLowerCase();
        List<Restaurante> abertos = new ArrayList<>();
        List<Restaurante> indisponiveis = new ArrayList<>();
        for (Restaurante r : listarRestaurantes()) {
            boolean combina = busca.isEmpty()
                    || r.getNome().toLowerCase().contains(busca)
                    || r.getTipoComida().toLowerCase().contains(busca);
            if (combina) {
                if (estaRecebendoPedidos(r)) {
                    abertos.add(r);
                } else {
                    indisponiveis.add(r);
                }
            }
        }
        abertos.addAll(indisponiveis);
        return abertos;
    }

    /** Tipos de comida existentes, sem repetição (para os filtros rápidos). */
    public List<String> listarTiposComida() {
        List<String> tipos = new ArrayList<>();
        for (Restaurante r : listarRestaurantes()) {
            boolean existe = false;
            for (String t : tipos) {
                if (t.equalsIgnoreCase(r.getTipoComida())) {
                    existe = true;
                }
            }
            if (!existe) {
                tipos.add(r.getTipoComida());
            }
        }
        return tipos;
    }

    /** Frete estimado do restaurante até o endereço do cliente. */
    public BigDecimal estimarFrete(Cliente cliente, Restaurante restaurante) {
        return CalculadoraFrete.calcular(restaurante.getEndereco(), cliente.getEndereco());
    }

    // ------------------------------------------------------------------
    // Pedido
    // ------------------------------------------------------------------

    /**
     * Calcula itens, desconto, frete e total antes da confirmação.
     * O cupom é opcional (texto vazio = sem cupom).
     */
    public ResumoPedido calcularResumo(Cliente cliente, Restaurante restaurante, Carrinho carrinho,
            String codigoCupom) throws CupomInvalidoException, OperacaoInvalidaException {
        if (carrinho.estaVazio()) {
            throw new OperacaoInvalidaException("Adicione pelo menos um item ao pedido.");
        }
        BigDecimal subtotal = carrinho.getSubtotal();
        BigDecimal desconto = BigDecimal.ZERO.setScale(2);
        String codigo = "";
        if (codigoCupom != null && !codigoCupom.trim().isEmpty()) {
            Cupom cupom = validarCupom(restaurante, codigoCupom);
            desconto = cupom.calcularDesconto(subtotal);
            codigo = cupom.getCodigo();
        }
        int distancia = restaurante.getEndereco().distanciaAte(cliente.getEndereco());
        return new ResumoPedido(subtotal, desconto, CalculadoraFrete.calcular(distancia), distancia,
                carrinho.getVolume(), codigo);
    }

    /**
     * Um cupom só vale no restaurante que o criou e dentro da validade.
     * Como a busca é feita na lista do próprio restaurante, cupom de outro
     * restaurante simplesmente não é encontrado.
     */
    public Cupom validarCupom(Restaurante restaurante, String codigo) throws CupomInvalidoException {
        Cupom cupom = restaurante.buscarCupom(codigo);
        if (cupom == null || cupom.getIdRestaurante() != restaurante.getId()) {
            throw new CupomInvalidoException("Cupom \"" + codigo.trim().toUpperCase()
                    + "\" não existe neste restaurante.");
        }
        if (!cupom.estaValidoEm(LocalDate.now())) {
            throw new CupomInvalidoException("O cupom " + cupom.getCodigo() + " expirou.");
        }
        return cupom;
    }

    /**
     * Confirma o pedido: confere se o restaurante recebe pedidos e se os
     * itens continuam disponíveis, calcula o total, debita o saldo e cria
     * o pedido na situação "Aguardando aceite".
     * Se o saldo não for suficiente, nada é alterado.
     */
    public Pedido realizarPedido(Cliente cliente, Restaurante restaurante, Carrinho carrinho, String codigoCupom)
            throws OperacaoInvalidaException, CupomInvalidoException, SaldoInsuficienteException,
            PersistenciaException {
        if (!restaurante.isAberto()) {
            throw new OperacaoInvalidaException(restaurante.getNome() + " está fechado no momento.");
        }
        if (estaLotado(restaurante)) {
            throw new OperacaoInvalidaException(restaurante.getNome()
                    + " atingiu o limite de pedidos. Tente novamente em instantes.");
        }
        for (ItemPedido itemPedido : carrinho.getItens()) {
            ItemCardapio item = restaurante.buscarItem(itemPedido.getIdItem());
            if (item == null || !item.isDisponivel()) {
                throw new OperacaoInvalidaException("\"" + itemPedido.getNome() + "\" não está mais disponível.");
            }
        }

        ResumoPedido resumo = calcularResumo(cliente, restaurante, carrinho, codigoCupom);
        cliente.debitar(resumo.getTotal()); // lança SaldoInsuficienteException antes de criar o pedido

        Pedido pedido = new Pedido(cliente.getId(), cliente.getNome(), restaurante.getId(), restaurante.getNome(),
                restaurante.getEndereco(), cliente.getEndereco(), carrinho.getItens(), resumo.getCodigoCupom(),
                resumo.getSubtotal(), resumo.getDesconto(), resumo.getFrete(), resumo.getDistancia(),
                gerarCodigoEntrega(), LocalDateTime.now());
        banco.getPedidos().adicionar(pedido);
        carrinho.limpar();
        salvar();
        return pedido;
    }

    /** Código numérico de 4 dígitos (ex.: "0472") que o cliente informa ao motoboy. */
    private String gerarCodigoEntrega() {
        int numero = GERADOR.nextInt(10000);
        String codigo = String.valueOf(numero);
        while (codigo.length() < 4) {
            codigo = "0" + codigo;
        }
        return codigo;
    }

    // ------------------------------------------------------------------
    // Saldo
    // ------------------------------------------------------------------

    /** Recarga simulada de crédito. */
    public void adicionarCredito(Cliente cliente, String valor) throws DadoInvalidoException, PersistenciaException {
        cliente.adicionarCredito(Validador.valorPositivo("Valor da recarga", valor));
        salvar();
    }

    /** Total já gasto em pedidos não recusados (itens, frete e gorjeta). */
    public BigDecimal totalGasto(Cliente cliente) {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Pedido p : pedidosDoCliente(cliente)) {
            if (p.getSituacao().getEtapa() >= 0) {
                total = total.add(p.getTotal()).add(p.getGorjeta());
            }
        }
        return total;
    }

    // ------------------------------------------------------------------
    // Acompanhamento e avaliação
    // ------------------------------------------------------------------

    public List<Pedido> pedidosDoCliente(Cliente cliente) {
        return filtrarPedidos(p -> p.getIdCliente() == cliente.getId());
    }

    /**
     * Pedidos que aguardam uma ação do cliente (exibidos primeiro ao entrar):
     * entregas a caminho (informar o código ao motoboy) e pedidos entregues
     * ainda sem avaliação.
     */
    public List<Pedido> pendencias(Cliente cliente) {
        return filtrarPedidos(p -> p.getIdCliente() == cliente.getId()
                && (p.getSituacao() instanceof EmEntrega
                    || (p.getSituacao() instanceof Entregue && !p.foiAvaliado())));
    }

    /**
     * Avalia restaurante e motoboy (1 a 5 estrelas) e, opcionalmente, dá
     * gorjeta ao motoboy, debitada do saldo. A ordem das verificações
     * garante que nada muda se algum dado estiver errado.
     */
    public void avaliar(Cliente cliente, Pedido pedido, int estrelasRestaurante, int estrelasMotoboy,
            String gorjetaTexto) throws DadoInvalidoException, OperacaoInvalidaException,
            SaldoInsuficienteException, PersistenciaException {
        exigirParticipante(pedido.getIdCliente() == cliente.getId());
        BigDecimal gorjeta = (gorjetaTexto == null || gorjetaTexto.trim().isEmpty())
                ? BigDecimal.ZERO : Validador.valorNaoNegativo("Gorjeta", gorjetaTexto);
        Avaliacao avaliacao = new Avaliacao(estrelasRestaurante, estrelasMotoboy, gorjeta, LocalDateTime.now());
        if (!cliente.temSaldoPara(gorjeta)) {
            throw new SaldoInsuficienteException(cliente.getSaldo(), gorjeta);
        }
        pedido.registrarAvaliacao(avaliacao); // valida situação "Entregue" e avaliação única
        cliente.debitar(gorjeta);

        Restaurante restaurante = buscarRestaurante(pedido.getIdRestaurante());
        if (restaurante != null) {
            restaurante.registrarAvaliacao(estrelasRestaurante);
        }
        Motoboy motoboy = buscarMotoboy(pedido.getIdMotoboy());
        if (motoboy != null) {
            motoboy.registrarAvaliacao(estrelasMotoboy);
        }
        salvar();
    }
}
