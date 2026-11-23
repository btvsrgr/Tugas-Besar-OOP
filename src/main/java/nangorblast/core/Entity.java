package nangorblast.core;

//Induk semua objek permainan yang menempati posisi pada map
public abstract class Entity implements Renderable {
    protected Position position;
    protected boolean active;

    public Entity(Position position) {
        this.position = position;
        this.active = true;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position p) {
        this.position = p;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }

    @Override
    public abstract char getSymbol();
}
