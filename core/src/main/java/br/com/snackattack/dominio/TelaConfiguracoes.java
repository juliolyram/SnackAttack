package br.com.snackattack.dominio;

import br.com.snackattack.Main;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;

/**
 * Configurações: volume e liga/desliga do som (valem para todos os efeitos) e tela cheia.
 * As escolhas são salvas e reaplicadas na próxima vez que o jogo abrir.
 */
public class TelaConfiguracoes extends TelaBase {
    private static final float PAINEL_L = 760f;
    private static final float PAINEL_A = 480f;

    private final MenuVertical menu;
    private final GlyphLayout layout = new GlyphLayout();
    private final boolean temTelaCheia;
    private final ControleSom controleSom;
    private final Botao botaoTela;
    private final Botao botaoVoltar;

    public TelaConfiguracoes(Main main, Recursos rec) {
        super(main, rec);
        menu = new MenuVertical(rec.audio);
        temTelaCheia = rec.config.suportaTelaCheia();
        controleSom = new ControleSom(rec.audio, 480f, 54f, Paleta.MARROM, Paleta.MARROM_BORDA);
        botaoTela = new Botao("Tela cheia", 480f, 54f, Paleta.MARROM, Paleta.MARROM_BORDA,
            Icone.NENHUM, false, 10f);
        botaoVoltar = new Botao("Voltar", 260f, 52f, Paleta.MARROM, Paleta.MARROM_BORDA,
            Icone.NENHUM, false, 8f);
        menu.adicionar(controleSom);
        if (temTelaCheia) {
            menu.adicionar(botaoTela);
        }
        menu.adicionar(botaoVoltar);
    }

    @Override
    public void show() {
        super.show();
        menu.reiniciar();
    }

    private float cx() {
        return vp.getWorldWidth() / 2f;
    }

    private float cy() {
        return vp.getWorldHeight() / 2f;
    }

    @Override
    public void hide() {
        rec.audio.salvar();
    }

    @Override
    protected boolean atualizar(float delta) {
        float topoPainel = cy() + PAINEL_A / 2f;
        controleSom.posicionar(cx(), topoPainel - 110f);
        if (temTelaCheia) {
            botaoTela.posicionar(cx(), topoPainel - 192f);
            botaoTela.texto = "Tela cheia: " + (rec.config.telaCheia() ? "ativada" : "desativada");
        }
        botaoVoltar.posicionar(cx(), topoPainel - 398f);

        int acionado = menu.atualizar(delta, vp);
        if (acionado >= 0 && menu.get(acionado) == botaoTela) {
            rec.audio.tocar(Efeito.CLIQUE);
            rec.config.alternarTelaCheia();
        } else if (acionado >= 0 && menu.get(acionado) == botaoVoltar
            || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            rec.audio.tocar(Efeito.CLIQUE);
            main.mostrarMenu();
            return false;
        }
        return true;
    }

    @Override
    protected void formas(ShapeRenderer forma) {
        Desenho.painel(forma, cx(), cy(), PAINEL_L, PAINEL_A);
        menu.desenharFormas(forma, tempo);
    }

    @Override
    protected void textos(SpriteBatch batch) {
        float topoPainel = cy() + PAINEL_A / 2f;
        BitmapFont titulo = rec.fontes.tituloPainel;
        titulo.setColor(Paleta.CREME);
        layout.setText(titulo, "Configurações");
        titulo.draw(batch, "Configurações", cx() - layout.width / 2f, topoPainel - 28f);

        // Se nenhum arquivo de som foi adicionado, o jogador precisa saber por que não ouve nada.
        if (rec.audio.efeitosCarregados() == 0) {
            BitmapFont texto = rec.fontes.texto;
            texto.setColor(Paleta.CREME_SUAVE);
            texto.draw(batch, "Nenhum arquivo de som foi encontrado em assets/audio. "
                    + "O volume fica salvo e passa a valer assim que os efeitos forem adicionados.",
                cx() - 300f, topoPainel - 280f, 600f, Align.center, true);
        }

        menu.desenharTextos(batch, rec.fontes);
    }
}
