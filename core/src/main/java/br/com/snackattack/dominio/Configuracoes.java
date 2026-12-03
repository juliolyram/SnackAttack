package br.com.snackattack.dominio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

/**
 * Configurações do jogo guardadas com Preferences do libGDX.
 * Aqui fica a tela cheia; volume e mudo ficam no GerenciadorAudio.
 */
public class Configuracoes {
    private static final String CHAVE_TELA_CHEIA = "telaCheia";
    private static final int LARGURA_JANELA_PADRAO = 1280;
    private static final int ALTURA_JANELA_PADRAO = 720;

    private final Preferences prefs;
    private int larguraJanela = LARGURA_JANELA_PADRAO;
    private int alturaJanela = ALTURA_JANELA_PADRAO;

    /** Recebe o mesmo Preferences do áudio: duas instâncias do mesmo arquivo se sobrescreveriam. */
    public Configuracoes(Preferences prefs) {
        this.prefs = prefs;
    }

    public boolean suportaTelaCheia() {
        return Gdx.graphics.supportsDisplayModeChange();
    }

    public boolean telaCheia() {
        return Gdx.graphics.isFullscreen();
    }

    public void alternarTelaCheia() {
        definirTelaCheia(!telaCheia());
    }

    public void definirTelaCheia(boolean ativar) {
        if (!suportaTelaCheia() || ativar == telaCheia()) {
            return;
        }
        boolean aplicou;
        if (ativar) {
            larguraJanela = Gdx.graphics.getWidth();
            alturaJanela = Gdx.graphics.getHeight();
            aplicou = Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
        } else {
            aplicou = Gdx.graphics.setWindowedMode(larguraJanela, alturaJanela);
        }
        if (aplicou) {
            prefs.putBoolean(CHAVE_TELA_CHEIA, ativar);
            prefs.flush();
        }
    }

    /** Aplica ao iniciar o que foi salvo na última execução. */
    public void aplicarSalvas() {
        if (prefs.getBoolean(CHAVE_TELA_CHEIA, false)) {
            definirTelaCheia(true);
        }
    }
}
