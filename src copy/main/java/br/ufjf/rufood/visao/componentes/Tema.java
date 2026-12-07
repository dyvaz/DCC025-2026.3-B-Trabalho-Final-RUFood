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

import br.ufjf.rufood.modelo.pedido.situacao.AguardandoAceite;
import br.ufjf.rufood.modelo.pedido.situacao.EmEntrega;
import br.ufjf.rufood.modelo.pedido.situacao.EmPreparo;
import br.ufjf.rufood.modelo.pedido.situacao.Entregue;
import br.ufjf.rufood.modelo.pedido.situacao.SituacaoPedido;
import br.ufjf.rufood.servico.Servico;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;

/**
 * Identidade visual do RUFood: estilo aquarela sobre papel.
 *
 * Fundo claro cor de papel, texto em tom de "tinta" marrom-escuro, uma única
 * cor de destaque (terracota) e cores de apoio suaves, como pigmentos de
 * aquarela. Centralizar tudo aqui garante que o sistema inteiro fique
 * consistente e permite trocar uma cor em um único lugar.
 */
public final class Tema {

    // ---------------- Papel (do fundo para a frente) ----------------
    public static final Color FUNDO = new Color(0xF5EEE1);
    public static final Color FUNDO_LATERAL = new Color(0xEDE3D1);
    public static final Color SUPERFICIE = new Color(0xFFFBF4);
    public static final Color SUPERFICIE_2 = new Color(0xFAF4EA);
    public static final Color SUPERFICIE_3 = new Color(0xEEE4D3);
    public static final Color BORDA = new Color(0xE3D7C3);
    public static final Color BORDA_FORTE = new Color(0xC9B89D);

    // ---------------- Tinta (texto) ----------------
    public static final Color TEXTO = new Color(0x3A2E28);
    public static final Color TEXTO_2 = new Color(0x65574C);
    public static final Color TEXTO_3 = new Color(0x948475);

    // ---------------- Cor de destaque (uma só, para não poluir) ----------------
    public static final Color ACENTO = new Color(0xB8593A);

    // ---------------- Cores de situação (tons suaves) ----------------
    public static final Color SUCESSO = new Color(0x5B8A57);
    public static final Color ALERTA = new Color(0xB7832A);
    public static final Color PERIGO = new Color(0xAF4A3A);
    public static final Color INFO = new Color(0x4D7396);
    public static final Color VIOLETA = new Color(0x7B6797);

    // ---------------- Pigmentos usados nas manchas de aquarela ----------------
    public static final Color PIGMENTO_TERRACOTA = new Color(0xD98565);
    public static final Color PIGMENTO_OCRE = new Color(0xE2B35E);
    public static final Color PIGMENTO_SALVIA = new Color(0x9BB487);
    public static final Color PIGMENTO_AZUL = new Color(0x8DAEC9);
    public static final Color PIGMENTO_LAVANDA = new Color(0xB4A2C8);
    public static final Color PIGMENTO_ROSA = new Color(0xE0A29B);

    // ---------------- Tipografia ----------------
    private static final String FAMILIA = escolher(new String[]{"Segoe UI", "Inter", "Helvetica Neue", "Ubuntu",
        "Noto Sans", "DejaVu Sans"}, Font.SANS_SERIF);
    private static final String FAMILIA_TITULO = escolher(new String[]{"Georgia", "Lora", "Palatino Linotype",
        "Cambria", "Noto Serif", "DejaVu Serif"}, Font.SERIF);

    // tamanhos um pouco maiores que o comum, para facilitar a leitura
    public static final float TITULO_1 = 28f;
    public static final float TITULO_2 = 21f;
    public static final float TITULO_3 = 17f;
    public static final float CORPO = 15f;
    public static final float PEQUENO = 13.5f;
    public static final float MINIMO = 12f;

    public static final int RAIO = 14;

    private Tema() {
        // classe utilitária
    }

    /** Procura a primeira fonte da lista instalada no computador. */
    private static String escolher(String[] preferidas, String padrao) {
        String[] instaladas = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String preferida : preferidas) {
            for (String instalada : instaladas) {
                if (instalada.equalsIgnoreCase(preferida)) {
                    return instalada;
                }
            }
        }
        return padrao;
    }

    public static Color acento() {
        return ACENTO;
    }

    /** Texto comum. */
    public static Font fonte(float tamanho) {
        return new Font(FAMILIA, Font.PLAIN, 1).deriveFont(tamanho);
    }

    /** Texto em negrito. */
    public static Font negrito(float tamanho) {
        return new Font(FAMILIA, Font.BOLD, 1).deriveFont(tamanho);
    }

    /** Títulos: fonte serifada, combina com o estilo artesanal da aquarela. */
    public static Font titulo(float tamanho) {
        return new Font(FAMILIA_TITULO, Font.BOLD, 1).deriveFont(tamanho);
    }

    /** Liga a suavização de bordas e de texto. */
    public static void suavizar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    /** Mesma cor com outra transparência (0 = invisível, 1 = opaca). */
    public static Color alfa(Color cor, float alfa) {
        int a = Math.max(0, Math.min(255, Math.round(alfa * 255)));
        return new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), a);
    }

    /** Interpola duas cores (t = 0 devolve a, t = 1 devolve b). */
    public static Color misturar(Color a, Color b, float t) {
        float u = Math.max(0, Math.min(1, t));
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * u),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * u),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * u),
                Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * u));
    }

    /** Cor de cada situação do pedido nos selos e na linha do tempo. */
    public static Color corDaSituacao(SituacaoPedido situacao) {
        if (situacao instanceof AguardandoAceite) {
            return ALERTA;
        }
        if (situacao instanceof EmPreparo) {
            return VIOLETA;
        }
        if (situacao instanceof EmEntrega) {
            return INFO;
        }
        if (situacao instanceof Entregue) {
            return SUCESSO;
        }
        return PERIGO;
    }

    /** Cor do status do restaurante (Aberto, Fechado, Lotado). */
    public static Color corDoStatus(String status) {
        if (Servico.STATUS_ABERTO.equals(status)) {
            return SUCESSO;
        }
        if (Servico.STATUS_LOTADO.equals(status)) {
            return ALERTA;
        }
        return TEXTO_3;
    }

    /** Pigmento estável a partir de um texto: cada restaurante ganha a sua "cor de tinta". */
    public static Color pigmentoDe(String texto) {
        Color[] pigmentos = {PIGMENTO_TERRACOTA, PIGMENTO_SALVIA, PIGMENTO_AZUL, PIGMENTO_OCRE,
            PIGMENTO_LAVANDA, PIGMENTO_ROSA};
        return pigmentos[Math.abs(texto.hashCode()) % pigmentos.length];
    }
}
