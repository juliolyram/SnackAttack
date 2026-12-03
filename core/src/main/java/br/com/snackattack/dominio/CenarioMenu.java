package br.com.snackattack.dominio;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;

/**
 * Cenário das telas de menu, montado só com imagens que já existem no projeto:
 * céu e mar (background.png), nuvens (clouds.png), faixa de grama (ground.png),
 * o boneco e o hambúrguer do jogo. Nada do jogo em si é alterado.
 */
public class CenarioMenu {
    private static final float FUNDO_L = 576f;
    private static final float FUNDO_A = 324f;
    private static final float CHAO_ESCALA = 2.5f;
    private static final float CHAO_LINHA_TOPO = 150f; // primeira linha opaca de ground.png
    private static final float CHAO_ALTURA_IMG = 180f;

    private final Texture fundo;
    private final Texture nuvens;
    private final Texture chao;
    private final Texture hamburger;
    private final Animation<TextureRegion> boneco;

    public CenarioMenu(Texture fundo, Texture nuvens, Texture chao, Texture hamburger,
                       Animation<TextureRegion> boneco) {
        this.fundo = fundo;
        this.nuvens = nuvens;
        this.chao = chao;
        this.hamburger = hamburger;
        this.boneco = boneco;
    }

    /** Altura (em unidades de interface) do topo da grama, onde os personagens pisam. */
    public static float alturaDoChao() {
        return (CHAO_ALTURA_IMG - CHAO_LINHA_TOPO) * CHAO_ESCALA - 6f;
    }

    public void desenhar(SpriteBatch batch, float largura, float altura, float tempo,
                         boolean personagens) {
        batch.setColor(1f, 1f, 1f, 1f);

        // céu e mar cobrindo a tela inteira, sem distorcer
        float escala = Math.max(largura / FUNDO_L, altura / FUNDO_A);
        float dw = FUNDO_L * escala;
        float dh = FUNDO_A * escala;
        float x0 = (largura - dw) / 2f;
        float y0 = (altura - dh) / 2f;
        batch.draw(fundo, x0, y0, dw, dh);

        // nuvens à deriva, duas cópias lado a lado para fechar o ciclo
        float deslocamento = (tempo * 10f) % dw;
        batch.setColor(1f, 1f, 1f, 0.92f);
        batch.draw(nuvens, x0 + deslocamento - dw, y0, dw, dh);
        batch.draw(nuvens, x0 + deslocamento, y0, dw, dh);
        batch.setColor(1f, 1f, 1f, 1f);

        // faixa de grama no rodapé
        float cw = chao.getWidth() * CHAO_ESCALA;
        float ch = chao.getHeight() * CHAO_ESCALA;
        for (float x = 0f; x < largura; x += cw) {
            batch.draw(chao, x, 0f, cw, ch);
        }

        if (personagens) {
            float base = alturaDoChao();
            float tamanho = 150f;

            // boneco parado (animação de respirar do próprio jogo), à esquerda
            TextureRegion quadro = boneco.getKeyFrame(tempo);
            batch.draw(quadro, largura / 2f - 330f - tamanho / 2f, base - 4f, tamanho, tamanho);

            // hambúrguer inimigo, à direita, saltitando de leve
            float salto = Math.abs(MathUtils.sin(tempo * 3f)) * 16f;
            batch.draw(hamburger, largura / 2f + 330f - tamanho / 2f, base - 14f + salto,
                tamanho, tamanho);
        }
    }
}
