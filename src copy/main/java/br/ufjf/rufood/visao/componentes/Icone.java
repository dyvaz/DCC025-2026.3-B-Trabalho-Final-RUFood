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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/**
 * Ícones vetoriais desenhados com Graphics2D (implementa javax.swing.Icon).
 *
 * Não usamos arquivos de imagem: cada ícone é desenhado em uma grade de
 * 24 x 24 e escalado para o tamanho pedido, ficando nítido em qualquer
 * resolução (inclusive telas HiDPI) e podendo ter qualquer cor.
 */
public class Icone implements Icon {

    public static final String CASA = "casa";
    public static final String BUSCA = "busca";
    public static final String LOJA = "loja";
    public static final String SACOLA = "sacola";
    public static final String CARTEIRA = "carteira";
    public static final String USUARIO = "usuario";
    public static final String CARDAPIO = "cardapio";
    public static final String CUPOM = "cupom";
    public static final String AJUSTES = "ajustes";
    public static final String MOTO = "moto";
    public static final String LISTA = "lista";
    public static final String GRAFICO = "grafico";
    public static final String SAIR = "sair";
    public static final String MAIS = "mais";
    public static final String MENOS = "menos";
    public static final String X = "x";
    public static final String CHECK = "check";
    public static final String EDITAR = "editar";
    public static final String LIXO = "lixo";
    public static final String ESTRELA = "estrela";
    public static final String ESTRELA_VAZIA = "estrelaVazia";
    public static final String RELOGIO = "relogio";
    public static final String PIN = "pin";
    public static final String SETA_DIREITA = "setaDireita";
    public static final String SETA_ESQUERDA = "setaEsquerda";
    public static final String OLHO = "olho";
    public static final String OLHO_FECHADO = "olhoFechado";
    public static final String FOGO = "fogo";
    public static final String SINO = "sino";
    public static final String CAIXA = "caixa";
    public static final String ROTA = "rota";
    public static final String ALERTA = "alerta";
    public static final String INFO = "info";
    public static final String CADEADO = "cadeado";
    public static final String EMAIL = "email";
    public static final String RAIO = "raio";
    public static final String PRESENTE = "presente";
    public static final String PRATO = "prato";
    public static final String DOCUMENTO = "documento";
    public static final String MINIMIZAR = "minimizar";
    public static final String MAXIMIZAR = "maximizar";
    public static final String RESTAURAR = "restaurar";
    public static final String FECHAR = "fechar";

    private final String nome;
    private final int tamanho;
    private final Color cor;

    /** @param cor cor do traço; null usa a cor de primeiro plano do componente */
    public Icone(String nome, int tamanho, Color cor) {
        this.nome = nome;
        this.tamanho = tamanho;
        this.cor = cor;
    }

    public Icone(String nome, int tamanho) {
        this(nome, tamanho, null);
    }

    @Override
    public int getIconWidth() {
        return tamanho;
    }

    @Override
    public int getIconHeight() {
        return tamanho;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        g2.translate(x, y);
        g2.scale(tamanho / 24.0, tamanho / 24.0);
        g2.setColor(cor != null ? cor : (c != null ? c.getForeground() : Tema.TEXTO));
        g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        desenhar(g2, nome);
        g2.dispose();
    }

    /** Desenha diretamente em um Graphics2D (usado por componentes que pintam ícones). */
    public static void desenhar(Graphics2D g, String nome, float x, float y, float tamanho, Color cor) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        g2.translate(x, y);
        g2.scale(tamanho / 24.0, tamanho / 24.0);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        desenhar(g2, nome);
        g2.dispose();
    }

    /** Desenho de cada ícone na grade 24 x 24. */
    private static void desenhar(Graphics2D g, String nome) {
        Path2D.Float p = new Path2D.Float();
        switch (nome) {
            case CASA:
                p.moveTo(3.5, 11);
                p.lineTo(12, 4);
                p.lineTo(20.5, 11);
                p.moveTo(5.5, 9.5);
                p.lineTo(5.5, 20);
                p.lineTo(18.5, 20);
                p.lineTo(18.5, 9.5);
                p.moveTo(10, 20);
                p.lineTo(10, 14.5);
                p.lineTo(14, 14.5);
                p.lineTo(14, 20);
                g.draw(p);
                break;
            case BUSCA:
                g.draw(new Ellipse2D.Float(4, 4, 13, 13));
                g.draw(new Line2D.Float(15.5f, 15.5f, 20.5f, 20.5f));
                break;
            case LOJA:
                p.moveTo(4, 9);
                p.lineTo(5.3f, 4);
                p.lineTo(18.7f, 4);
                p.lineTo(20, 9);
                p.quadTo(18, 12, 16, 9);
                p.quadTo(14, 12, 12, 9);
                p.quadTo(10, 12, 8, 9);
                p.quadTo(6, 12, 4, 9);
                p.moveTo(5.5, 11.5);
                p.lineTo(5.5, 20);
                p.lineTo(18.5, 20);
                p.lineTo(18.5, 11.5);
                p.moveTo(10, 20);
                p.lineTo(10, 15);
                p.lineTo(14, 15);
                p.lineTo(14, 20);
                g.draw(p);
                break;
            case SACOLA:
                p.moveTo(5, 8);
                p.lineTo(19, 8);
                p.lineTo(18, 20.5);
                p.lineTo(6, 20.5);
                p.closePath();
                g.draw(p);
                g.draw(new Arc2D.Float(8.5f, 3.5f, 7, 8, 0, 180, Arc2D.OPEN));
                break;
            case CARTEIRA:
                g.draw(new RoundRectangle2D.Float(3, 6, 18, 14, 5, 5));
                p.moveTo(3.5, 9.5);
                p.lineTo(17, 4.5);
                p.lineTo(18, 6);
                g.draw(p);
                g.draw(new RoundRectangle2D.Float(14.5f, 11, 6.5f, 5, 3, 3));
                g.fill(new Ellipse2D.Float(16.3f, 12.7f, 1.8f, 1.8f));
                break;
            case USUARIO:
                g.draw(new Ellipse2D.Float(8, 3.5f, 8, 8));
                p.moveTo(4.5, 20.5);
                p.curveTo(5.5, 15, 18.5, 15, 19.5, 20.5);
                g.draw(p);
                break;
            case CARDAPIO:
                g.draw(new RoundRectangle2D.Float(5, 3, 14, 18, 4, 4));
                g.draw(new Line2D.Float(9, 8, 15, 8));
                g.draw(new Line2D.Float(9, 12, 15, 12));
                g.draw(new Line2D.Float(9, 16, 12.5f, 16));
                break;
            case CUPOM:
                p.moveTo(3, 7);
                p.lineTo(21, 7);
                p.lineTo(21, 10);
                p.quadTo(18.5, 12, 21, 14);
                p.lineTo(21, 17);
                p.lineTo(3, 17);
                p.lineTo(3, 14);
                p.quadTo(5.5, 12, 3, 10);
                p.closePath();
                g.draw(p);
                g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f,
                        new float[]{1.2f, 2.6f}, 0));
                g.draw(new Line2D.Float(14.5f, 8.5f, 14.5f, 15.5f));
                break;
            case AJUSTES:
                g.draw(new Line2D.Float(4, 7, 20, 7));
                g.draw(new Line2D.Float(4, 12, 20, 12));
                g.draw(new Line2D.Float(4, 17, 20, 17));
                desenharPino(g, 9, 7);
                desenharPino(g, 15.5f, 12);
                desenharPino(g, 7.5f, 17);
                break;
            case MOTO:
                g.draw(new Ellipse2D.Float(2.5f, 12.5f, 7, 7));
                g.draw(new Ellipse2D.Float(14.5f, 12.5f, 7, 7));
                p.moveTo(6, 16);
                p.lineTo(10, 10);
                p.lineTo(14.5, 10);
                p.lineTo(18, 16);
                p.moveTo(14.5, 10);
                p.lineTo(13.2, 6.5);
                p.lineTo(16.5, 6.5);
                p.moveTo(9, 10);
                p.lineTo(7, 7.5);
                p.lineTo(4.5, 7.5);
                g.draw(p);
                break;
            case LISTA:
                g.draw(new Line2D.Float(9, 6.5f, 20, 6.5f));
                g.draw(new Line2D.Float(9, 12, 20, 12));
                g.draw(new Line2D.Float(9, 17.5f, 20, 17.5f));
                g.fill(new Ellipse2D.Float(3.6f, 5.1f, 2.8f, 2.8f));
                g.fill(new Ellipse2D.Float(3.6f, 10.6f, 2.8f, 2.8f));
                g.fill(new Ellipse2D.Float(3.6f, 16.1f, 2.8f, 2.8f));
                break;
            case GRAFICO:
                g.draw(new RoundRectangle2D.Float(4, 12, 3.6f, 8, 2, 2));
                g.draw(new RoundRectangle2D.Float(10.2f, 7.5f, 3.6f, 12.5f, 2, 2));
                g.draw(new RoundRectangle2D.Float(16.4f, 3.5f, 3.6f, 16.5f, 2, 2));
                break;
            case SAIR:
                p.moveTo(10, 4);
                p.lineTo(6.5, 4);
                p.quadTo(4.5, 4, 4.5, 6);
                p.lineTo(4.5, 18);
                p.quadTo(4.5, 20, 6.5, 20);
                p.lineTo(10, 20);
                p.moveTo(15, 8);
                p.lineTo(19, 12);
                p.lineTo(15, 16);
                p.moveTo(19, 12);
                p.lineTo(9.5, 12);
                g.draw(p);
                break;
            case MAIS:
                g.draw(new Line2D.Float(12, 5, 12, 19));
                g.draw(new Line2D.Float(5, 12, 19, 12));
                break;
            case MENOS:
                g.draw(new Line2D.Float(5, 12, 19, 12));
                break;
            case X:
            case FECHAR:
                g.draw(new Line2D.Float(6, 6, 18, 18));
                g.draw(new Line2D.Float(18, 6, 6, 18));
                break;
            case CHECK:
                p.moveTo(5, 12.5);
                p.lineTo(10, 17.5);
                p.lineTo(19.5, 7);
                g.draw(p);
                break;
            case EDITAR:
                p.moveTo(4.5, 19.5);
                p.lineTo(5.2, 15.8);
                p.lineTo(15.8, 5.2);
                p.quadTo(17.3, 3.8, 18.8, 5.2);
                p.quadTo(20.2, 6.7, 18.8, 8.2);
                p.lineTo(8.2, 18.8);
                p.closePath();
                p.moveTo(14, 7);
                p.lineTo(17, 10);
                g.draw(p);
                break;
            case LIXO:
                g.draw(new Line2D.Float(4, 7, 20, 7));
                p.moveTo(9.5, 7);
                p.lineTo(9.5, 4.5);
                p.lineTo(14.5, 4.5);
                p.lineTo(14.5, 7);
                p.moveTo(6, 7);
                p.lineTo(7, 20);
                p.lineTo(17, 20);
                p.lineTo(18, 7);
                p.moveTo(10, 11);
                p.lineTo(10, 16);
                p.moveTo(14, 11);
                p.lineTo(14, 16);
                g.draw(p);
                break;
            case ESTRELA:
                g.fill(estrela());
                g.draw(estrela());
                break;
            case ESTRELA_VAZIA:
                g.draw(estrela());
                break;
            case RELOGIO:
                g.draw(new Ellipse2D.Float(3.5f, 3.5f, 17, 17));
                p.moveTo(12, 7.5);
                p.lineTo(12, 12);
                p.lineTo(15, 14);
                g.draw(p);
                break;
            case PIN:
                p.moveTo(12, 21);
                p.curveTo(12, 21, 5, 14.5, 5, 9.8);
                p.curveTo(5, 5.9, 8.1, 3, 12, 3);
                p.curveTo(15.9, 3, 19, 5.9, 19, 9.8);
                p.curveTo(19, 14.5, 12, 21, 12, 21);
                p.closePath();
                g.draw(p);
                g.draw(new Ellipse2D.Float(9.5f, 7.3f, 5, 5));
                break;
            case SETA_DIREITA:
                p.moveTo(9, 5);
                p.lineTo(16, 12);
                p.lineTo(9, 19);
                g.draw(p);
                break;
            case SETA_ESQUERDA:
                p.moveTo(15, 5);
                p.lineTo(8, 12);
                p.lineTo(15, 19);
                g.draw(p);
                break;
            case OLHO:
            case OLHO_FECHADO:
                p.moveTo(2.5, 12);
                p.quadTo(12, 1.5, 21.5, 12);
                p.quadTo(12, 22.5, 2.5, 12);
                p.closePath();
                g.draw(p);
                g.draw(new Ellipse2D.Float(9, 9, 6, 6));
                if (OLHO_FECHADO.equals(nome)) {
                    g.draw(new Line2D.Float(4, 20, 20, 4));
                }
                break;
            case FOGO:
                p.moveTo(12, 21);
                p.curveTo(8, 21, 5.5, 18.5, 5.5, 15);
                p.curveTo(5.5, 11, 9, 9, 9.5, 5.5);
                p.curveTo(11.5, 7, 12.5, 9, 12.5, 10.5);
                p.curveTo(13.5, 9.5, 14, 8.5, 14.2, 7.2);
                p.curveTo(16.8, 9, 18.5, 12, 18.5, 15);
                p.curveTo(18.5, 18.5, 16, 21, 12, 21);
                p.closePath();
                g.draw(p);
                break;
            case SINO:
                p.moveTo(6, 16.5);
                p.lineTo(6, 11);
                p.curveTo(6, 7.5, 8.7, 5, 12, 5);
                p.curveTo(15.3, 5, 18, 7.5, 18, 11);
                p.lineTo(18, 16.5);
                p.lineTo(19.5, 18);
                p.lineTo(4.5, 18);
                p.closePath();
                p.moveTo(10, 20.5);
                p.lineTo(14, 20.5);
                p.moveTo(12, 3);
                p.lineTo(12, 5);
                g.draw(p);
                break;
            case CAIXA:
                p.moveTo(12, 3);
                p.lineTo(20, 7.5);
                p.lineTo(20, 16.5);
                p.lineTo(12, 21);
                p.lineTo(4, 16.5);
                p.lineTo(4, 7.5);
                p.closePath();
                p.moveTo(4, 7.5);
                p.lineTo(12, 12);
                p.lineTo(20, 7.5);
                p.moveTo(12, 12);
                p.lineTo(12, 21);
                g.draw(p);
                break;
            case ROTA:
                g.draw(new Ellipse2D.Float(3.5f, 16, 4.5f, 4.5f));
                g.draw(new Ellipse2D.Float(16, 3.5f, 4.5f, 4.5f));
                p.moveTo(8, 18.2);
                p.lineTo(14.5, 18.2);
                p.quadTo(17.5, 18.2, 17.5, 15);
                p.quadTo(17.5, 12, 14.5, 12);
                p.lineTo(9.5, 12);
                p.quadTo(6.5, 12, 6.5, 9);
                p.quadTo(6.5, 5.8, 9.5, 5.8);
                p.lineTo(16, 5.8);
                g.draw(p);
                break;
            case ALERTA:
                p.moveTo(12, 3.5);
                p.lineTo(21, 19.5);
                p.lineTo(3, 19.5);
                p.closePath();
                g.draw(p);
                g.draw(new Line2D.Float(12, 9.5f, 12, 13.5f));
                g.fill(new Ellipse2D.Float(11, 15.6f, 2, 2));
                break;
            case INFO:
                g.draw(new Ellipse2D.Float(3.5f, 3.5f, 17, 17));
                g.draw(new Line2D.Float(12, 11, 12, 16.5f));
                g.fill(new Ellipse2D.Float(11, 7, 2, 2));
                break;
            case CADEADO:
                g.draw(new RoundRectangle2D.Float(5, 10.5f, 14, 10, 4, 4));
                p.moveTo(8, 10.5);
                p.lineTo(8, 7.5);
                p.curveTo(8, 5, 9.8, 3.5, 12, 3.5);
                p.curveTo(14.2, 3.5, 16, 5, 16, 7.5);
                p.lineTo(16, 10.5);
                g.draw(p);
                break;
            case EMAIL:
                g.draw(new RoundRectangle2D.Float(3, 5.5f, 18, 13, 4, 4));
                p.moveTo(4, 7);
                p.lineTo(12, 13);
                p.lineTo(20, 7);
                g.draw(p);
                break;
            case RAIO:
                p.moveTo(13.5, 3);
                p.lineTo(5.5, 13.5);
                p.lineTo(11.5, 13.5);
                p.lineTo(10.5, 21);
                p.lineTo(18.5, 10.5);
                p.lineTo(12.5, 10.5);
                p.closePath();
                g.draw(p);
                break;
            case PRESENTE:
                g.draw(new RoundRectangle2D.Float(4, 9, 16, 4, 2, 2));
                p.moveTo(5.5, 13);
                p.lineTo(5.5, 20.5);
                p.lineTo(18.5, 20.5);
                p.lineTo(18.5, 13);
                p.moveTo(12, 9);
                p.lineTo(12, 20.5);
                p.moveTo(12, 9);
                p.curveTo(9, 9, 7, 7.5, 8, 5.5);
                p.curveTo(9.3, 3.5, 12, 6, 12, 9);
                p.curveTo(12, 6, 14.7, 3.5, 16, 5.5);
                p.curveTo(17, 7.5, 15, 9, 12, 9);
                g.draw(p);
                break;
            case PRATO:
                g.draw(new Line2D.Float(3, 17.5f, 21, 17.5f));
                g.draw(new Arc2D.Float(5, 8.5f, 14, 18, 0, 180, Arc2D.OPEN));
                g.draw(new Line2D.Float(12, 6, 12, 8.5f));
                g.draw(new Line2D.Float(10.5f, 6, 13.5f, 6));
                break;
            case DOCUMENTO:
                p.moveTo(6, 3);
                p.lineTo(14, 3);
                p.lineTo(19, 8);
                p.lineTo(19, 21);
                p.lineTo(6, 21);
                p.closePath();
                p.moveTo(14, 3);
                p.lineTo(14, 8);
                p.lineTo(19, 8);
                p.moveTo(9, 13);
                p.lineTo(15.5, 13);
                p.moveTo(9, 17);
                p.lineTo(15.5, 17);
                g.draw(p);
                break;
            case MINIMIZAR:
                g.draw(new Line2D.Float(6, 12, 18, 12));
                break;
            case MAXIMIZAR:
                g.draw(new RoundRectangle2D.Float(6, 6, 12, 12, 2, 2));
                break;
            case RESTAURAR:
                g.draw(new RoundRectangle2D.Float(5.5f, 8.5f, 10, 10, 2, 2));
                p.moveTo(8.5, 5.5);
                p.lineTo(18.5, 5.5);
                p.lineTo(18.5, 15.5);
                g.draw(p);
                break;
            default:
                g.draw(new Ellipse2D.Float(6, 6, 12, 12));
        }
    }

    /** Pequeno círculo "preenchido" usado no ícone de ajustes. */
    private static void desenharPino(Graphics2D g, float cx, float cy) {
        Color cor = g.getColor();
        g.setColor(Tema.SUPERFICIE);
        g.fill(new Ellipse2D.Float(cx - 2.4f, cy - 2.4f, 4.8f, 4.8f));
        g.setColor(cor);
        g.draw(new Ellipse2D.Float(cx - 2.4f, cy - 2.4f, 4.8f, 4.8f));
    }

    /** Estrela de 5 pontas centrada na grade. */
    private static Path2D.Float estrela() {
        Path2D.Float estrela = new Path2D.Float();
        double cx = 12;
        double cy = 12.6;
        for (int i = 0; i < 10; i++) {
            double raio = (i % 2 == 0) ? 9 : 3.9;
            double angulo = Math.toRadians(-90 + i * 36);
            double px = cx + raio * Math.cos(angulo);
            double py = cy + raio * Math.sin(angulo);
            if (i == 0) {
                estrela.moveTo(px, py);
            } else {
                estrela.lineTo(px, py);
            }
        }
        estrela.closePath();
        return estrela;
    }
}
