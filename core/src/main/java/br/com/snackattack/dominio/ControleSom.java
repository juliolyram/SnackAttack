package br.com.snackattack.dominio;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/**
 * Linha "Som" usada na pausa e nas Configurações: alto-falante que liga e desliga o som,
 * rótulo, barra de volume que pode ser arrastada e o valor em porcentagem.
 * Teclado: setas esquerda e direita ajustam o volume, Enter liga ou desliga o som.
 * Atua direto no GerenciadorAudio, então vale para todos os efeitos.
 */
public class ControleSom extends Botao {
    private static final float PASSO = 0.1f;

    private final GerenciadorAudio audio;
    private boolean arrastando = false;

    public ControleSom(GerenciadorAudio audio, float largura, float altura, Color face, Color labio) {
        super("Som", largura, altura, face, labio, Icone.NENHUM, false, 10f);
        this.audio = audio;
    }

    // ----- geometria da barra -----

    private float trilhoInicio() {
        return x + 122f;
    }

    private float trilhoFim() {
        return x + w - 84f;
    }

    private boolean somAtivo() {
        return !audio.mudo() && audio.volume() > 0f;
    }

    // ----- comportamento -----

    @Override
    protected float escala() {
        return 1f; // a barra não cresce ao passar o mouse, para o arraste ficar preciso
    }

    @Override
    void atualizar(float delta, boolean destacado, boolean pressionado) {
        super.atualizar(delta, destacado, false);
    }

    @Override
    public boolean arrastavel() {
        return true;
    }

    @Override
    public void aoPressionar(float px, float py) {
        if (px < x + 112f) {
            audio.alternarMudo(); // toque no alto-falante ou no rótulo
            audio.salvar();
            audio.tocar(Efeito.AJUSTE);
            arrastando = false;
        } else {
            arrastando = true;
            definirPelaPosicao(px);
        }
    }

    @Override
    public void aoArrastar(float px, float py) {
        if (arrastando) {
            definirPelaPosicao(px);
        }
    }

    @Override
    public void aoSoltar() {
        if (arrastando) {
            arrastando = false;
            audio.salvar();
            audio.tocar(Efeito.AJUSTE); // amostra do novo volume
        }
    }

    @Override
    public void ajustar(int direcao) {
        float novo = Math.round((audio.volume() + direcao * PASSO) / PASSO) * PASSO;
        audio.definirVolume(novo);
        audio.salvar();
        audio.tocar(Efeito.AJUSTE);
    }

    @Override
    public void aoEnter() {
        audio.alternarMudo();
        audio.salvar();
        audio.tocar(Efeito.AJUSTE);
    }

    private void definirPelaPosicao(float px) {
        float f = (px - trilhoInicio()) / (trilhoFim() - trilhoInicio());
        audio.definirVolume(MathUtils.clamp(f, 0f, 1f));
    }

    // ----- desenho -----

    @Override
    public void desenharForma(ShapeRenderer s, boolean selecionado, float tempo) {
        super.desenharForma(s, selecionado, tempo);

        float cy = y + h / 2f;
        boolean ativo = somAtivo();
        Icone icone = ativo ? Icone.SOM : Icone.MUDO;
        float tam = h * 0.4f;
        float ix = x + 36f;
        Desenho.icone(s, icone, ix + 1.5f, cy - 2f, tam, Paleta.CONTORNO, Paleta.CONTORNO);
        Desenho.icone(s, icone, ix, cy, tam, Paleta.CREME, face);

        float x0 = trilhoInicio();
        float x1 = trilhoFim();
        float fracao = audio.volume();
        s.setColor(Paleta.CONTORNO);
        Desenho.arredondado(s, x0 - 2f, cy - 8f, x1 - x0 + 4f, 16f, 8f);
        s.setColor(Paleta.PAINEL);
        Desenho.arredondado(s, x0, cy - 6f, x1 - x0, 12f, 6f);
        if (fracao > 0f) {
            s.setColor(ativo ? Paleta.OURO : Paleta.MARROM_BORDA);
            Desenho.arredondado(s, x0, cy - 6f, Math.max(12f, (x1 - x0) * fracao), 12f, 6f);
        }
        float kx = x0 + (x1 - x0) * fracao;
        s.setColor(Paleta.CONTORNO);
        s.circle(kx, cy, 12f, 20);
        s.setColor(ativo ? Paleta.CREME : Paleta.CREME_SUAVE);
        s.circle(kx, cy, 9f, 20);
    }

    @Override
    public void desenharTexto(SpriteBatch batch, BitmapFont fonte, GlyphLayout layout) {
        float cy = y + h / 2f + fonte.getCapHeight() / 2f;
        fonte.setColor(Paleta.CREME);
        fonte.draw(batch, "Som", x + 62f, cy);

        String valor = somAtivo() ? Math.round(audio.volume() * 100f) + "%" : "Mudo";
        float base = fonte.getScaleX();
        fonte.getData().setScale(base * 0.8f);
        layout.setText(fonte, valor);
        fonte.draw(batch, valor, x + w - 42f - layout.width / 2f,
            y + h / 2f + fonte.getCapHeight() / 2f);
        fonte.getData().setScale(base);
    }
}
