package br.com.snackattack.dominio;

import br.com.snackattack.Main;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

/** Tela inicial: título, "Novo jogo" em destaque e as demais opções logo abaixo. */
public class TelaMenu extends TelaBase {
    private static final int NOVO_JOGO = 0;
    private static final int CONFIGURACOES = 1;
    private static final int CREDITOS = 2;
    private static final int SAIR = 3;

    private final MenuVertical menu;
    private final GlyphLayout camada1 = new GlyphLayout();
    private final GlyphLayout camada2 = new GlyphLayout();

    public TelaMenu(Main main, Recursos rec) {
        super(main, rec);
        menu = new MenuVertical(rec.audio);
        comPersonagens = true;
        menu.adicionar(new Botao("Novo jogo", 360f, 72f, Paleta.OURO, Paleta.OURO_BORDA,
            Icone.NENHUM, true, 9f));
        menu.adicionar(secundario("Configurações"));
        menu.adicionar(secundario("Créditos"));
        menu.adicionar(secundario("Sair"));
    }

    private static Botao secundario(String texto) {
        return new Botao(texto, 300f, 52f, Paleta.MARROM, Paleta.MARROM_BORDA, Icone.NENHUM, false, 8f);
    }

    @Override
    public void show() {
        super.show();
        menu.reiniciar();
    }

    private void organizar() {
        menu.organizar(vp.getWorldWidth() / 2f, vp.getWorldHeight() - 215f, 16f);
    }

    @Override
    protected boolean atualizar(float delta) {
        organizar();
        switch (menu.atualizar(delta, vp)) {
            case NOVO_JOGO:
                rec.audio.tocar(Efeito.INICIAR);
                main.novoJogo();
                return false;
            case CONFIGURACOES:
                rec.audio.tocar(Efeito.CLIQUE);
                main.mostrarConfiguracoes();
                return false;
            case CREDITOS:
                rec.audio.tocar(Efeito.CLIQUE);
                main.mostrarCreditos();
                return false;
            case SAIR:
                Gdx.app.exit();
                return false;
            default:
                return true;
        }
    }

    @Override
    protected void formas(ShapeRenderer forma) {
        menu.desenharFormas(forma, tempo);
    }

    @Override
    protected void textos(SpriteBatch batch) {
        float cx = vp.getWorldWidth() / 2f;
        float topo = vp.getWorldHeight() - 72f + MathUtils.sin(tempo * 2f) * 4f;

        // "Snack" em creme e "Attack" em dourado, com o mesmo contorno escuro
        BitmapFont titulo = rec.fontes.titulo;
        camada1.setText(titulo, "Snack");
        camada2.setText(titulo, "Attack");
        float x = cx - (camada1.width + camada2.width) / 2f;
        titulo.setColor(Paleta.CREME);
        titulo.draw(batch, "Snack", x, topo);
        titulo.setColor(Paleta.OURO);
        titulo.draw(batch, "Attack", x + camada1.width, topo);

        menu.desenharTextos(batch, rec.fontes);
    }
}
