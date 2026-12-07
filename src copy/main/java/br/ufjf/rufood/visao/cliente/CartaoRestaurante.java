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

import br.ufjf.rufood.modelo.restaurante.Restaurante;
import br.ufjf.rufood.servico.Servico;
import br.ufjf.rufood.util.Formatador;
import br.ufjf.rufood.visao.componentes.Aquarela;
import br.ufjf.rufood.visao.componentes.Cartao;
import br.ufjf.rufood.visao.componentes.DesenhoComida;
import br.ufjf.rufood.visao.componentes.Icone;
import br.ufjf.rufood.visao.componentes.Selo;
import br.ufjf.rufood.visao.componentes.Tema;
import br.ufjf.rufood.visao.componentes.Ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Cartão de restaurante na busca: uma "capa" pintada em aquarela com o
 * desenho do tipo de comida, o selo de situação e as informações principais.
 * Restaurantes fechados ou lotados aparecem desbotados e sinalizados.
 */
class CartaoRestaurante extends Cartao {

    CartaoRestaurante(Restaurante restaurante, String status, BigDecimal frete, int distancia, Runnable aoClicar) {
        super(new BorderLayout());
        comMargem(0, 0, 0, 0);
        clicavel(aoClicar);
        boolean recebendo = Servico.STATUS_ABERTO.equals(status);

        add(new Capa(restaurante, status, recebendo), BorderLayout.NORTH);

        JPanel corpo = Ui.coluna();
        corpo.setBorder(BorderFactory.createEmptyBorder(14, 18, 18, 18));
        corpo.add(Ui.esquerda(Ui.titulo(restaurante.getNome(), Tema.TITULO_3 + 1)));
        corpo.add(Ui.espacoV(4));
        corpo.add(Ui.esquerda(Ui.texto(restaurante.getTipoComida() + "  ·  " + restaurante.getHorarioFuncionamento(),
                Tema.PEQUENO, Tema.TEXTO_3)));
        corpo.add(Ui.espacoV(12));
        JPanel rodape = Ui.painel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rodape.add(Ui.nota(restaurante.getMediaAvaliacoes(), restaurante.getQuantidadeAvaliacoes(), Tema.PEQUENO));
        rodape.add(Ui.espacoH(16));
        rodape.add(Ui.texto("Frete " + Formatador.moeda(frete) + " · " + Formatador.distancia(distancia),
                Tema.PEQUENO, Tema.TEXTO_2));
        corpo.add(Ui.esticar(rodape));
        add(corpo, BorderLayout.CENTER);
    }

    /** Capa: mancha de aquarela na cor do restaurante e o desenho da comida que ele vende. */
    private static class Capa extends JComponent {

        private final Restaurante restaurante;
        private final boolean recebendo;

        Capa(Restaurante restaurante, String status, boolean recebendo) {
            this.restaurante = restaurante;
            this.recebendo = recebendo;
            setLayout(new FlowLayout(FlowLayout.LEFT, 14, 14));
            add(new Selo(status, Tema.corDoStatus(status)));
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(260, 130);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.suavizar(g2);
            int w = getWidth();
            int h = getHeight();
            Color pigmento = Tema.pigmentoDe(restaurante.getNome());
            if (!recebendo) {
                // restaurante indisponível: tinta "desbotada"
                pigmento = Tema.misturar(pigmento, Tema.BORDA_FORTE, 0.7f);
            }
            long semente = restaurante.getNome().hashCode();
            g2.clipRect(1, 1, w - 2, h);
            Aquarela.mancha(g2, w * 0.66f, h * 0.55f, w * 0.36f, h * 0.60f, pigmento, 0.55f, semente);
            String comida = DesenhoComida.tipoDe(restaurante.getTipoComida(), restaurante.getNome());
            DesenhoComida.desenhar(g2, comida, w * 0.68f, h * 0.54f, h * 0.86f, !recebendo);
            g2.dispose();
        }
    }
}
