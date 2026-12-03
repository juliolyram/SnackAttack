package br.com.snackattack.dominio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * Botão desenhado com formas: face, "lábio" inferior que dá volume, contorno e brilho.
 * A posição (x, y) é o canto inferior esquerdo da face em repouso; o lábio fica abaixo dela.
 */
public class Botao {
    public String texto;
    public final boolean principal;
    public final Icone icone;
    public final Color face;
    public final Color labio;
    public final float lipAltura;

    // Geometria definida pelo MenuVertical
    public float x, y, w, h;

    // Estado de animação (0 a 1)
    float hover = 0f;
    float pressao = 0f;

    private final Color tmp = new Color();
    private final Vector2 ponto = new Vector2();
    private boolean cliqueIniciado = false;

    public Botao(String texto, float largura, float altura, Color face, Color labio, Icone icone,
                 boolean principal, float lipAltura) {
        this.texto = texto;
        this.w = largura;
        this.h = altura;
        this.face = face;
        this.labio = labio;
        this.icone = icone;
        this.principal = principal;
        this.lipAltura = lipAltura;
    }

    /** Posiciona o botão com o topo da face em "topo", centrado em "centroX". */
    public void posicionar(float centroX, float topo) {
        x = centroX - w / 2f;
        y = topo - h;
    }

    /** Altura total ocupada, incluindo o lábio. */
    public float alturaTotal() {
        return h + lipAltura;
    }

    public boolean contem(float px, float py) {
        return px >= x && px <= x + w && py >= y - lipAltura && py <= y + h;
    }

    void atualizar(float delta, boolean destacado, boolean pressionado) {
        hover = aproximar(hover, destacado ? 1f : 0f, delta * 12f);
        pressao = aproximar(pressao, pressionado ? 1f : 0f, delta * 20f);
    }

    /**
     * Para botões usados fora de um MenuVertical (como o de pausa): trata mouse e toque e
     * devolve true quando o clique é completado (apertar e soltar sobre o botão).
     */
    public boolean atualizarClique(float delta, Viewport viewport) {
        ponto.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(ponto);
        boolean sobre = contem(ponto.x, ponto.y);
        if (Gdx.input.justTouched()) {
            cliqueIniciado = sobre;
        }
        boolean acionado = false;
        if (cliqueIniciado && !Gdx.input.isTouched()) {
            acionado = sobre;
            cliqueIniciado = false;
        }
        atualizar(delta, sobre, cliqueIniciado && sobre);
        return acionado;
    }

    // ----- Controles que se arrastam ou ajustam (sobrescritos pelo ControleSom) -----

    /** Se true, o MenuVertical repassa pressionar, arrastar, soltar e as setas esquerda/direita. */
    public boolean arrastavel() {
        return false;
    }

    public void aoPressionar(float px, float py) {
    }

    public void aoArrastar(float px, float py) {
    }

    public void aoSoltar() {
    }

    public void ajustar(int direcao) {
    }

    public void aoEnter() {
    }

    private static float aproximar(float atual, float alvo, float passo) {
        if (atual < alvo) return Math.min(alvo, atual + passo);
        return Math.max(alvo, atual - passo);
    }

    protected float escala() {
        return 1f + 0.035f * hover - 0.025f * pressao;
    }

    public void desenharForma(ShapeRenderer s, boolean selecionado, float tempo) {
        float esc = escala();
        float fw = w * esc;
        float fh = h * esc;
        float cx = x + w / 2f;
        float cy = y + h / 2f;
        float fx = cx - fw / 2f;
        float fy = cy - fh / 2f;
        float descida = pressao * (lipAltura - 3f);
        float raio = Math.min(fh * 0.38f, 22f);
        float total = fh + lipAltura;

        // sombra
        s.setColor(0f, 0f, 0f, 0.22f);
        Desenho.arredondado(s, fx + 2f, fy - lipAltura - 9f, fw, total, raio);

        // anel de foco (teclado e mouse)
        if (selecionado) {
            float a = 0.75f + 0.2f * MathUtils.sin(tempo * 5f);
            s.setColor(1f, 0.9f, 0.7f, a);
            Desenho.arredondado(s, fx - 7f, fy - lipAltura - 7f, fw + 14f, total + 14f, raio + 7f);
        }

        // contorno geral, lábio e face
        s.setColor(Paleta.CONTORNO);
        Desenho.arredondado(s, fx - 3f, fy - lipAltura - 3f, fw + 6f, total + 6f, raio + 3f);
        s.setColor(labio);
        Desenho.arredondado(s, fx, fy - lipAltura, fw, total, raio);
        s.setColor(Paleta.CONTORNO);
        Desenho.arredondado(s, fx - 2f, fy - descida - 2f, fw + 4f, fh + 4f, raio + 2f);
        tmp.set(face).lerp(Color.WHITE, 0.14f * hover);
        s.setColor(tmp);
        Desenho.arredondado(s, fx, fy - descida, fw, fh, raio);

        // brilho na metade superior
        tmp.set(face).lerp(Color.WHITE, 0.3f);
        tmp.a = 0.55f;
        s.setColor(tmp);
        Desenho.arredondado(s, fx + 6f, fy - descida + fh * 0.5f, fw - 12f, fh * 0.42f, raio * 0.6f);

        if (icone != Icone.NENHUM) {
            float ix = texto.isEmpty() ? cx : fx + fh * 0.78f;
            float iy = fy - descida + fh / 2f;
            float tam = fh * (texto.isEmpty() ? 0.46f : 0.42f);
            Desenho.icone(s, icone, ix + 1.5f, iy - 2f, tam, Paleta.CONTORNO, Paleta.CONTORNO);
            Desenho.icone(s, icone, ix, iy, tam, Paleta.CREME, face);
        }
    }

    public void desenharTexto(SpriteBatch batch, BitmapFont fonte, GlyphLayout layout) {
        float base = fonte.getScaleX();
        fonte.getData().setScale(base * escala());
        fonte.setColor(Paleta.CREME);
        layout.setText(fonte, texto);
        float cx = x + w / 2f + (icone != Icone.NENHUM ? h * 0.35f : 0f);
        float cy = y + h / 2f - pressao * (lipAltura - 3f);
        fonte.draw(batch, texto, cx - layout.width / 2f, cy + fonte.getCapHeight() / 2f);
        fonte.getData().setScale(base);
    }
}
