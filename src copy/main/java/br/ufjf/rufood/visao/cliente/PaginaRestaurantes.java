/*
 * RUFood - Sistema de venda de comidas
 * Trabalho de Orientação a Objetos (DCC025) - UFJF
 * Autores:
 *   André Felipe Vargas de Moraes - Matrícula: 202376001
 *   Dyanna Vasconcelos Azevedo - Matrícula: 202235002
 *
 * Desenvolvido por: André Felipe Vargas de Moraes
 */
package br.ufjf.rufood.visao.cliente;

import br.ufjf.rufood.modelo.cliente.Cliente;
import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.servico.ServicoCliente;
import br.ufjf.rufood.visao.base.Pagina;
import br.ufjf.rufood.visao.componentes.CampoTexto;
import br.ufjf.rufood.visao.componentes.Chip;
import br.ufjf.rufood.visao.componentes.EstadoVazio;
import br.ufjf.rufood.visao.componentes.GradeResponsiva;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Busca de restaurantes pelo nome ou pelo tipo de comida. A lista é
 * filtrada enquanto o cliente digita (KeyListener), sem recarregar a
 * página, então o campo não perde o foco.
 */
class PaginaRestaurantes extends Pagina {

    private final TelaCliente telaCliente;
    private String termo = "";
    private String tipoSelecionado = "";
    private GradeResponsiva grade;
    private JLabel contagem;
    private JPanel areaResultados;

    PaginaRestaurantes(TelaCliente tela) {
        super(tela);
        this.telaCliente = tela;
    }

    @Override
    public String getTitulo() {
        return "Restaurantes";
    }

    @Override
    public String getSubtitulo() {
        return "Encontre pelo nome ou pelo tipo de comida";
    }

    /** Define a busca vinda de outra página (ex.: campo do início). */
    void definirBusca(String novoTermo) {
        termo = novoTermo == null ? "" : novoTermo.trim();
        tipoSelecionado = "";
    }

    @Override
    protected void montar(JPanel conteudo) {
        CampoTexto busca = new CampoTexto("Buscar por nome ou tipo de comida...", Icone.BUSCA);
        busca.setText(termo);
        busca.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                termo = busca.getText();
                atualizarResultados();
            }
        });
        conteudo.add(Ui.esticar(busca));
        conteudo.add(Ui.espacoV(16));

        // filtros rápidos por tipo de comida
        JPanel chips = Ui.painel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        List<Chip> todosChips = new ArrayList<>();
        Chip todos = new Chip("Todos");
        todos.setAtivo(tipoSelecionado.isEmpty());
        todosChips.add(todos);
        chips.add(todos);
        todos.addActionListener(e -> selecionarTipo("", todos, todosChips));
        for (String tipo : telaCliente.servico().listarTiposComida()) {
            Chip chip = new Chip(tipo);
            chip.setAtivo(tipo.equalsIgnoreCase(tipoSelecionado));
            chip.addActionListener(e -> selecionarTipo(tipo, chip, todosChips));
            todosChips.add(chip);
            chips.add(chip);
        }
        conteudo.add(Ui.esticar(chips));
        conteudo.add(Ui.espacoV(22));

        contagem = Ui.negrito("", Tema.PEQUENO, Tema.TEXTO_3);
        conteudo.add(Ui.esquerda(contagem));
        conteudo.add(Ui.espacoV(12));

        areaResultados = Ui.coluna();
        areaResultados.setAlignmentX(Component.LEFT_ALIGNMENT);
        conteudo.add(areaResultados);
        atualizarResultados();
    }

    private void selecionarTipo(String tipo, Chip escolhido, List<Chip> chips) {
        tipoSelecionado = tipo;
        for (Chip chip : chips) {
            chip.setAtivo(chip == escolhido);
        }
        atualizarResultados();
    }

    /** Refaz apenas a grade de resultados. */
    private void atualizarResultados() {
        ServicoCliente servico = telaCliente.servico();
        Cliente cliente = telaCliente.getCliente();
        List<Restaurante> encontrados = new ArrayList<>();
        for (Restaurante r : servico.buscarRestaurantes(termo)) {
            if (tipoSelecionado.isEmpty() || r.getTipoComida().equalsIgnoreCase(tipoSelecionado)) {
                encontrados.add(r);
            }
        }
        contagem.setText(encontrados.size() == 1 ? "1 RESTAURANTE" : encontrados.size() + " RESTAURANTES");

        areaResultados.removeAll();
        if (encontrados.isEmpty()) {
            areaResultados.add(Ui.esticar(new EstadoVazio(Icone.BUSCA, "Nada por aqui",
                    "Nenhum restaurante combina com \"" + termo + "\". Tente outro nome ou tipo de comida.", null)));
        } else {
            grade = new GradeResponsiva(250, 18, 4);
            for (Restaurante r : encontrados) {
                CartaoRestaurante cartao = new CartaoRestaurante(r, servico.getStatus(r), servico.estimarFrete(cliente, r),
                        r.getEndereco().distanciaAte(cliente.getEndereco()), () -> telaCliente.abrirCardapio(r));
                grade.add(cartao);
            }
            grade.setAlignmentX(Component.LEFT_ALIGNMENT);
            areaResultados.add(grade);
        }
        areaResultados.revalidate();
        areaResultados.repaint();
    }
}
