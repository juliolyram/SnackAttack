package br.com.snackattack.dominio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;

import java.util.EnumMap;

/**
 * Ponto único de controle de áudio. Todos os efeitos passam por aqui, então volume e "mudo"
 * valem para o jogo inteiro. As escolhas do jogador são salvas em Preferences.
 */
public class GerenciadorAudio implements Disposable {
    public static final String PASTA = "audio/";
    private static final String[] EXTENSOES = {".ogg", ".wav", ".mp3"};
    private static final String CHAVE_VOLUME = "volume";
    private static final String CHAVE_MUDO = "mudo";

    private final Preferences prefs;
    private final EnumMap<Efeito, Sound> sons = new EnumMap<>(Efeito.class);
    private float volume;
    private boolean mudo;

    public GerenciadorAudio(Preferences prefs) {
        this.prefs = prefs;
        this.volume = MathUtils.clamp(prefs.getFloat(CHAVE_VOLUME, 0.7f), 0f, 1f);
        this.mudo = prefs.getBoolean(CHAVE_MUDO, false);
        carregar();
    }

    private void carregar() {
        for (Efeito efeito : Efeito.values()) {
            for (String extensao : EXTENSOES) {
                FileHandle arquivo = Gdx.files.internal(PASTA + efeito.arquivo + extensao);
                if (arquivo.exists()) {
                    sons.put(efeito, Gdx.audio.newSound(arquivo));
                    break;
                }
            }
        }
    }

    /** Quantos efeitos tiveram arquivo de áudio encontrado. */
    public int efeitosCarregados() {
        return sons.size();
    }

    public void tocar(Efeito efeito) {
        if (mudo || volume <= 0f) {
            return;
        }
        Sound som = sons.get(efeito);
        if (som != null) {
            som.play(volume * efeito.ganho);
        }
    }

    public float volume() {
        return volume;
    }

    public boolean mudo() {
        return mudo;
    }

    /** Ajusta o volume (0 a 1). Aumentar o volume tira o som do modo mudo. */
    public void definirVolume(float novo) {
        volume = MathUtils.clamp(novo, 0f, 1f);
        if (volume > 0f) {
            mudo = false;
        }
    }

    public void alternarMudo() {
        mudo = !mudo;
        if (!mudo && volume <= 0f) {
            volume = 0.5f;
        }
    }

    /** Grava as escolhas. Chamado ao soltar o controle, não a cada quadro. */
    public void salvar() {
        prefs.putFloat(CHAVE_VOLUME, volume);
        prefs.putBoolean(CHAVE_MUDO, mudo);
        prefs.flush();
    }

    @Override
    public void dispose() {
        salvar();
        for (Sound som : sons.values()) {
            som.dispose();
        }
        sons.clear();
    }
}
