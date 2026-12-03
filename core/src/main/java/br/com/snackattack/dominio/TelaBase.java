package br.com.snackattack.dominio;

import br.com.snackattack.Main;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

/**
 * Base das telas de menu: viewport virtual 1280x720 que se estende em outras proporções,
 * cenário compartilhado e ciclo de desenho em três camadas (cenário, formas, textos).
 */
public abstract class TelaBase extends ScreenAdapter {
    protected final Main main;
    protected final Recursos rec;
    protected final ExtendViewport vp = new ExtendViewport(1280f, 720f);
    protected float tempo = 0f;
    protected boolean comPersonagens = false;

    protected TelaBase(Main main, Recursos rec) {
        this.main = main;
        this.rec = rec;
    }

    /** Atualiza a lógica. Devolve false se a tela foi trocada e o quadro deve parar aqui. */
    protected abstract boolean atualizar(float delta);

    protected abstract void formas(ShapeRenderer forma);

    protected abstract void textos(SpriteBatch batch);

    @Override
    public void show() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void render(float delta) {
        delta = Math.min(delta, 0.1f);
        tempo += delta;
        if (!atualizar(delta)) {
            return;
        }

        ScreenUtils.clear(0f, 0f, 0f, 1f);
        vp.apply(true);
        rec.batch.setProjectionMatrix(vp.getCamera().combined);
        rec.forma.setProjectionMatrix(vp.getCamera().combined);

        rec.batch.begin();
        rec.cenario.desenhar(rec.batch, vp.getWorldWidth(), vp.getWorldHeight(), tempo, comPersonagens);
        rec.batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        rec.forma.begin(ShapeRenderer.ShapeType.Filled);
        formas(rec.forma);
        rec.forma.end();

        rec.batch.begin();
        textos(rec.batch);
        rec.batch.end();
    }

    @Override
    public void resize(int largura, int altura) {
        if (largura <= 0 || altura <= 0) return;
        vp.update(largura, altura, true);
        rec.fontes.ajustar(pixelsPorUnidade(vp));
    }

    /** Quantos pixels reais cabem em uma unidade da interface (considera telas HiDPI). */
    public static float pixelsPorUnidade(com.badlogic.gdx.utils.viewport.Viewport viewport) {
        float hidpi = Gdx.graphics.getWidth() > 0
            ? Gdx.graphics.getBackBufferWidth() / (float) Gdx.graphics.getWidth() : 1f;
        return viewport.getScreenWidth() / viewport.getWorldWidth() * hidpi;
    }
}
