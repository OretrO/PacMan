package fr.univartois.butinfo.r304.pacman.model.animated;

import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.Sprite;

/**
 * Sous-classe de PacMan ajoutant un State pattern pour gérer vulnérabilité / invulnérabilité
 * sans modifier la classe PacMan d'origine.
 */
public class PacManWithState extends PacMan {

    private PacManState state;
    private long invulnerabilityTimeLeft = 0;
    private double speedMultiplier = 1.0;
    private double lastAppliedMultiplier = 1.0;
    private final Sprite originalSprite;
    private Sprite invulnerableSprite = null;

    public PacManWithState(PacmanGame game, double xPosition, double yPosition, Sprite sprite) {
        super(game, xPosition, yPosition, sprite);
        this.originalSprite = sprite;
        this.state = new VulnerableState();
        this.state.onEnter(this);

        // essayer de charger un sprite invulnérable (silencieusement)
        try {
            this.invulnerableSprite = game.getSpriteStore().getSprite("pacman/invulnerable");
        } catch (Exception ignored) {
            this.invulnerableSprite = null;
        }
    }

    public void setState(PacManState newState) {
        if (this.state != null) {
            this.state.onExit(this);
        }
        this.state = newState;
        if (this.state != null) {
            this.state.onEnter(this);
        }
    }

    public PacManState getState() { return state; }

    public void setInvulnerabilityTimeLeft(long t) { this.invulnerabilityTimeLeft = t; }
    public long getInvulnerabilityTimeLeft() { return this.invulnerabilityTimeLeft; }

    public void setSpeedMultiplier(double m) {
        this.speedMultiplier = m;
    }

    public double getSpeedMultiplier() { return this.speedMultiplier; }

    public void applyInvulnerableAppearance() {
        if (invulnerableSprite != null) {
            setSprite(invulnerableSprite);
        }
    }

    public void restoreAppearance() {
        if (originalSprite != null) {
            setSprite(originalSprite);
        }
    }

    @Override
    public void onCollisionWithGhost(Ghost ghost) {
        if (state != null) state.onCollisionWithGhost(this, ghost);
        else super.onCollisionWithGhost(ghost);
    }

    @Override
    public void onCollisionWithPacGum(PacGum pacGum) {
        if (state != null) state.onCollisionWithPacGum(this, pacGum);
        else super.onCollisionWithPacGum(pacGum);
    }

    @Override
    public void onCollisionWithBonus(Bonus bonus) {
        // Déléguer la gestion au bonus lui-même
        if (!bonus.isDestroyed()) {
            bonus.onCollisionWithPacMan(this);
        }
    }

    @Override
    public boolean onStep(long delta) {
        // D'abord laisser l'état faire son travail (minuterie)
        if (state != null) state.onStep(this, delta);

        // Ajuster les vitesses selon le multiplicateur (facteur relatif)
        if (lastAppliedMultiplier != speedMultiplier) {
            double factor = speedMultiplier / lastAppliedMultiplier;
            try {
                double hs = getHorizontalSpeed();
                double vs = getVerticalSpeed();
                setHorizontalSpeed(hs * factor);
                setVerticalSpeed(vs * factor);
            } catch (Exception ignored) {
            }
            lastAppliedMultiplier = speedMultiplier;
        }

        // Puis exécuter le comportement de déplacement normal
        return super.onStep(delta);
    }

}
