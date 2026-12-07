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

import br.ufjf.rufood.excecao.CodigoEntregaInvalidoException;
import br.ufjf.rufood.excecao.DadoInvalidoException;
import br.ufjf.rufood.excecao.OperacaoInvalidaException;
import br.ufjf.rufood.excecao.PersistenciaException;
import br.ufjf.rufood.excecao.TransicaoInvalidaException;
import br.ufjf.rufood.modelo.motoboy.Motoboy;
import br.ufjf.rufood.modelo.pedido.Pedido;
import br.ufjf.rufood.modelo.pedido.situacao.EmPreparo;
import br.ufjf.rufood.modelo.pedido.situacao.Entregue;
import br.ufjf.rufood.persistencia.BancoDados;
import br.ufjf.rufood.util.Validador;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Regras do perfil Motoboy: disponibilidade e preferências, escolha de
 * entregas, retirada, encerramento com código e extrato de ganhos.
 */
public class ServicoMotoboy extends Servico {

    public ServicoMotoboy(BancoDados banco) {
        super(banco);
    }

    // ------------------------------------------------------------------
    // Disponibilidade e preferências
    // ------------------------------------------------------------------

    public void definirDisponivel(Motoboy motoboy, boolean disponivel) throws PersistenciaException {
        motoboy.setDisponivel(disponivel);
        salvar();
    }

    public void definirPreferencias(Motoboy motoboy, String freteMinimo, String volumeMaximo)
            throws DadoInvalidoException, PersistenciaException {
        BigDecimal frete = Validador.valorNaoNegativo("Frete mínimo", freteMinimo);
        int volume = Validador.inteiroPositivo("Volume máximo", volumeMaximo);
        motoboy.setFreteMinimo(frete);
        motoboy.setVolumeMaximo(volume);
        salvar();
    }

    // ------------------------------------------------------------------
    // Entregas
    // ------------------------------------------------------------------

    /**
     * Pedidos disponíveis para o motoboy: aceitos pelo restaurante (em
     * preparo), ainda sem entregador e compatíveis com as preferências.
     * Motoboy indisponível não vê nenhum.
     */
    public List<Pedido> entregasDisponiveis(Motoboy motoboy) {
        if (!motoboy.isDisponivel()) {
            return new ArrayList<>();
        }
        return filtrarPedidos(p -> p.getSituacao() instanceof EmPreparo
                && !p.temMotoboy()
                && motoboy.aceitaEntrega(p.getFrete(), p.getVolume()));
    }

    /** Quantos pedidos estão sem entregador, independente das preferências (para dicas na tela). */
    public int totalSemEntregador() {
        return filtrarPedidos(p -> p.getSituacao() instanceof EmPreparo && !p.temMotoboy()).size();
    }

    /** O motoboy assume a entrega. Um pedido só pode ter um motoboy. */
    public void assumirEntrega(Motoboy motoboy, Pedido pedido) throws OperacaoInvalidaException, PersistenciaException {
        if (!motoboy.isDisponivel()) {
            throw new OperacaoInvalidaException("Fique disponível para assumir entregas.");
        }
        if (!motoboy.aceitaEntrega(pedido.getFrete(), pedido.getVolume())) {
            throw new OperacaoInvalidaException("Esta entrega não é compatível com as suas preferências.");
        }
        pedido.atribuirMotoboy(motoboy);
        salvar();
    }

    /** Retirada no restaurante: o pedido passa para "Em entrega". */
    public void confirmarRetirada(Motoboy motoboy, Pedido pedido)
            throws OperacaoInvalidaException, TransicaoInvalidaException, PersistenciaException {
        exigirParticipante(pedido.getIdMotoboy() == motoboy.getId());
        pedido.sairParaEntrega();
        salvar();
    }

    /** Encerra a entrega; se o código estiver incorreto, nada muda. */
    public void encerrarEntrega(Motoboy motoboy, Pedido pedido, String codigo)
            throws OperacaoInvalidaException, TransicaoInvalidaException, CodigoEntregaInvalidoException,
            PersistenciaException {
        exigirParticipante(pedido.getIdMotoboy() == motoboy.getId());
        pedido.concluirEntrega(codigo);
        salvar();
    }

    /** Todas as entregas assumidas pelo motoboy (qualquer situação). */
    public List<Pedido> minhasEntregas(Motoboy motoboy) {
        return filtrarPedidos(p -> p.getIdMotoboy() == motoboy.getId());
    }

    /** Entregas assumidas que aguardam uma ação dele (retirar ou encerrar). */
    public List<Pedido> pendencias(Motoboy motoboy) {
        return filtrarPedidos(p -> p.getIdMotoboy() == motoboy.getId() && p.estaEmAndamento());
    }

    // ------------------------------------------------------------------
    // Extrato
    // ------------------------------------------------------------------

    /** Entregas concluídas, da mais recente para a mais antiga. */
    public List<Pedido> extrato(Motoboy motoboy) {
        List<Pedido> entregues = filtrarPedidos(p -> p.getIdMotoboy() == motoboy.getId()
                && p.getSituacao() instanceof Entregue);
        entregues.sort((a, b) -> b.getDataEntrega().compareTo(a.getDataEntrega()));
        return entregues;
    }

    /**
     * Extrato agrupado por dia (dicionário data -> entregas), usado para
     * calcular o ganho diário.
     */
    public Map<LocalDate, List<Pedido>> extratoPorDia(Motoboy motoboy) {
        Map<LocalDate, List<Pedido>> porDia = new HashMap<>();
        for (Pedido p : extrato(motoboy)) {
            LocalDate dia = p.getDataEntrega().toLocalDate();
            if (!porDia.containsKey(dia)) {
                porDia.put(dia, new ArrayList<>());
            }
            porDia.get(dia).add(p);
        }
        return porDia;
    }

    /** Soma de frete + gorjeta de uma lista de entregas. */
    public BigDecimal somarGanhos(List<Pedido> entregas) {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Pedido p : entregas) {
            total = total.add(p.getGanhoMotoboy());
        }
        return total;
    }

    /** Ganho (frete + gorjeta) em um dia específico. */
    public BigDecimal ganhoDoDia(Motoboy motoboy, LocalDate dia) {
        List<Pedido> doDia = extratoPorDia(motoboy).get(dia);
        return doDia == null ? BigDecimal.ZERO.setScale(2) : somarGanhos(doDia);
    }
}
