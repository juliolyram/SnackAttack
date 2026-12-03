package br.com.snackattack.dominio;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Npc {

    private Texture textura;
    private TextureRegion sprite;
    private float x, y;
    private float largura = 1f, altura = 1f;

    private String[] falas;
    private int falaAtual = 0;
    private boolean conversando = false;

    public Npc(float x, float y, String... falas) {
        this.x = x;
        this.y = y;
        this.falas = falas;

        textura = new Texture("spritesheet_boneco.png");
        sprite = TextureRegion.split(textura, 113, 113)[0][3];
    }

    /** Construtor para NPCs com sprites próprios, mantendo o construtor original compatível. */
    public Npc(String arquivoImagem, float altura, float x, float y, String... falas) {
        this.x = x;
        this.y = y;
        this.falas = falas;
        this.textura = new Texture(arquivoImagem);
        this.textura.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        this.sprite = new TextureRegion(textura);
        this.altura = altura;
        this.largura = altura * textura.getWidth() / textura.getHeight();
    }

    public void render(SpriteBatch batch) {
        batch.draw(sprite, x - largura / 2f, y - 0.5f, largura, altura);
    }

    public boolean estaPerto(float jogadorX, float jogadorY) {
        float distanciaX = jogadorX - x;
        float distanciaY = jogadorY - y;

        return distanciaX * distanciaX + distanciaY * distanciaY < 2.25f;
    }

    public void conversar() {
        conversando = true;
        falaAtual++;

        if (falaAtual >= falas.length) {
            falaAtual = 0;
        }
    }

    public String getFala() {
        return falas[falaAtual];
    }

    public boolean estaConversando() {
        return conversando;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public void dispose() {
        textura.dispose();
    }
}
