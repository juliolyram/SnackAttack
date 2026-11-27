package br.com.snackattack.dominio;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

public class Mapa {
    private TiledMap mapa;
    private OrthogonalTiledMapRenderer renderer;
    public final int largura, altura; // em tiles

    public Mapa(World mundo) {
        mapa = new TmxMapLoader().load("mapa.tmx");
        renderer = new OrthogonalTiledMapRenderer(mapa, 1 / 16f);
        TiledMapTileLayer chao = (TiledMapTileLayer) mapa.getLayers().get("chao");
        TiledMapTileLayer RampaSubindo = (TiledMapTileLayer) mapa.getLayers().get("Rampa-Subindo");
        TiledMapTileLayer RampaDescendo = (TiledMapTileLayer) mapa.getLayers().get("Rampa-Descendo");
        largura = chao.getWidth();
        altura = chao.getHeight();

        criarColisao(mundo, chao, RampaSubindo, RampaDescendo);
    }

    // construção com a ajuda de IA
    private void criarColisao(World mundo, TiledMapTileLayer ...camadas) {
        BodyDef conf = new BodyDef();
        conf.type = BodyDef.BodyType.StaticBody;
        Body corpo = mundo.createBody(conf);

        FixtureDef def =  new FixtureDef();;

        PolygonShape forma = new PolygonShape();
        for (TiledMapTileLayer camada : camadas) {
            String tipo = camada.getProperties().get("inclinacao", "", String.class);
            for (int x = 0; x < camada.getWidth(); x++) {
                for (int y = 0; y < camada.getHeight(); y++) {
                    // incompleto, serve para transformar em rampas
                    TiledMapTileLayer.Cell celula = camada.getCell(x, y);
                    if (celula == null) {
                        continue;
                    }

                    
                    
                    System.out.println(tipo);
                    
                    switch (tipo) {
                        case "subindo":
                            forma.set(new float[] {
                                    x, y, // canto inferior esquerdo
                                    x + 1, y, // canto inferior direito
                                    x + 1, y + 1 // canto superior direito
                            });
                            def.shape = forma;
                            def.friction = 0.8f;

                            break;

                        case "descendo":
                            forma.set(new float[] {
                                    x, y, // canto inferior esquerdo
                                    x + 1, y, // canto inferior direito
                                    x, y + 1 // canto superior esquerdo
                            });
                            
                            def.shape = forma;
                            def.friction = 0.8f;
                            

                            break;

                        default:
                            forma.setAsBox(0.5f, 0.5f, new Vector2(x + 0.5f, y + 0.5f), 0);
                            
                            def.shape = forma;

                            break;
                    }
                    Fixture coliso = corpo.createFixture(def);
                    coliso.setUserData("solo");

                }
            }

            
        }
        forma.dispose();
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
