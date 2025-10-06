/**
 * Ce logiciel est distribué à des fins éducatives.
 *
 * Il est fourni "tel quel", sans garantie d'aucune sorte, explicite
 * ou implicite, notamment sans garantie de qualité marchande, d'adéquation
 * à un usage particulier et d'absence de contrefaçon.
 * En aucun cas, les auteurs ou titulaires du droit d'auteur ne seront
 * responsables de tout dommage, réclamation ou autre responsabilité, que ce
 * soit dans le cadre d'un contrat, d'un délit ou autre, en provenance de,
 * consécutif à ou en relation avec le logiciel ou son utilisation, ou avec
 * d'autres éléments du logiciel.
 *
 * (c) 2022-2025 Romain Wallon - Université d'Artois.
 * Tous droits réservés.
 */

package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.IAnimated;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import fr.univartois.butinfo.r304.pacman.model.map.Cell;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;

/**
 * La classe {@link AbstractAnimated} fournit une implémentation de base
 * pour tous les objets animés dans le jeu.
 *
 * @author Romain Wallon
 * @version 0.1.0
 */
public abstract class AbstractAnimated implements IAnimated {

    private static final int MARGIN = 5;

    protected final PacmanGame game;
    protected final DoubleProperty xPosition;
    protected final DoubleProperty yPosition;
    protected double horizontalSpeed;
    protected double verticalSpeed;
    protected final BooleanProperty destroyed;
    protected final ObjectProperty<Sprite> sprite;
    protected final ObjectProperty<Image> image;

    protected AbstractAnimated(PacmanGame game, double xPosition,
                               double yPosition, Sprite sprite) {
        this.game = game;
        this.xPosition = new SimpleDoubleProperty(xPosition);
        this.yPosition = new SimpleDoubleProperty(yPosition);
        this.destroyed = new SimpleBooleanProperty(false);
        this.sprite = new SimpleObjectProperty<>(sprite);
        this.image = new SimpleObjectProperty<>();
        this.image.bind(this.sprite.get().imageProperty());
    }

    @Override
    public int getWidth() {
        return sprite.get().getWidth();
    }

    @Override
    public int getHeight() {
        return sprite.get().getHeight();
    }

    @Override
    public void setX(double xPosition) {
        this.xPosition.set(xPosition);
    }

    @Override
    public int getX() {
        return xPosition.intValue();
    }

    @Override
    public DoubleProperty xProperty() {
        return xPosition;
    }

    @Override
    public void setY(double yPosition) {
        this.yPosition.set(yPosition);
    }

    @Override
    public int getY() {
        return yPosition.intValue();
    }

    @Override
    public DoubleProperty yProperty() {
        return yPosition;
    }

    @Override
    public void setHorizontalSpeed(double speed) {
        this.horizontalSpeed = speed;
    }

    @Override
    public double getHorizontalSpeed() {
        return horizontalSpeed;
    }

    @Override
    public void setVerticalSpeed(double speed) {
        this.verticalSpeed = speed;
    }

    @Override
    public double getVerticalSpeed() {
        return verticalSpeed;
    }

    @Override
    public void setSprite(Sprite sprite) {
        this.sprite.set(sprite);
        this.image.unbind();
        this.image.bind(this.sprite.get().imageProperty());
    }

    @Override
    public Sprite getSprite() {
        return sprite.get();
    }

    @Override
    public ObjectProperty<Sprite> spriteProperty() {
        return sprite;
    }

    @Override
    public ObjectProperty<Image> imageProperty() {
        return image;
    }

    @Override
    public void setDestroyed(boolean destroyed) {
        this.destroyed.set(destroyed);
    }

    @Override
    public boolean isDestroyed() {
        return destroyed.get();
    }

    @Override
    public BooleanProperty destroyedProperty() {
        return destroyed;
    }

    @Override
    public void onCreation() {
        // Par défaut, ne fait rien
    }

    @Override
    public void onSpawn() {
        // Par défaut, ne fait rien
    }

    @Override
    public boolean onStep(long delta) {
        int spriteSize = game.getSpriteStore().getSpriteSize();

        double newX = xPosition.get() + (horizontalSpeed * delta) / 1000;
        double newY = yPosition.get() + (verticalSpeed * delta) / 1000;

        if (newX < 0 || newX + getWidth() > game.getWidth() ||
                newY < 0 || newY + getHeight() > game.getHeight() ||
                isOnWall((int)newX, (int)newY, spriteSize)) {
            return false;
        }

        xPosition.set(newX);
        yPosition.set(newY);
        return true;
    }

    private boolean isOnWall(int x, int y, int spriteSize) {
        Cell topLeft = game.getGameMap().getAt(y / spriteSize, x / spriteSize);
        if (topLeft.getWall() != null) return true;

        Cell bottomLeft = game.getGameMap().getAt((y + getHeight() - MARGIN) / spriteSize,
                x / spriteSize);
        if (bottomLeft.getWall() != null) return true;

        Cell topRight = game.getGameMap().getAt(y / spriteSize,
                (x + getWidth() - MARGIN) / spriteSize);
        if (topRight.getWall() != null) return true;

        Cell bottomRight = game.getGameMap().getAt((y + getHeight() - MARGIN) / spriteSize,
                (x + getWidth() - MARGIN) / spriteSize);
        if (bottomRight.getWall() != null) return true;

        return false;
    }

    @Override
    public boolean isCollidingWith(IAnimated other) {
        if (isDestroyed() || other.isDestroyed()) return false;

        Rectangle rect = new Rectangle(getX(), getY(), getWidth(), getHeight());
        return rect.intersects(other.getX(), other.getY(), other.getWidth(), other.getHeight());
    }

    @Override
    public void onDespawn() {
        // Par défaut, ne fait rien
    }

    @Override
    public void onDestruction() {
        setDestroyed(true);
        sprite.get().destroy();
    }

    @Override
    public IAnimated self() {
        return this;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (obj == this) return true;
        if (obj instanceof IAnimated other) return other.self() == self();
        return false;
    }

    @Override
    public void onCollisionWith(IAnimated other) {
        if (other instanceof PacMan) onCollisionWithPacMan((PacMan) other);
        else if (other instanceof Ghost) onCollisionWithGhost((Ghost) other);
        else if (other instanceof PacGum) onCollisionWithPacGum((PacGum) other);
    }

    @Override
    public void onCollisionWithPacMan(PacMan pacMan) { }

    @Override
    public void onCollisionWithGhost(Ghost ghost) { }

    @Override
    public void onCollisionWithPacGum(PacGum pacGum) { }

}
