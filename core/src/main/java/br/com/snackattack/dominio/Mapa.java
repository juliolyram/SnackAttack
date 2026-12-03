package br.com.snackattack.dominio;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.physics.box2d.*;

public class Mapa {
    private TiledMap mapa;
    private OrthogonalTiledMapRenderer renderer;
    public final int largura, altura; // em tiles
    private final TiledMapTileLayer camadaChao;

    public Mapa(World mundo) {
        mapa = new TmxMapLoader().load("mapa.tmx");
        renderer = new OrthogonalTiledMapRenderer(mapa, 1 / 16f);
        TiledMapTileLayer camada = (TiledMapTileLayer) mapa.getLayers().get("chao");
        camadaChao = camada;
        largura = camada.getWidth();
        altura = camada.getHeight();

        TiledMapTileLayer rampaSubindo =
            (TiledMapTileLayer) mapa.getLayers().get("Rampa-Subindo");
        TiledMapTileLayer rampaDescendo =
            (TiledMapTileLayer) mapa.getLayers().get("Rampa-Descendo");

        criarColisao(mundo, camada, rampaSubindo, rampaDescendo);
    }

// construção com a ajuda de IA
    private void criarColisao(World mundo, TiledMapTileLayer chao,
                              TiledMapTileLayer rampaSubindo,
                              TiledMapTileLayer rampaDescendo) {
        BodyDef conf = new BodyDef();
        conf.type = BodyDef.BodyType.StaticBody;
        Body corpo = mundo.createBody(conf);

        PolygonShape forma = new PolygonShape();
        criarColisaoCamada(corpo, forma, chao, "");
        criarColisaoCamada(corpo, forma, rampaSubindo, "subindo");
        criarColisaoCamada(corpo, forma, rampaDescendo, "descendo");
        forma.dispose();
    }

    private void criarColisaoCamada(Body corpo, PolygonShape forma,
                                    TiledMapTileLayer camada, String inclinacao) {
        if (camada == null) return;

        for (int x = 0; x < camada.getWidth(); x++) {
            for (int y = 0; y < camada.getHeight(); y++) {
                if (camada.getCell(x, y) == null) continue;

                if ("subindo".equals(inclinacao)) {
                    forma.set(new float[] {
                        x, y,
                        x + 1, y,
                        x + 1, y + 1
                    });
                } else if ("descendo".equals(inclinacao)) {
                    forma.set(new float[] {
                        x, y,
                        x + 1, y,
                        x, y + 1
                    });
                } else {
                    forma.setAsBox(0.5f, 0.5f,
                        new com.badlogic.gdx.math.Vector2(x + 0.5f, y + 0.5f), 0f);
                }

                Fixture fixture = corpo.createFixture(forma, 0f);
                fixture.setUserData("solo");
            }
        }
    }

    /** Há um bloco sólido (o mesmo que gera colisão) no tile (tx, ty)? Fora do mapa não há. */
    public boolean temSolo(int tx, int ty) {
        if (tx < 0 || tx >= largura || ty < 0 || ty >= altura) {
            return false;
        }
        return camadaChao.getCell(tx, ty) != null;
    }

    /**
     * Um ponto é "seguro" para reaparecer quando há chão sólido sob os pés e também 0,6 tile
     * para cada lado, ou seja, longe da borda de um vão. Um degrau mais alto ao lado conta como
     * chão. (x, y) é o centro do corpo do jogador, cujos pés ficam 0,5 abaixo.
     */
    public boolean ehPontoSeguro(float x, float y) {
        int linhaDoChao = (int) Math.floor(y - 0.6f);
        float[] lados = {-0.6f, 0f, 0.6f};
        for (float dx : lados) {
            int coluna = (int) Math.floor(x + dx);
            if (!temSolo(coluna, linhaDoChao) && !temSolo(coluna, linhaDoChao + 1)) {
                return false;
            }
        }
        return temSolo((int) Math.floor(x), linhaDoChao);
    }

    public void render(OrthographicCamera camera) {
        renderer.setView(camera);
        renderer.render();
    }

    public void dispose() {
        mapa.dispose();
        renderer.dispose();
    }
}
