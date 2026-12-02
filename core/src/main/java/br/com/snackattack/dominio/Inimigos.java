package br.com.snackattack.dominio;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

public class Inimigos extends Entidades {

    private static final float VELOCIDADE = 1.5f;

    private TextureRegion sprite; // a textura é do Mundo (compartilhada), então não é dispose aqui

    private float areaEsquerda, areaDireita; // limites d
    private int direcao = 1;
    private int contatosJogador = 0;
    private float tempoEstado = 0f;

    // x, y = onde nasce / areaEsquerda e areaDireita = até onde ele anda
    public Inimigos(World mundo, float x, float y, float areaEsquerda, float areaDireita, Texture textura) {
        // vida 20 e o jogador dá 10 de dano, então aguenta só 2 pulos
        super(mundo, x, y, 20f, 15f);

        this.areaEsquerda = areaEsquerda;
        this.areaDireita = areaDireita;
        sprite = new TextureRegion(textura);
        durInv = 0.3f;
        corpo.setUserData(this);
        criarForma();
    }

    private void criarForma() {
        FixtureDef conf = new FixtureDef();
        conf.density = 1f;
        conf.friction = 0f;
        conf.restitution = 0f;

        PolygonShape formaCorpo = new PolygonShape();
        formaCorpo.setAsBox(0.30f, 0.25f, new Vector2(0, -0.10f), 0);
        conf.shape = formaCorpo;
        conf.filter.categoryBits = CAT_INIMIGO;
        conf.filter.maskBits = CAT_SOLO;

        Fixture fixtureCorpo = corpo.createFixture(conf);
        fixtureCorpo.setUserData("inimigo_corpo");

        formaCorpo.dispose();

        conf.isSensor = true;
        conf.filter.maskBits = CAT_JOGADOR;

        PolygonShape formaCabeca = new PolygonShape();
        formaCabeca.setAsBox(0.25f, 0.16f, new Vector2(0, 0.31f), 0);
        conf.shape = formaCabeca;
        Fixture fixtureCabeca = corpo.createFixture(conf);
        fixtureCabeca.setUserData("inimigo_cabeca");

        formaCabeca.dispose();

        PolygonShape formaDano = new PolygonShape();
        formaDano.setAsBox(0.30f, 0.25f, new Vector2(0, -0.10f), 0);
        conf.shape = formaDano;
        Fixture fixtureDano = corpo.createFixture(conf);
        fixtureDano.setUserData("inimigo_dano");

        formaDano.dispose();
    }

    public void mover(float delta) {
        atualizar(delta);
        tempoEstado += delta;
        // chegou no limite da área
        if (getX() <= areaEsquerda) {
            direcao = 1;
        } else if (getX() >= areaDireita) {
            direcao = -1;
        }
        corpo.setLinearVelocity(direcao * VELOCIDADE, corpo.getLinearVelocity().y);
    }

    public void render(SpriteBatch batch) {
        // pisca enquanto está invencível
        if (estaInvencivel() && ((int) (tempoEstado * 20f)) % 2 == 0) {
            return;
        }

        batch.draw(
            sprite,
            getX() - 0.5f,
            getY() - 0.5f,
            1f,
            1f
        );
    }

    public void adicionarContatoJogador() {
        contatosJogador++;
    }

    public void removerContatoJogador() {
        contatosJogador = Math.max(0, contatosJogador - 1);
    }

    public boolean estaTocandoJogador() {
        return contatosJogador > 0;
    }
}
