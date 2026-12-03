package br.com.snackattack.dominio;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/** Funções de desenho com ShapeRenderer. Todas pressupõem um begin(Filled) ativo. */
public final class Desenho {
    private static final int SEGMENTOS = 20;

    private Desenho() {
    }

    /** Retângulo com cantos arredondados; x e y são o canto inferior esquerdo. */
    public static void arredondado(ShapeRenderer s, float x, float y, float w, float h, float raio) {
        float r = Math.max(0f, Math.min(raio, Math.min(w, h) / 2f));
        s.rect(x + r, y, w - 2f * r, h);
        s.rect(x, y + r, w, h - 2f * r);
        s.circle(x + r, y + r, r, SEGMENTOS);
        s.circle(x + w - r, y + r, r, SEGMENTOS);
        s.circle(x + r, y + h - r, r, SEGMENTOS);
        s.circle(x + w - r, y + h - r, r, SEGMENTOS);
    }

    /** Painel escuro com contorno duplo (escuro e creme), centrado em (cx, cy). */
    public static void painel(ShapeRenderer s, float cx, float cy, float w, float h) {
        float x = cx - w / 2f;
        float y = cy - h / 2f;
        s.setColor(0f, 0f, 0f, 0.25f);
        arredondado(s, x, y - 10f, w, h, 30f);
        s.setColor(Paleta.CONTORNO);
        arredondado(s, x - 6f, y - 6f, w + 12f, h + 12f, 34f);
        s.setColor(Paleta.CREME);
        arredondado(s, x - 3f, y - 3f, w + 6f, h + 6f, 32f);
        s.setColor(Paleta.PAINEL.r, Paleta.PAINEL.g, Paleta.PAINEL.b, 0.94f);
        arredondado(s, x, y, w, h, 30f);
    }

    /** Desenha um símbolo centrado em (cx, cy) com tamanho aproximado tam. */
    public static void icone(ShapeRenderer s, Icone icone, float cx, float cy, float tam,
                             Color cor, Color fundo) {
        s.setColor(cor);
        switch (icone) {
            case JOGAR:
                s.triangle(cx - tam * 0.35f, cy - tam * 0.5f,
                    cx - tam * 0.35f, cy + tam * 0.5f,
                    cx + tam * 0.5f, cy);
                break;
            case PAUSA:
                // dois traços verticais, o símbolo convencional de pausa
                s.rect(cx - tam * 0.38f, cy - tam * 0.5f, tam * 0.28f, tam);
                s.rect(cx + tam * 0.10f, cy - tam * 0.5f, tam * 0.28f, tam);
                break;
            case MENU:
                for (int i = -1; i <= 1; i++) {
                    s.rect(cx - tam * 0.5f, cy + i * tam * 0.34f - tam * 0.09f, tam, tam * 0.18f);
                }
                break;
            case SOM:
            case MUDO: {
                // alto-falante: caixa + cone
                float x = cx - tam * 0.55f;
                s.rect(x, cy - tam * 0.2f, tam * 0.3f, tam * 0.4f);
                s.triangle(x + tam * 0.3f, cy + tam * 0.2f, x + tam * 0.3f, cy - tam * 0.2f,
                    x + tam * 0.75f, cy - tam * 0.5f);
                s.triangle(x + tam * 0.3f, cy + tam * 0.2f, x + tam * 0.75f, cy - tam * 0.5f,
                    x + tam * 0.75f, cy + tam * 0.5f);
                if (icone == Icone.SOM) {
                    // três barras crescentes, como indicador de volume
                    s.rect(x + tam * 0.9f, cy - tam * 0.15f, tam * 0.1f, tam * 0.3f);
                    s.rect(x + tam * 1.08f, cy - tam * 0.27f, tam * 0.1f, tam * 0.54f);
                    s.rect(x + tam * 1.26f, cy - tam * 0.4f, tam * 0.1f, tam * 0.8f);
                } else {
                    float larg = tam * 0.12f;
                    float comp = tam * 0.7f;
                    float xx = x + tam * 1.1f;
                    s.rect(xx - larg / 2f, cy - comp / 2f, larg / 2f, comp / 2f, larg, comp, 1f, 1f, 45f);
                    s.rect(xx - larg / 2f, cy - comp / 2f, larg / 2f, comp / 2f, larg, comp, 1f, 1f, -45f);
                }
                break;
            }
            default:
                break;
        }
    }
}
