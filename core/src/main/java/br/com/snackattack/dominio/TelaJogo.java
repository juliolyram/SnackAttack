package br.com.snackattack.dominio;

import br.com.snackattack.Mundo;
import br.com.snackattack.Main;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

/**
 * A partida. Delega ao Mundo a atualização e o desenho; aqui ficam só o botão de pausa
 * (canto superior direito) e a pausa, que é uma camada desenhada por cima: enquanto estiver pausado o Mundo simplesmente não é atualizado, então jogador, inimigos,
 * física e animações ficam congelados exatamente onde estavam.
 */
public class TelaJogo extends ScreenAdapter {
    private static final float MARGEM_BOTAO = 20f;
    private static final float TAMANHO_BOTAO = 52f;

    private final Main main;
    private final Recursos rec;
    private final ExtendViewport viewport = new ExtendViewport(16f, 9f);
    private final ExtendViewport viewportUi = new ExtendViewport(1280f, 720f);
    private final MenuPausa menuPausa;
    private final Botao botaoPausa;
    private final Mundo mundo;
    private boolean pausado = false;
    private float tempo = 0f;

    public TelaJogo(Main main, Recursos rec) {
        this.main = main;
        this.rec = rec;
        this.mundo = new Mundo(rec.audio);
        this.menuPausa = new MenuPausa(rec);
        this.botaoPausa = new Botao("", TAMANHO_BOTAO, TAMANHO_BOTAO, Paleta.MARROM,
            Paleta.MARROM_BORDA, Icone.PAUSA, false, 6f);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(null);
    }

    private void pausar() {
        rec.audio.tocar(Efeito.PAUSAR);
        pausado = true;
        menuPausa.abrir();
    }

    private void retomar() {
        rec.audio.tocar(Efeito.RETOMAR);
        pausado = false;
    }

    @Override
    public void render(float delta) {
        delta = Math.min(delta, 0.1f);
        tempo += delta;

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (pausado) {
                retomar();
            } else {
                pausar();
            }
        } else if (pausado) {
            switch (menuPausa.atualizar(delta, viewportUi)) {
                case CONTINUAR:
                    retomar();
                    break;
                case MENU:
                    rec.audio.tocar(Efeito.CLIQUE);
                    rec.audio.salvar();
                    main.mostrarMenu();
                    return;
                default:
                    break;
            }
        } else {
            botaoPausa.posicionar(viewportUi.getWorldWidth() - MARGEM_BOTAO - TAMANHO_BOTAO / 2f,
                viewportUi.getWorldHeight() - MARGEM_BOTAO);
            if (botaoPausa.atualizarClique(delta, viewportUi)) {
                pausar(); // antes do update: o mundo já não avança neste quadro
            }
        }

        if (!pausado) {
            mundo.update(delta, viewport.getWorldWidth(), viewport.getWorldHeight());
        }

        mundo.renderizar(rec.batch, viewport);

        if (pausado) {
            menuPausa.desenhar(viewportUi);
        } else {
            desenharBotaoPausa();
        }
    }

    private void desenharBotaoPausa() {
        viewportUi.apply(true);
        rec.forma.setProjectionMatrix(viewportUi.getCamera().combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        rec.forma.begin(ShapeRenderer.ShapeType.Filled);
        botaoPausa.desenharForma(rec.forma, false, tempo);
        rec.forma.end();
    }

    @Override
    public void resize(int largura, int altura) {
        if (largura <= 0 || altura <= 0) return;
        viewport.update(largura, altura, false);
        viewportUi.update(largura, altura, true);
        rec.fontes.ajustar(TelaBase.pixelsPorUnidade(viewportUi));
        mundo.redimensionar(largura, altura);
    }

    @Override
    public void dispose() {
        mundo.dispose();
    }
}
