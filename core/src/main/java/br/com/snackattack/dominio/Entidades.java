package br.com.snackattack.dominio;

import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.World;

public abstract class Entidades {
    // o chão do Mapa usa o filtro padrão do Box2D, por isso SOLO vale 0x0001
    public static final short CAT_SOLO = 0x0001;
    public static final short CAT_JOGADOR = 0x0002;
    public static final short CAT_INIMIGO = 0x0004;

    protected Body corpo;
    protected float vidaMaxima;
    protected float vida;
    protected float dano;
    private World mundo;

    private float interInv = 0f; // invencivel
    protected float durInv = 1f; //tempo até acabar (o Inimigos muda esse valor)

    protected Entidades(World mundo, float x, float y, float vidaMaxima, float dano){
        this.vidaMaxima = vidaMaxima;
        this.vida = vidaMaxima; // antes era "this.vida = vida", então todo mundo começava com 0
        this.dano = dano;
        this.mundo = mundo;

        BodyDef confCorporal = new BodyDef();
        confCorporal.type = BodyDef.BodyType.DynamicBody;
        confCorporal.position.set(x, y);
        confCorporal.fixedRotation = true;

        corpo = mundo.createBody(confCorporal);
    }

    public void receberDano(float quantidade){
        if(interInv <= 0f){
            vida = Math.max(0f, vida - quantidade);
            interInv = durInv;
        }
    }
    public void curar (float quantidade){
        vida = Math.min(vidaMaxima, vida + quantidade);
    }
    protected  void atualizar(float delta){
        if(interInv > 0f) interInv -= delta;
    }
    public boolean estaVivo() {
        return vida > 0f;
    }

    public boolean estaInvencivel() {
        return interInv > 0f;
    }

    protected void iniciarInvencibilidade() {
        interInv = durInv;
    }

    // só chamar fora do mundo.step() (nunca dentro do ContactListener)
    public void destruirCorpo() {
        if (corpo != null) {
            corpo.getWorld().destroyBody(corpo);
            corpo = null;
        }
    }

    public float getVidaMaxima() {
        return vidaMaxima;
    }

    public float getVida() {
        return vida;
    }

    public float getDano() {
        return dano;
    }

    public float getX() {
        return corpo.getPosition().x;
    }

    public void setX(float x) {
        corpo.setTransform(x, corpo.getPosition().y, corpo.getAngle());
    }

    public float getY() {
        return corpo.getPosition().y;
    }
    public void setY(float y) {
        corpo.setTransform(corpo.getPosition().x, y, corpo.getAngle());
    }
}
