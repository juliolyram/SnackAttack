package br.com.snackattack;

import br.com.snackattack.dominio.Recursos;
import br.com.snackattack.dominio.TelaConfiguracoes;
import br.com.snackattack.dominio.TelaCreditos;
import br.com.snackattack.dominio.TelaJogo;
import br.com.snackattack.dominio.TelaMenu;
import com.badlogic.gdx.Game;

/**
 * Ponto de entrada. Cria os recursos compartilhados (incluindo o áudio) e controla qual tela
 * está ativa. A partida (TelaJogo) só existe enquanto houver uma partida em andamento.
 */
public class Main extends Game {
    private Recursos recursos;
    private TelaMenu menu;
    private TelaConfiguracoes configuracoes;
    private TelaCreditos creditos;
    private TelaJogo jogo;

    @Override
    public void create() {
        recursos = new Recursos();
        recursos.config.aplicarSalvas();

        menu = new TelaMenu(this, recursos);
        configuracoes = new TelaConfiguracoes(this, recursos);
        creditos = new TelaCreditos(this, recursos);

        setScreen(menu);
    }

    /** Começa uma partida nova (descarta a anterior, se houver). */
    public void novoJogo() {
        TelaJogo anterior = jogo;
        jogo = new TelaJogo(this, recursos);
        setScreen(jogo);
        if (anterior != null) {
            anterior.dispose();
        }
    }

    /** Abre o menu inicial e encerra a partida em andamento, se houver. */
    public void mostrarMenu() {
        TelaJogo anterior = jogo;
        jogo = null;
        setScreen(menu);
        if (anterior != null) {
            anterior.dispose();
        }
    }

    public void mostrarConfiguracoes() {
        setScreen(configuracoes);
    }

    /** Abre a tela de créditos, que carrega o conteúdo de assets/Créditos.txt. */
    public void mostrarCreditos() {
        setScreen(creditos);
    }

    @Override
    public void dispose() {
        super.dispose();
        if (jogo != null) jogo.dispose();
        if (menu != null) menu.dispose();
        if (configuracoes != null) configuracoes.dispose();
        if (creditos != null) creditos.dispose();
        if (recursos != null) recursos.dispose();
    }
}
