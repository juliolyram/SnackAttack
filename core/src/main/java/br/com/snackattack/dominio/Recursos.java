package br.com.snackattack.dominio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;

/** Recursos compartilhados pelas telas: criados uma vez no Main e descartados no dispose(). */
public class Recursos implements Disposable {
    public final SpriteBatch batch = new SpriteBatch();
    public final ShapeRenderer forma = new ShapeRenderer();
    public final Fontes fontes = new Fontes();
    public final Configuracoes config;
    public final GerenciadorAudio audio;

    public final Texture hamburger;
    public final CenarioMenu cenario;

    private final Texture fundo;
    private final Texture nuvens;
    private final Texture chao;
    private final Texture boneco;

    public Recursos() {
        Preferences prefs = Gdx.app.getPreferences("br.com.snackattack");
        config = new Configuracoes(prefs);
        audio = new GerenciadorAudio(prefs);
        fundo = carregar("background.png");
        nuvens = carregar("clouds.png");
        chao = carregar("ground.png");
        hamburger = carregar("hamburger.png");
        boneco = carregar("spritesheet_boneco.png");

        // mesmos quadros de "parado" usados pelo Jogador
        TextureRegion[] quadros = TextureRegion.split(boneco, 113, 113)[0];
        Animation<TextureRegion> parado = new Animation<>(0.4f, quadros[3], quadros[4]);
        parado.setPlayMode(Animation.PlayMode.LOOP);

        cenario = new CenarioMenu(fundo, nuvens, chao, hamburger, parado);
    }

    private static Texture carregar(String arquivo) {
        Texture t = new Texture(Gdx.files.internal(arquivo));
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return t;
    }

    @Override
    public void dispose() {
        batch.dispose();
        forma.dispose();
        fontes.dispose();
        audio.dispose();
        fundo.dispose();
        nuvens.dispose();
        chao.dispose();
        hamburger.dispose();
        boneco.dispose();
    }
}
