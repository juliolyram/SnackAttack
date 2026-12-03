package br.com.snackattack.dominio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * Lista vertical de botões com navegação por teclado (setas ou W/S, Enter),
 * mouse (passar e clicar) e toque. O clique só vale se o botão for solto sobre o mesmo botão.
 */
public class MenuVertical {
    private final GerenciadorAudio audio;
    private final Array<Botao> botoes = new Array<>();
    private final Vector2 ponto = new Vector2();
    private final GlyphLayout layout = new GlyphLayout();
    private int selecionado = 0;
    private int pressionado = -1;
    private int mouseXAnterior = -1;
    private int mouseYAnterior = -1;

    public MenuVertical(GerenciadorAudio audio) {
        this.audio = audio;
    }

    public void adicionar(Botao botao) {
        botoes.add(botao);
    }

    public Botao get(int indice) {
        return botoes.get(indice);
    }

    public int tamanho() {
        return botoes.size;
    }

    public Botao selecionado() {
        return botoes.get(selecionado);
    }

    /** Volta ao primeiro botão e limpa estados de clique; usar ao abrir a tela. */
    public void reiniciar() {
        selecionado = 0;
        pressionado = -1;
        mouseXAnterior = Gdx.input.getX();
        mouseYAnterior = Gdx.input.getY();
        for (int i = 0; i < botoes.size; i++) {
            botoes.get(i).hover = 0f;
            botoes.get(i).pressao = 0f;
        }
    }

    /** Empilha os botões para baixo a partir de topoY, centralizados em centroX. */
    public void organizar(float centroX, float topoY, float espaco) {
        float y = topoY;
        for (int i = 0; i < botoes.size; i++) {
            Botao b = botoes.get(i);
            b.x = centroX - b.w / 2f;
            b.y = y - b.h;
            y -= b.alturaTotal() + espaco;
        }
    }

    /** Altura total da pilha de botões. */
    public float alturaTotal(float espaco) {
        float total = 0f;
        for (int i = 0; i < botoes.size; i++) {
            total += botoes.get(i).alturaTotal();
        }
        return total + espaco * Math.max(0, botoes.size - 1);
    }

    /** Processa a entrada e devolve o índice do botão acionado, ou -1. */
    public int atualizar(float delta, Viewport viewport) {
        if (botoes.size == 0) return -1;
        int acionado = -1;
        int selecaoAnterior = selecionado;

        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.W)) {
            selecionado = (selecionado - 1 + botoes.size) % botoes.size;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN) || Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            selecionado = (selecionado + 1) % botoes.size;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
            botoes.get(selecionado).ajustar(-1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            botoes.get(selecionado).ajustar(1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_ENTER)) {
            if (botoes.get(selecionado).arrastavel()) {
                botoes.get(selecionado).aoEnter();
            } else {
                acionado = selecionado;
            }
        }

        int mx = Gdx.input.getX();
        int my = Gdx.input.getY();
        ponto.set(mx, my);
        viewport.unproject(ponto);
        int sobre = -1;
        for (int i = 0; i < botoes.size; i++) {
            if (botoes.get(i).contem(ponto.x, ponto.y)) {
                sobre = i;
                break;
            }
        }

        boolean moveu = mx != mouseXAnterior || my != mouseYAnterior;
        mouseXAnterior = mx;
        mouseYAnterior = my;
        if (moveu && sobre >= 0) {
            selecionado = sobre;
        }

        if (Gdx.input.justTouched()) {
            pressionado = sobre;
            if (sobre >= 0) {
                selecionado = sobre;
                if (botoes.get(sobre).arrastavel()) {
                    botoes.get(sobre).aoPressionar(ponto.x, ponto.y);
                }
            }
        }
        if (pressionado >= 0 && Gdx.input.isTouched() && botoes.get(pressionado).arrastavel()) {
            botoes.get(pressionado).aoArrastar(ponto.x, ponto.y);
        }
        if (pressionado >= 0 && !Gdx.input.isTouched()) {
            if (botoes.get(pressionado).arrastavel()) {
                botoes.get(pressionado).aoSoltar();
            } else if (sobre == pressionado) {
                acionado = pressionado;
            }
            pressionado = -1;
        }

        if (selecionado != selecaoAnterior) {
            audio.tocar(Efeito.NAVEGAR);
        }

        boolean segurando = pressionado >= 0 && sobre == pressionado;
        for (int i = 0; i < botoes.size; i++) {
            botoes.get(i).atualizar(delta, i == selecionado, segurando && i == pressionado);
        }
        return acionado;
    }

    public void desenharFormas(ShapeRenderer s, float tempo) {
        for (int i = 0; i < botoes.size; i++) {
            botoes.get(i).desenharForma(s, i == selecionado, tempo);
        }
    }

    public void desenharTextos(SpriteBatch batch, Fontes fontes) {
        for (int i = 0; i < botoes.size; i++) {
            Botao b = botoes.get(i);
            b.desenharTexto(batch, b.principal ? fontes.botaoGrande : fontes.botao, layout);
        }
    }
}
