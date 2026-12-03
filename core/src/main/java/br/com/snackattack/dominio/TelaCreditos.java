package br.com.snackattack.dominio;

import br.com.snackattack.Main;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;

/**
 * Tela de créditos. O conteúdo completo é carregado de assets/Créditos.txt.
 * Na tela, os endereços são resumidos ao domínio para evitar que os links
 * ocupem várias linhas e fiquem por trás do botão Voltar.
 */
public class TelaCreditos extends TelaBase {
    private static final float PAINEL_L = 940f;
    private static final float PAINEL_A = 550f;

    private final Botao voltar = new Botao("Voltar", 260f, 52f,
        Paleta.MARROM, Paleta.MARROM_BORDA, Icone.NENHUM, false, 8f);
    private final MenuVertical menu;
    private final GlyphLayout layout = new GlyphLayout();
    private final String creditos;

    public TelaCreditos(Main main, Recursos rec) {
        super(main, rec);
        menu = new MenuVertical(rec.audio);
        menu.adicionar(voltar);

        FileHandle arquivo = Gdx.files.internal("Créditos.txt");
        if (arquivo.exists()) {
            creditos = prepararTextoParaTela(arquivo.readString("UTF-8"));
        } else {
            creditos = "O arquivo assets/Créditos.txt não foi encontrado.";
        }
    }

    /**
     * Mantém os links completos no arquivo .txt, mas mostra somente o domínio
     * na interface. Assim os créditos continuam identificando a fonte sem
     * desperdiçar espaço com endereços muito compridos.
     */
    private String prepararTextoParaTela(String textoCompleto) {
        StringBuilder textoTela = new StringBuilder();
        String[] linhas = textoCompleto.split("\\r?\\n");

        for (String linha : linhas) {
            String atual = linha.trim();

            if (atual.isEmpty()) {
                if (textoTela.length() > 0
                    && textoTela.charAt(textoTela.length() - 1) != '\n') {
                    textoTela.append('\n');
                }
                continue;
            }

            if (atual.startsWith("https://") || atual.startsWith("http://")) {
                String dominio = atual.replaceFirst("(?i)^https?://", "")
                    .replaceFirst("^www\\.", "");
                int fimDominio = dominio.indexOf('/');
                if (fimDominio >= 0) {
                    dominio = dominio.substring(0, fimDominio);
                }
                textoTela.append("Fonte: ").append(dominio).append('\n');
            } else {
                textoTela.append(atual).append('\n');
            }
        }

        return textoTela.toString().trim();
    }

    @Override
    public void show() {
        super.show();
        menu.reiniciar();
    }

    private float cx() { return vp.getWorldWidth() / 2f; }
    private float cy() { return vp.getWorldHeight() / 2f; }

    @Override
    protected boolean atualizar(float delta) {
        float topoPainel = cy() + PAINEL_A / 2f;

        // O botão fica inteiramente dentro do painel, separado do texto.
        voltar.posicionar(cx(), topoPainel - PAINEL_A + 74f);

        int acionado = menu.atualizar(delta, vp);
        if (acionado >= 0 || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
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
        layout.setText(titulo, "Créditos");
        titulo.draw(batch, "Créditos", cx() - layout.width / 2f, topoPainel - 28f);

        desenharListaDeCreditos(batch, topoPainel);
        menu.desenharTextos(batch, rec.fontes);
    }

    /** Desenha o texto dentro da área livre, reduzindo a escala se necessário. */
    private void desenharListaDeCreditos(SpriteBatch batch, float topoPainel) {
        BitmapFont fonte = rec.fontes.texto;
        fonte.setColor(Paleta.CREME_SUAVE);

        float larguraTexto = PAINEL_L - 110f;
        float yTopoTexto = topoPainel - 105f;
        float limiteInferior = voltar.y + voltar.h + 18f;
        float alturaDisponivel = Math.max(1f, yTopoTexto - limiteInferior);
        float xTexto = cx() - larguraTexto / 2f;

        float escalaOriginalX = fonte.getData().scaleX;
        float escalaOriginalY = fonte.getData().scaleY;
        float fator = 0.88f;

        // A fonte se adapta ao tamanho do conteúdo sem invadir a área do botão.
        while (true) {
            fonte.getData().setScale(escalaOriginalX * fator, escalaOriginalY * fator);
            layout.setText(fonte, creditos, Paleta.CREME_SUAVE,
                larguraTexto, Align.left, true);

            if (layout.height <= alturaDisponivel || fator <= 0.64f) {
                break;
            }
            fator -= 0.04f;
        }

        fonte.draw(batch, creditos, xTexto, yTopoTexto,
            larguraTexto, Align.left, true);

        // Não deixa a escala alterada afetar os outros textos da interface.
        fonte.getData().setScale(escalaOriginalX, escalaOriginalY);
    }
}
