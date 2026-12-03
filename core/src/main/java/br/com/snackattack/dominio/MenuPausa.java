package br.com.snackattack.dominio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * Camada de pausa desenhada sobre a partida. Não é uma Screen: quem a controla é a TelaJogo,
 * então nunca existe mais de uma pausa e o estado do jogo fica intacto por baixo.
 * <p>
 * Os botões lembram as camadas de um sanduíche: a face é de pão e o "lábio" de cada botão tem a
 * cor de um recheio (alface, tomate, queijo, carne). O marcador de seleção é o hambúrguer do jogo.
 */
public class MenuPausa {
    public enum Acao {
        NENHUMA, CONTINUAR, MENU
    }

    private static final float PAINEL_L = 480f;
    private static final float PAINEL_A = 330f;
    private static final float ESPACO = 14f;

    private final Recursos rec;
    private final MenuVertical menu;
    private final GlyphLayout layout = new GlyphLayout();
    private float tempo = 0f;

    public MenuPausa(Recursos rec) {
        this.rec = rec;
        this.menu = new MenuVertical(rec.audio);
        menu.adicionar(botao("Continuar", Paleta.ALFACE, Icone.JOGAR));
        menu.adicionar(new ControleSom(rec.audio, 380f, 54f, Paleta.PAO, Paleta.QUEIJO));
        menu.adicionar(botao("Voltar à tela inicial", Paleta.CARNE, Icone.MENU));
    }

    private static Botao botao(String texto, com.badlogic.gdx.graphics.Color recheio, Icone icone) {
        return new Botao(texto, 380f, 54f, Paleta.PAO, recheio, icone, false, 10f);
    }

    /** Chamar sempre que a pausa for aberta (ou reaberta): zera seleção e estados de clique. */
    public void abrir() {
        menu.reiniciar();
        tempo = 0f;
    }

    private float topo(Viewport ui) {
        return ui.getWorldHeight() / 2f + PAINEL_A / 2f;
    }

    private void organizar(Viewport ui) {
        menu.organizar(ui.getWorldWidth() / 2f, topo(ui) - 80f, ESPACO);
    }

    public Acao atualizar(float delta, Viewport ui) {
        tempo += delta;
        organizar(ui);
        switch (menu.atualizar(delta, ui)) {
            case 0: return Acao.CONTINUAR;
            case 2: return Acao.MENU;
            default: return Acao.NENHUMA;
        }
    }

    public void desenhar(Viewport ui) {
        ui.apply(true);
        SpriteBatch batch = rec.batch;
        ShapeRenderer forma = rec.forma;
        forma.setProjectionMatrix(ui.getCamera().combined);
        batch.setProjectionMatrix(ui.getCamera().combined);
        organizar(ui);

        float largura = ui.getWorldWidth();
        float altura = ui.getWorldHeight();
        float cx = largura / 2f;
        float cy = altura / 2f;
        float topo = topo(ui);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        forma.begin(ShapeRenderer.ShapeType.Filled);
        // escurece a partida que ficou parada
        forma.setColor(0.05f, 0.03f, 0.02f, 0.58f);
        forma.rect(0f, 0f, largura, altura);

        Desenho.painel(forma, cx, cy, PAINEL_L, PAINEL_A);

        // plaquinha do título, cor de pão, com sementes de gergelim
        float pl = 280f;
        float pa = 76f;
        forma.setColor(Paleta.CONTORNO);
        Desenho.arredondado(forma, cx - pl / 2f - 4f, topo - pa / 2f - 4f, pl + 8f, pa + 8f, 34f);
        forma.setColor(Paleta.PAO);
        Desenho.arredondado(forma, cx - pl / 2f, topo - pa / 2f, pl, pa, 30f);
        forma.setColor(1f, 0.85f, 0.6f, 0.35f);
        Desenho.arredondado(forma, cx - pl / 2f + 8f, topo + 2f, pl - 16f, pa / 2f - 8f, 20f);
        forma.setColor(Paleta.CREME);
        float[][] sementes = {{-112f, 14f}, {-96f, -12f}, {-124f, -10f}, {112f, 14f}, {96f, -12f}, {124f, -10f}};
        for (float[] s : sementes) {
            forma.circle(cx + s[0], topo + s[1], 3.5f, 10);
        }

        menu.desenharFormas(forma, tempo);
        forma.end();

        batch.begin();
        BitmapFont titulo = rec.fontes.tituloPainel;
        titulo.setColor(Paleta.CREME);
        layout.setText(titulo, "Pausa");
        titulo.draw(batch, "Pausa", cx - layout.width / 2f, topo + titulo.getCapHeight() / 2f);

        menu.desenharTextos(batch, rec.fontes);

        // hambúrguer ao lado do botão selecionado
        Botao sel = menu.selecionado();
        float balanco = MathUtils.sin(tempo * 6f) * 3f;
        batch.setColor(1f, 1f, 1f, 1f);
        batch.draw(rec.hamburger, sel.x - 46f + balanco, sel.y + sel.h / 2f - 20f, 40f, 40f);
        batch.end();
    }
}
