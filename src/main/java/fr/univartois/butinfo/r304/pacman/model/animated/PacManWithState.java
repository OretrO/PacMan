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

        try {
            this.invulnerableSprite = game.getSpriteStore().getSprite("pacman/invulnerable");
        } catch (Exception e) {
            /*
             * Le sprite d'invulnérabilité n'est pas disponible : on continue
             * avec le sprite normal. Ce n'est pas une erreur critique.
             */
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

    public PacManState getState() {
        return state;
    }

    public void setInvulnerabilityTimeLeft(long t) {
        this.invulnerabilityTimeLeft = t;
    }

    public long getInvulnerabilityTimeLeft() {
        return this.invulnerabilityTimeLeft;
    }

    public void setSpeedMultiplier(double m) {
        this.speedMultiplier = m;
    }

    public double getSpeedMultiplier() {
        return this.speedMultiplier;
    }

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
        if (state != null) {
            state.onCollisionWithGhost(this, ghost);
        } else {
            super.onCollisionWithGhost(ghost);
        }
    }

    @Override
    public void onCollisionWithPacGum(PacGum pacGum) {
        if (state != null) {
            state.onCollisionWithPacGum(this, pacGum);
        } else {
            super.onCollisionWithPacGum(pacGum);
        }
    }

    @Override
    public boolean onStep(long delta) {
        if (state != null) {
            state.onStep(this, delta);
        }

        if (lastAppliedMultiplier != speedMultiplier) {
            double factor = speedMultiplier / lastAppliedMultiplier;
            try {
                double hs = getHorizontalSpeed();
                double vs = getVerticalSpeed();
                setHorizontalSpeed(hs * factor);
                setVerticalSpeed(vs * factor);
            } catch (Exception e) {
                /*
                 * Une erreur peut survenir si les vitesses ne peuvent pas être modifiées.
                 * On ignore l'erreur et continue avec les vitesses actuelles.
                 */
            }
            lastAppliedMultiplier = speedMultiplier;
        }
        return super.onStep(delta);
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (state != null ? state.hashCode() : 0);
        result = 31 * result + Long.hashCode(invulnerabilityTimeLeft);
        result = 31 * result + Double.hashCode(speedMultiplier);
        result = 31 * result + Double.hashCode(lastAppliedMultiplier);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        if (!super.equals(obj)) {
            return false;
        }
        PacManWithState other = (PacManWithState) obj;
        return this.invulnerabilityTimeLeft == other.invulnerabilityTimeLeft
                && Double.compare(this.speedMultiplier, other.speedMultiplier) == 0
                && Double.compare(this.lastAppliedMultiplier, other.lastAppliedMultiplier) == 0
                && (this.state != null ? this.state.equals(other.state) : other.state == null);
    }
}
