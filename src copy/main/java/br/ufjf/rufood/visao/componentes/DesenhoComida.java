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

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.text.Normalizer;
import javax.swing.JComponent;

/**
 * Desenhos de comida em aquarela (pizza, sushi, hambúrguer...), feitos com
 * Graphics2D: manchas de tinta da classe Aquarela e um contorno "a nanquim"
 * por cima, como numa ilustração de cardápio.
 *
 * O desenho é escolhido pelo texto do prato: o nome do item, a seção do
 * cardápio ou o tipo de comida do restaurante (ex.: "Pizza Calabresa" ou
 * "Italiana" viram pizza). Assim qualquer item novo cadastrado pelo
 * restaurante também ganha uma ilustração, sem precisar de imagens.
 */
public final class DesenhoComida {

    public static final String PIZZA = "pizza";
    public static final String SUSHI = "sushi";
    public static final String HAMBURGUER = "hamburguer";
    public static final String BATATA = "batata";
    public static final String TACO = "taco";
    public static final String MASSA = "massa";
    public static final String SOPA = "sopa";
    public static final String SALADA = "salada";
    public static final String SOBREMESA = "sobremesa";
    public static final String BEBIDA = "bebida";
    public static final String PRATO = "prato";

    /**
     * Palavras-chave de cada desenho, na ordem em que são testadas
     * (bebida vem antes de salada para "Suco natural" não virar salada, e
     * massa antes de sobremesa para "Bolonhesa" não virar "bolo").
     */
    private static final String[][] PALAVRAS = {
        {BEBIDA, "bebida", "suco", "refri", "cha", "cafe", "agua", "cerveja", "shake", "drink", "lata", "vinho"},
        {MASSA, "massa", "lasanha", "nhoque", "macarr", "espaguete", "talharim", "ravioli", "penne"},
        {SOBREMESA, "sobremesa", "doce", "tiramis", "pudim", "bolo", "sorvete", "brigadeiro", "torta", "mousse",
            "acai", "brownie", "cupcake"},
        {SOPA, "sopa", "caldo", "missoshiru", "lamen", "ramen"},
        {PIZZA, "pizza", "italian", "calzone"},
        {SUSHI, "sushi", "japon", "temaki", "sashimi", "maki", "combinado", "gyoza", "niguiri", "oriental"},
        {TACO, "taco", "mexic", "burrito", "nacho", "quesadilla"},
        {HAMBURGUER, "hamburg", "burger", "lanche", "sanduiche", "smash"},
        {BATATA, "batata", "fritas", "onion", "porcao", "acompanhamento"},
        {SALADA, "salada", "saudavel", "bowl", "vegan", "vegetar", "fit", "poke"},
    };

    private DesenhoComida() {
        // classe utilitária
    }

    /**
     * Escolhe o desenho a partir de um ou mais textos, testados em ordem
     * (ex.: nome do item, depois a seção, depois o tipo do restaurante).
     */
    public static String tipoDe(String... textos) {
        for (String texto : textos) {
            String tipo = tipoDeUmTexto(texto);
            if (tipo != null) {
                return tipo;
            }
        }
        return PRATO;
    }

    private static String tipoDeUmTexto(String texto) {
        if (texto == null) {
            return null;
        }
        // sem acentos e em minúsculas: "Hambúrguer" e "hamburguer" são iguais
        String limpo = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
        String[] palavras = limpo.split("[^a-z]+");
        for (String[] grupo : PALAVRAS) {
            for (int i = 1; i < grupo.length; i++) {
                String chave = grupo[i];
                for (String palavra : palavras) {
                    // chaves curtas precisam começar a palavra ("cha" não pode casar com "salchicha")
                    boolean casa = chave.length() < 5 ? palavra.startsWith(chave) : palavra.contains(chave);
                    if (casa) {
                        return grupo[0];
                    }
                }
            }
        }
        return null;
    }

    /**
     * Desenha a comida centralizada em (cx, cy), cabendo num quadrado do
     * tamanho informado. Desbotado = restaurante fechado / item indisponível.
     */
    public static void desenhar(Graphics2D g, String tipo, float cx, float cy, float tamanho, boolean desbotado) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.suavizar(g2);
        if (desbotado) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        }
        float u = tamanho / 2f;
        g2.setStroke(new BasicStroke(Math.max(1.1f, tamanho * 0.016f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (tipo) {
            case PIZZA:
                pizza(g2, cx, cy, u);
                break;
            case SUSHI:
                sushi(g2, cx, cy, u);
                break;
            case HAMBURGUER:
                hamburguer(g2, cx, cy, u);
                break;
            case BATATA:
                batata(g2, cx, cy, u);
                break;
            case TACO:
                taco(g2, cx, cy, u);
                break;
            case MASSA:
                massa(g2, cx, cy, u);
                break;
            case SOPA:
                sopa(g2, cx, cy, u);
                break;
            case SALADA:
                salada(g2, cx, cy, u);
                break;
            case SOBREMESA:
                sobremesa(g2, cx, cy, u);
                break;
            case BEBIDA:
                bebida(g2, cx, cy, u);
                break;
            default:
                prato(g2, cx, cy, u);
        }
        g2.dispose();
    }

    /** Componente com o desenho sobre um quadrado de papel, para listas e cartões. */
    public static JComponent miniatura(String tipo, int tamanho, boolean desbotado) {
        return new Miniatura(tipo, tamanho, desbotado);
    }

    // ------------------------------------------------------------------
    // Utilitários de pintura
    // ------------------------------------------------------------------

    private static final Color NANQUIM = Tema.alfa(Tema.TEXTO, 0.78f);
    private static final Color CARNE = Tema.misturar(Tema.PIGMENTO_TERRACOTA, Tema.TEXTO, 0.38f);
    private static final Color ALGA = Tema.misturar(Tema.PIGMENTO_SALVIA, Tema.TEXTO, 0.5f);

    private static void contorno(Graphics2D g, Shape forma) {
        g.setColor(NANQUIM);
        g.draw(forma);
    }

    private static Ellipse2D circulo(float cx, float cy, float r) {
        return new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2);
    }

    /** Preenche com cor lisa (para o "branco" do arroz, do prato etc.). */
    private static void preencher(Graphics2D g, Shape forma, Color cor) {
        g.setColor(cor);
        g.fill(forma);
    }

    /** Folha de manjericão/alface: mancha verde girada com a nervura central. */
    private static void folha(Graphics2D g, float cx, float cy, float tamanho, double angulo, long semente) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.rotate(angulo, cx, cy);
        Aquarela.mancha(g2, cx, cy, tamanho, tamanho * 0.45f, Tema.PIGMENTO_SALVIA, 1.6f, semente);
        g2.setColor(Tema.alfa(Tema.TEXTO, 0.5f));
        g2.draw(new Line2D.Float(cx - tamanho * 0.8f, cy, cx + tamanho * 0.8f, cy));
        g2.dispose();
    }

    // ------------------------------------------------------------------
    // Desenhos (u = metade do tamanho disponível)
    // ------------------------------------------------------------------

    /** Pizza vista de cima, com fatias, calabresa e manjericão. */
    private static void pizza(Graphics2D g, float cx, float cy, float u) {
        Aquarela.mancha(g, cx, cy, u * 0.86f, Tema.PIGMENTO_OCRE, 1.5f, 11);
        Aquarela.mancha(g, cx, cy, u * 0.70f, Tema.PIGMENTO_TERRACOTA, 1.3f, 12);
        Aquarela.mancha(g, cx, cy, u * 0.58f, Tema.misturar(Tema.PIGMENTO_OCRE, Tema.SUPERFICIE, 0.35f), 1.6f, 13);
        float[][] calabresas = {{-0.30f, -0.22f}, {0.28f, -0.30f}, {0.05f, 0.30f}, {-0.34f, 0.22f}, {0.36f, 0.12f}};
        for (int i = 0; i < calabresas.length; i++) {
            float px = cx + calabresas[i][0] * u;
            float py = cy + calabresas[i][1] * u;
            Aquarela.mancha(g, px, py, u * 0.11f, Tema.misturar(Tema.PIGMENTO_TERRACOTA, Tema.TEXTO, 0.15f), 2.6f, 20 + i);
            g.setColor(Tema.alfa(Tema.TEXTO, 0.45f));
            g.draw(circulo(px, py, u * 0.10f));
        }
        folha(g, cx - u * 0.05f, cy - u * 0.05f, u * 0.13f, 0.7, 30);
        folha(g, cx + u * 0.22f, cy + u * 0.42f, u * 0.11f, -0.4, 31);
        contorno(g, circulo(cx, cy, u * 0.86f));
        g.setColor(Tema.alfa(Tema.TEXTO, 0.5f));
        g.draw(new Arc2D.Float(cx - u * 0.70f, cy - u * 0.70f, u * 1.40f, u * 1.40f, 20, 300, Arc2D.OPEN));
        // seis fatias
        for (int i = 0; i < 3; i++) {
            double a = Math.PI / 3 * i + 0.3;
            float dx = (float) Math.cos(a) * u * 0.78f;
            float dy = (float) Math.sin(a) * u * 0.78f;
            g.draw(new Line2D.Float(cx - dx, cy - dy, cx + dx, cy + dy));
        }
    }

    /** Três sushis (maki) vistos de cima e um par de hashis. */
    private static void sushi(Graphics2D g, float cx, float cy, float u) {
        // hashis atrás
        Graphics2D hashi = (Graphics2D) g.create();
        hashi.setStroke(new BasicStroke(u * 0.07f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        hashi.setColor(Tema.alfa(Tema.PIGMENTO_OCRE, 0.75f));
        hashi.draw(new Line2D.Float(cx - u * 0.85f, cy + u * 0.78f, cx + u * 0.80f, cy - u * 0.40f));
        hashi.draw(new Line2D.Float(cx - u * 0.70f, cy + u * 0.90f, cx + u * 0.88f, cy - u * 0.22f));
        hashi.dispose();
        g.setColor(NANQUIM);
        g.draw(new Line2D.Float(cx - u * 0.85f, cy + u * 0.78f, cx + u * 0.80f, cy - u * 0.40f));
        g.draw(new Line2D.Float(cx - u * 0.70f, cy + u * 0.90f, cx + u * 0.88f, cy - u * 0.22f));

        float[][] pecas = {{-0.42f, -0.18f}, {0.20f, -0.45f}, {0.05f, 0.22f}};
        for (int i = 0; i < pecas.length; i++) {
            float px = cx + pecas[i][0] * u;
            float py = cy + pecas[i][1] * u;
            float r = u * 0.34f;
            Aquarela.mancha(g, px, py, r, ALGA, 2.4f, 40 + i);
            preencher(g, circulo(px, py, r * 0.74f), Tema.SUPERFICIE);
            Aquarela.mancha(g, px, py, r * 0.34f, Tema.misturar(Tema.PIGMENTO_TERRACOTA, Tema.PIGMENTO_ROSA, 0.4f),
                    2.4f, 50 + i);
            contorno(g, circulo(px, py, r));
            g.setColor(Tema.alfa(Tema.TEXTO, 0.45f));
            g.draw(circulo(px, py, r * 0.74f));
        }
    }

    /** Hambúrguer de lado: pão, alface, tomate, queijo e carne. */
    private static void hamburguer(Graphics2D g, float cx, float cy, float u) {
        float largura = u * 0.80f;
        // pão de baixo
        RoundRectangle2D baixo = new RoundRectangle2D.Float(cx - largura, cy + u * 0.26f, largura * 2, u * 0.26f,
                u * 0.22f, u * 0.22f);
        Aquarela.mancha(g, cx, cy + u * 0.39f, largura, u * 0.14f, Tema.PIGMENTO_OCRE, 2.0f, 60);
        // carne
        RoundRectangle2D carne = new RoundRectangle2D.Float(cx - largura * 1.04f, cy + u * 0.04f, largura * 2.08f,
                u * 0.22f, u * 0.2f, u * 0.2f);
        Aquarela.mancha(g, cx, cy + u * 0.15f, largura * 1.04f, u * 0.12f, CARNE, 2.4f, 61);
        // queijo, tomate e alface
        Aquarela.mancha(g, cx, cy - u * 0.0f, largura * 1.0f, u * 0.06f, Tema.PIGMENTO_OCRE, 2.4f, 62);
        Aquarela.mancha(g, cx, cy - u * 0.09f, largura * 0.92f, u * 0.06f, Tema.PIGMENTO_TERRACOTA, 2.2f, 63);
        Aquarela.mancha(g, cx, cy - u * 0.17f, largura * 1.06f, u * 0.08f, Tema.PIGMENTO_SALVIA, 2.2f, 64);
        // pão de cima (cúpula)
        Path2D.Float cupula = new Path2D.Float();
        cupula.moveTo(cx - largura, cy - u * 0.20f);
        cupula.curveTo(cx - largura, cy - u * 0.80f, cx + largura, cy - u * 0.80f, cx + largura, cy - u * 0.20f);
        cupula.closePath();
        Aquarela.mancha(g, cx, cy - u * 0.42f, largura * 0.98f, u * 0.26f, Tema.PIGMENTO_OCRE, 2.0f, 65);
        // gergelim
        g.setColor(Tema.SUPERFICIE);
        float[][] gergelim = {{-0.40f, -0.45f}, {-0.10f, -0.55f}, {0.20f, -0.50f}, {0.45f, -0.38f}, {0.05f, -0.36f}};
        for (float[] p : gergelim) {
            g.fill(new Ellipse2D.Float(cx + p[0] * u, cy + p[1] * u, u * 0.07f, u * 0.035f));
        }
        contorno(g, cupula);
        contorno(g, carne);
        contorno(g, baixo);
        // alface ondulada
        Path2D.Float alface = new Path2D.Float();
        alface.moveTo(cx - largura * 1.06f, cy - u * 0.17f);
        int ondas = 6;
        for (int i = 0; i < ondas; i++) {
            float x0 = cx - largura * 1.06f + i * largura * 2.12f / ondas;
            float x1 = x0 + largura * 2.12f / ondas;
            alface.quadTo((x0 + x1) / 2, cy - u * (i % 2 == 0 ? 0.04f : 0.22f), x1, cy - u * 0.15f);
        }
        g.setColor(Tema.alfa(Tema.TEXTO, 0.55f));
        g.draw(alface);
    }

    /** Batata frita na caixinha. */
    private static void batata(Graphics2D g, float cx, float cy, float u) {
        // palitos
        Graphics2D palitos = (Graphics2D) g.create();
        float[][] posicoes = {{-0.36f, -0.10f}, {-0.20f, -0.30f}, {-0.04f, -0.18f}, {0.12f, -0.36f}, {0.28f, -0.14f},
            {0.40f, -0.26f}};
        for (int i = 0; i < posicoes.length; i++) {
            float px = cx + posicoes[i][0] * u;
            float topo = cy + posicoes[i][1] * u - u * 0.40f;
            RoundRectangle2D palito = new RoundRectangle2D.Float(px - u * 0.06f, topo, u * 0.12f, u * 0.75f,
                    u * 0.04f, u * 0.04f);
            palitos.rotate((i - 2.5) * 0.06, px, topo + u * 0.6f);
            preencher(palitos, palito, Tema.misturar(Tema.PIGMENTO_OCRE, Tema.SUPERFICIE, 0.25f));
            contorno(palitos, palito);
            palitos.rotate(-(i - 2.5) * 0.06, px, topo + u * 0.6f);
        }
        palitos.dispose();
        // caixinha
        Path2D.Float caixa = new Path2D.Float();
        caixa.moveTo(cx - u * 0.58f, cy - u * 0.05f);
        caixa.quadTo(cx, cy + u * 0.12f, cx + u * 0.58f, cy - u * 0.05f);
        caixa.lineTo(cx + u * 0.44f, cy + u * 0.82f);
        caixa.lineTo(cx - u * 0.44f, cy + u * 0.82f);
        caixa.closePath();
        preencher(g, caixa, Tema.SUPERFICIE);
        Aquarela.mancha(g, cx, cy + u * 0.42f, u * 0.50f, u * 0.40f, Tema.PIGMENTO_TERRACOTA, 2.2f, 70);
        contorno(g, caixa);
        g.setColor(Tema.alfa(Tema.TEXTO, 0.5f));
        g.draw(circulo(cx, cy + u * 0.45f, u * 0.13f));
    }

    /** Taco: casca de milho dobrada (meia-lua inclinada) com o recheio aparecendo. */
    private static void taco(Graphics2D g, float cx, float cy, float u) {
        Graphics2D t = (Graphics2D) g.create();
        t.rotate(-0.22, cx, cy);
        float r = u * 0.82f;
        float base = cy - u * 0.10f;
        // recheio: alface por cima da borda, carne e tomate
        Aquarela.mancha(t, cx - r * 0.50f, base - u * 0.02f, u * 0.24f, u * 0.14f, Tema.PIGMENTO_SALVIA, 2.6f, 80);
        Aquarela.mancha(t, cx, base - u * 0.06f, u * 0.30f, u * 0.16f, Tema.PIGMENTO_SALVIA, 2.6f, 81);
        Aquarela.mancha(t, cx + r * 0.50f, base - u * 0.02f, u * 0.24f, u * 0.14f, Tema.PIGMENTO_SALVIA, 2.6f, 82);
        Arc2D interno = new Arc2D.Float(cx - r * 0.86f, base - r * 0.70f, r * 1.72f, r * 1.40f, 180, 180, Arc2D.CHORD);
        Graphics2D recheio = (Graphics2D) t.create();
        recheio.clip(interno);
        Aquarela.mancha(recheio, cx, base + u * 0.10f, r * 0.9f, u * 0.30f, CARNE, 2.4f, 83);
        recheio.dispose();
        Aquarela.mancha(t, cx - r * 0.30f, base + u * 0.06f, u * 0.09f, Tema.PIGMENTO_TERRACOTA, 3.0f, 84);
        Aquarela.mancha(t, cx + r * 0.28f, base + u * 0.08f, u * 0.09f, Tema.PIGMENTO_TERRACOTA, 3.0f, 85);
        // casca: faixa entre o arco de fora e o de dentro
        java.awt.geom.Area casca = new java.awt.geom.Area(new Arc2D.Float(cx - r, base - r, r * 2, r * 2, 180, 180,
                Arc2D.CHORD));
        casca.subtract(new java.awt.geom.Area(interno));
        preencher(t, casca, Tema.SUPERFICIE);
        Graphics2D tinta = (Graphics2D) t.create();
        tinta.clip(casca);
        Aquarela.mancha(tinta, cx, base + r * 0.55f, r * 1.05f, r * 0.70f, Tema.PIGMENTO_OCRE, 2.6f, 86);
        tinta.dispose();
        contorno(t, casca);
        // pintinhas da tortilha
        t.setColor(Tema.alfa(Tema.TEXTO, 0.35f));
        float[][] pintas = {{-0.55f, 0.55f}, {-0.15f, 0.78f}, {0.30f, 0.72f}, {0.62f, 0.42f}};
        for (float[] p : pintas) {
            t.fill(circulo(cx + p[0] * r, base + p[1] * r, u * 0.025f));
        }
        t.dispose();
    }

    /** Prato de macarrão com molho e manjericão. */
    private static void massa(Graphics2D g, float cx, float cy, float u) {
        Aquarela.mancha(g, cx, cy, u * 0.88f, Tema.PIGMENTO_AZUL, 1.3f, 90);
        preencher(g, circulo(cx, cy, u * 0.68f), Tema.SUPERFICIE);
        Aquarela.mancha(g, cx, cy, u * 0.52f, Tema.PIGMENTO_OCRE, 1.8f, 91);
        // fios de macarrão: arcos em várias direções
        g.setColor(Tema.alfa(Tema.misturar(Tema.PIGMENTO_OCRE, Tema.TEXTO, 0.45f), 0.8f));
        for (int i = 0; i < 9; i++) {
            float raio = u * (0.18f + 0.04f * (i % 4));
            float ox = cx + (float) Math.cos(i * 1.7) * u * 0.20f;
            float oy = cy + (float) Math.sin(i * 1.7) * u * 0.20f;
            g.draw(new Arc2D.Float(ox - raio, oy - raio, raio * 2, raio * 2, i * 40, 200, Arc2D.OPEN));
        }
        Aquarela.mancha(g, cx + u * 0.05f, cy - u * 0.05f, u * 0.20f, Tema.PIGMENTO_TERRACOTA, 2.6f, 92);
        folha(g, cx + u * 0.14f, cy - u * 0.22f, u * 0.12f, 0.6, 93);
        contorno(g, circulo(cx, cy, u * 0.88f));
        g.setColor(Tema.alfa(Tema.TEXTO, 0.45f));
        g.draw(circulo(cx, cy, u * 0.68f));
    }

    /** Tigela de sopa com vapor. */
    private static void sopa(Graphics2D g, float cx, float cy, float u) {
        float largura = u * 0.82f;
        float borda = cy - u * 0.02f;
        Arc2D tigela = new Arc2D.Float(cx - largura, borda - largura * 0.85f, largura * 2, largura * 1.7f, 180, 180,
                Arc2D.CHORD);
        preencher(g, tigela, Tema.SUPERFICIE);
        Graphics2D tinta = (Graphics2D) g.create();
        tinta.clip(tigela);
        Aquarela.mancha(tinta, cx, borda + u * 0.45f, largura, u * 0.55f, Tema.PIGMENTO_AZUL, 1.8f, 100);
        tinta.dispose();
        Ellipse2D caldo = new Ellipse2D.Float(cx - largura, borda - u * 0.14f, largura * 2, u * 0.28f);
        Aquarela.mancha(g, cx, borda, largura * 0.96f, u * 0.13f, Tema.PIGMENTO_OCRE, 2.4f, 101);
        g.setColor(Tema.PIGMENTO_SALVIA);
        g.fill(circulo(cx - u * 0.30f, borda - u * 0.02f, u * 0.04f));
        g.fill(circulo(cx + u * 0.20f, borda + u * 0.03f, u * 0.035f));
        g.fill(circulo(cx + u * 0.42f, borda - u * 0.03f, u * 0.03f));
        contorno(g, new Arc2D.Float(cx - largura, borda - largura * 0.85f, largura * 2, largura * 1.7f, 180, 180,
                Arc2D.OPEN));
        contorno(g, caldo);
        // vapor
        g.setColor(Tema.alfa(Tema.TEXTO, 0.5f));
        for (int i = 0; i < 3; i++) {
            float bx = cx - u * 0.28f + i * u * 0.28f;
            Path2D.Float vapor = new Path2D.Float();
            vapor.moveTo(bx, borda - u * 0.22f);
            vapor.curveTo(bx - u * 0.12f, borda - u * 0.38f, bx + u * 0.12f, borda - u * 0.52f, bx, borda - u * 0.70f);
            g.draw(vapor);
        }
    }

    /** Tigela de salada com folhas, tomatinhos e grão-de-bico. */
    private static void salada(Graphics2D g, float cx, float cy, float u) {
        float largura = u * 0.84f;
        float borda = cy + u * 0.02f;
        // folhas por cima da borda
        folha(g, cx - u * 0.42f, borda - u * 0.14f, u * 0.26f, -0.5, 110);
        folha(g, cx + u * 0.38f, borda - u * 0.16f, u * 0.26f, 0.5, 111);
        folha(g, cx - u * 0.02f, borda - u * 0.26f, u * 0.28f, -0.1, 112);
        Aquarela.mancha(g, cx + u * 0.10f, borda - u * 0.06f, u * 0.11f, Tema.PIGMENTO_TERRACOTA, 2.8f, 113);
        Aquarela.mancha(g, cx - u * 0.22f, borda - u * 0.04f, u * 0.10f, Tema.PIGMENTO_TERRACOTA, 2.8f, 114);
        g.setColor(Tema.PIGMENTO_OCRE);
        g.fill(circulo(cx + u * 0.30f, borda - u * 0.02f, u * 0.05f));
        g.fill(circulo(cx - u * 0.48f, borda - u * 0.01f, u * 0.05f));
        g.fill(circulo(cx + u * 0.50f, borda - u * 0.04f, u * 0.045f));
        // tigela
        Arc2D tigela = new Arc2D.Float(cx - largura, borda - largura * 0.8f, largura * 2, largura * 1.6f, 180, 180,
                Arc2D.CHORD);
        preencher(g, tigela, Tema.SUPERFICIE);
        Graphics2D tinta = (Graphics2D) g.create();
        tinta.clip(tigela);
        Aquarela.mancha(tinta, cx, borda + u * 0.42f, largura, u * 0.50f, Tema.PIGMENTO_SALVIA, 1.2f, 115);
        Aquarela.mancha(tinta, cx, borda + u * 0.50f, largura * 0.8f, u * 0.40f, Tema.PIGMENTO_AZUL, 1.2f, 116);
        tinta.dispose();
        contorno(g, new Arc2D.Float(cx - largura, borda - largura * 0.8f, largura * 2, largura * 1.6f, 180, 180,
                Arc2D.OPEN));
        g.draw(new Line2D.Float(cx - largura, borda, cx + largura, borda));
    }

    /** Cupcake com cobertura e cereja. */
    private static void sobremesa(Graphics2D g, float cx, float cy, float u) {
        // forminha
        Path2D.Float forminha = new Path2D.Float();
        forminha.moveTo(cx - u * 0.52f, cy);
        forminha.lineTo(cx + u * 0.52f, cy);
        forminha.lineTo(cx + u * 0.38f, cy + u * 0.78f);
        forminha.lineTo(cx - u * 0.38f, cy + u * 0.78f);
        forminha.closePath();
        preencher(g, forminha, Tema.SUPERFICIE);
        Graphics2D tinta = (Graphics2D) g.create();
        tinta.clip(forminha);
        Aquarela.mancha(tinta, cx, cy + u * 0.40f, u * 0.56f, u * 0.48f, Tema.PIGMENTO_LAVANDA, 2.0f, 120);
        tinta.setColor(Tema.alfa(Tema.TEXTO, 0.4f));
        for (int i = -2; i <= 2; i++) {
            tinta.draw(new Line2D.Float(cx + i * u * 0.18f, cy, cx + i * u * 0.13f, cy + u * 0.78f));
        }
        tinta.dispose();
        contorno(g, forminha);
        // cobertura em "nuvem"
        Aquarela.mancha(g, cx - u * 0.28f, cy - u * 0.10f, u * 0.30f, u * 0.22f, Tema.PIGMENTO_ROSA, 2.2f, 121);
        Aquarela.mancha(g, cx + u * 0.28f, cy - u * 0.10f, u * 0.30f, u * 0.22f, Tema.PIGMENTO_ROSA, 2.2f, 122);
        Aquarela.mancha(g, cx, cy - u * 0.32f, u * 0.34f, u * 0.26f, Tema.PIGMENTO_ROSA, 2.2f, 123);
        Path2D.Float nuvem = new Path2D.Float();
        nuvem.moveTo(cx - u * 0.56f, cy - u * 0.02f);
        nuvem.curveTo(cx - u * 0.70f, cy - u * 0.30f, cx - u * 0.40f, cy - u * 0.40f, cx - u * 0.25f, cy - u * 0.36f);
        nuvem.curveTo(cx - u * 0.20f, cy - u * 0.66f, cx + u * 0.20f, cy - u * 0.66f, cx + u * 0.25f, cy - u * 0.36f);
        nuvem.curveTo(cx + u * 0.40f, cy - u * 0.40f, cx + u * 0.70f, cy - u * 0.30f, cx + u * 0.56f, cy - u * 0.02f);
        contorno(g, nuvem);
        // cereja
        Aquarela.mancha(g, cx + u * 0.04f, cy - u * 0.68f, u * 0.13f, Tema.PIGMENTO_TERRACOTA, 3.0f, 124);
        contorno(g, circulo(cx + u * 0.04f, cy - u * 0.68f, u * 0.11f));
        Path2D.Float cabo = new Path2D.Float();
        cabo.moveTo(cx + u * 0.06f, cy - u * 0.78f);
        cabo.quadTo(cx + u * 0.10f, cy - u * 0.92f, cx + u * 0.24f, cy - u * 0.96f);
        g.draw(cabo);
    }

    /** Copo de suco com canudo e rodela de limão. */
    private static void bebida(Graphics2D g, float cx, float cy, float u) {
        Path2D.Float copo = new Path2D.Float();
        copo.moveTo(cx - u * 0.42f, cy - u * 0.62f);
        copo.lineTo(cx + u * 0.42f, cy - u * 0.62f);
        copo.lineTo(cx + u * 0.32f, cy + u * 0.82f);
        copo.lineTo(cx - u * 0.32f, cy + u * 0.82f);
        copo.closePath();
        // canudo
        Graphics2D canudo = (Graphics2D) g.create();
        canudo.setStroke(new BasicStroke(u * 0.09f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        canudo.setColor(Tema.alfa(Tema.PIGMENTO_TERRACOTA, 0.85f));
        canudo.draw(new Line2D.Float(cx + u * 0.05f, cy + u * 0.30f, cx + u * 0.30f, cy - u * 0.92f));
        canudo.dispose();
        g.setColor(NANQUIM);
        g.draw(new Line2D.Float(cx + u * 0.27f, cy - u * 0.62f, cx + u * 0.30f, cy - u * 0.92f));
        preencher(g, copo, Tema.alfa(Tema.SUPERFICIE, 0.9f));
        Graphics2D tinta = (Graphics2D) g.create();
        tinta.clip(copo);
        Aquarela.mancha(tinta, cx, cy + u * 0.32f, u * 0.48f, u * 0.62f, Tema.PIGMENTO_OCRE, 2.2f, 130);
        Aquarela.mancha(tinta, cx, cy + u * 0.50f, u * 0.40f, u * 0.40f, Tema.PIGMENTO_TERRACOTA, 1.2f, 131);
        tinta.setColor(Tema.alfa(Tema.SUPERFICIE, 0.8f));
        tinta.fill(new RoundRectangle2D.Float(cx - u * 0.20f, cy - u * 0.25f, u * 0.18f, u * 0.18f, 4, 4));
        tinta.fill(new RoundRectangle2D.Float(cx + u * 0.02f, cy - u * 0.12f, u * 0.16f, u * 0.16f, 4, 4));
        tinta.dispose();
        contorno(g, copo);
        g.setColor(Tema.alfa(Tema.TEXTO, 0.45f));
        g.draw(new Line2D.Float(cx - u * 0.39f, cy - u * 0.30f, cx + u * 0.39f, cy - u * 0.30f));
        // rodela de limão na borda
        Aquarela.mancha(g, cx - u * 0.40f, cy - u * 0.62f, u * 0.20f, Tema.PIGMENTO_OCRE, 2.6f, 132);
        contorno(g, circulo(cx - u * 0.40f, cy - u * 0.62f, u * 0.18f));
        g.setColor(Tema.alfa(Tema.TEXTO, 0.45f));
        for (int i = 0; i < 3; i++) {
            double a = Math.PI / 3 * i;
            float dx = (float) Math.cos(a) * u * 0.14f;
            float dy = (float) Math.sin(a) * u * 0.14f;
            g.draw(new Line2D.Float(cx - u * 0.40f - dx, cy - u * 0.62f - dy, cx - u * 0.40f + dx,
                    cy - u * 0.62f + dy));
        }
    }

    /** Prato com garfo e faca (quando o texto não indica a comida). */
    private static void prato(Graphics2D g, float cx, float cy, float u) {
        Aquarela.mancha(g, cx, cy, u * 0.62f, Tema.PIGMENTO_AZUL, 1.3f, 140);
        preencher(g, circulo(cx, cy, u * 0.46f), Tema.SUPERFICIE);
        Aquarela.mancha(g, cx, cy, u * 0.28f, Tema.PIGMENTO_OCRE, 1.6f, 141);
        folha(g, cx + u * 0.10f, cy - u * 0.08f, u * 0.12f, 0.5, 142);
        contorno(g, circulo(cx, cy, u * 0.62f));
        g.setColor(Tema.alfa(Tema.TEXTO, 0.45f));
        g.draw(circulo(cx, cy, u * 0.46f));
        g.setColor(NANQUIM);
        // garfo
        float gx = cx - u * 0.82f;
        g.draw(new Line2D.Float(gx, cy - u * 0.55f, gx, cy + u * 0.60f));
        g.draw(new Line2D.Float(gx - u * 0.07f, cy - u * 0.55f, gx - u * 0.07f, cy - u * 0.30f));
        g.draw(new Line2D.Float(gx + u * 0.07f, cy - u * 0.55f, gx + u * 0.07f, cy - u * 0.30f));
        g.draw(new Arc2D.Float(gx - u * 0.07f, cy - u * 0.40f, u * 0.14f, u * 0.14f, 180, 180, Arc2D.OPEN));
        // faca
        float fx = cx + u * 0.82f;
        Path2D.Float lamina = new Path2D.Float();
        lamina.moveTo(fx, cy + u * 0.60f);
        lamina.lineTo(fx, cy - u * 0.55f);
        lamina.quadTo(fx + u * 0.12f, cy - u * 0.40f, fx + u * 0.06f, cy - u * 0.02f);
        lamina.lineTo(fx, cy - u * 0.02f);
        g.draw(lamina);
    }

    /** Quadrado de papel com o desenho, usado em cartões de item e de pedido. */
    private static class Miniatura extends JComponent {

        private final String tipo;
        private final int tamanho;
        private final boolean desbotado;

        Miniatura(String tipo, int tamanho, boolean desbotado) {
            this.tipo = tipo;
            this.tamanho = tamanho;
            this.desbotado = desbotado;
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(tamanho, tamanho);
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.suavizar(g2);
            RoundRectangle2D fundo = new RoundRectangle2D.Float(0.5f, 0.5f, tamanho - 1, tamanho - 1,
                    tamanho * 0.3f, tamanho * 0.3f);
            g2.setColor(Tema.SUPERFICIE_2);
            g2.fill(fundo);
            g2.setColor(Tema.BORDA);
            g2.draw(fundo);
            desenhar(g2, tipo, tamanho / 2f, tamanho / 2f, tamanho * 0.78f, desbotado);
            g2.dispose();
        }
    }
}
