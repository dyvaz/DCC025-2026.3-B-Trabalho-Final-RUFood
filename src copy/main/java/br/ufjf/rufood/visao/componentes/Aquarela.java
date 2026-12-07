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
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.TexturePaint;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * "Pincel" de aquarela feito com Graphics2D.
 *
 * Uma mancha de aquarela é desenhada sobrepondo três camadas quase
 * transparentes de uma forma irregular (um círculo deformado por senos com
 * fases aleatórias). Cada camada é um pouco diferente da outra, o que cria o
 * degradê da tinta, e a borda recebe um traço mais escuro, como o pigmento
 * que se acumula na borda da água.
 *
 * A semente (Random) é fixa para cada mancha: a pintura sai sempre igual e
 * não "treme" quando a tela é redesenhada.
 */
public final class Aquarela {

    private static TexturePaint textura;

    private Aquarela() {
        // classe utilitária
    }

    /**
     * Pinta uma mancha de aquarela.
     *
     * @param cx         centro horizontal
     * @param cy         centro vertical
     * @param rx         raio horizontal
     * @param ry         raio vertical
     * @param cor        pigmento
     * @param intensidade 0 a 1 (quanto de tinta)
     * @param semente    define o formato (mesma semente = mesma mancha)
     */
    public static void mancha(Graphics2D g, float cx, float cy, float rx, float ry, Color cor,
            float intensidade, long semente) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        Random aleatorio = new Random(semente);

        // camadas sobrepostas: cada uma um pouco menor e deslocada
        int camadas = 3;
        for (int i = 0; i < camadas; i++) {
            float escala = 1f - i * 0.12f;
            float dx = (aleatorio.nextFloat() - 0.5f) * rx * 0.12f;
            float dy = (aleatorio.nextFloat() - 0.5f) * ry * 0.12f;
            Shape forma = formaIrregular(aleatorio, cx + dx, cy + dy, rx * escala, ry * escala, 0.16f);
            g2.setColor(Tema.alfa(cor, intensidade * 0.22f));
            g2.fill(forma);
        }

        // borda mais escura: o pigmento se acumula onde a água seca
        Shape borda = formaIrregular(aleatorio, cx, cy, rx * 0.98f, ry * 0.98f, 0.12f);
        g2.setColor(Tema.alfa(Tema.misturar(cor, Tema.TEXTO, 0.15f), intensidade * 0.22f));
        g2.setStroke(new BasicStroke(Math.max(1f, Math.min(rx, ry) * 0.025f), BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));
        g2.draw(borda);

        g2.dispose();
    }

    /** Mancha redonda (atalho). */
    public static void mancha(Graphics2D g, float cx, float cy, float raio, Color cor, float intensidade, long semente) {
        mancha(g, cx, cy, raio, raio, cor, intensidade, semente);
    }

    /**
     * Círculo deformado: o raio varia com a soma de três senos de frequências
     * diferentes, gerando uma borda orgânica e suave.
     */
    private static Shape formaIrregular(Random aleatorio, float cx, float cy, float rx, float ry, float variacao) {
        double f1 = aleatorio.nextDouble() * Math.PI * 2;
        double f2 = aleatorio.nextDouble() * Math.PI * 2;
        double f3 = aleatorio.nextDouble() * Math.PI * 2;
        int pontos = 40;
        float[] xs = new float[pontos];
        float[] ys = new float[pontos];
        for (int i = 0; i < pontos; i++) {
            double t = i * Math.PI * 2 / pontos;
            double fator = 1 + variacao * (0.55 * Math.sin(2 * t + f1) + 0.3 * Math.sin(3 * t + f2)
                    + 0.15 * Math.sin(5 * t + f3));
            xs[i] = (float) (cx + Math.cos(t) * rx * fator);
            ys[i] = (float) (cy + Math.sin(t) * ry * fator);
        }
        // curva suave passando pelos pontos médios
        Path2D.Float caminho = new Path2D.Float();
        caminho.moveTo((xs[0] + xs[pontos - 1]) / 2, (ys[0] + ys[pontos - 1]) / 2);
        for (int i = 0; i < pontos; i++) {
            int proximo = (i + 1) % pontos;
            caminho.quadTo(xs[i], ys[i], (xs[i] + xs[proximo]) / 2, (ys[i] + ys[proximo]) / 2);
        }
        caminho.closePath();
        return caminho;
    }

    /**
     * Textura de papel (fibras e granulado), gerada uma única vez e repetida
     * como ladrilho. Deixa as superfícies com cara de papel de aquarela.
     */
    public static TexturePaint texturaPapel() {
        if (textura == null) {
            int lado = 180;
            BufferedImage imagem = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = imagem.createGraphics();
            Random aleatorio = new Random(7);
            for (int i = 0; i < 2600; i++) {
                int x = aleatorio.nextInt(lado);
                int y = aleatorio.nextInt(lado);
                boolean escuro = aleatorio.nextBoolean();
                g.setColor(escuro ? new Color(90, 70, 50, 7 + aleatorio.nextInt(8))
                        : new Color(255, 255, 255, 20 + aleatorio.nextInt(25)));
                g.fillRect(x, y, 1 + aleatorio.nextInt(2), 1);
            }
            // fibras curtas
            g.setStroke(new BasicStroke(0.6f));
            for (int i = 0; i < 70; i++) {
                int x = aleatorio.nextInt(lado);
                int y = aleatorio.nextInt(lado);
                g.setColor(new Color(110, 90, 70, 10));
                g.drawLine(x, y, x + aleatorio.nextInt(9) - 4, y + aleatorio.nextInt(5) - 2);
            }
            g.dispose();
            textura = new TexturePaint(imagem, new Rectangle(0, 0, lado, lado));
        }
        return textura;
    }

    /** Pinta a textura de papel por cima de uma forma já preenchida. */
    public static void papel(Graphics2D g, Shape forma) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(texturaPapel());
        g2.fill(forma);
        g2.dispose();
    }
}
