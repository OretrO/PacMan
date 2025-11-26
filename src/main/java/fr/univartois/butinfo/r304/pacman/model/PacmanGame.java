package fr.univartois.butinfo.r304.pacman.model;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.animated.MegaPacGum;
import fr.univartois.butinfo.r304.pacman.model.animated.PacGum;
import fr.univartois.butinfo.r304.pacman.model.animated.PacMan;
import fr.univartois.butinfo.r304.pacman.model.animated.Bonus;
import fr.univartois.butinfo.r304.pacman.model.animated.SpeedBonus;
import fr.univartois.butinfo.r304.pacman.model.animated.InvincibilityBonus;
import fr.univartois.butinfo.r304.pacman.model.animated.SlowGhostsBonus;
import fr.univartois.butinfo.r304.pacman.model.animated.ScoreMultiplierBonus;
import fr.univartois.butinfo.r304.pacman.model.animated.DoorBonus;
import fr.univartois.butinfo.r304.pacman.model.animated.CompositeBonus;
import fr.univartois.butinfo.r304.pacman.model.factories.GameLevelFactory;
import fr.univartois.butinfo.r304.pacman.model.factories.Level1Factory;
import fr.univartois.butinfo.r304.pacman.model.factories.Level2Factory;
import fr.univartois.butinfo.r304.pacman.model.factories.Level3Factory;
import fr.univartois.butinfo.r304.pacman.model.map.Cell;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.model.map.Wall;
import fr.univartois.butinfo.r304.pacman.state.VulnerableState;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import javafx.animation.AnimationTimer;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

/**
 * La classe {@link PacmanGame} gère une partie du jeu Pac-Man.
 * Elle orchestre désormais le changement automatique de niveaux via le patron Fabrique Abstraite.
 */
public final class PacmanGame {

    public static final Random RANDOM = new Random();
    public static final int DEFAULT_SPEED = 150;

    private final int width;
    private final int height;
    private final ISpriteStore spriteStore;

    // Ces éléments changent à chaque niveau, donc ils ne sont plus 'final'
    private GameMap gameMap;
    private IAnimated player;

    private int nbGums = 0;
    private final IntegerProperty score = new SimpleIntegerProperty(0);

    private final List<IAnimated> movingObjects = new CopyOnWriteArrayList<>();
    private final List<IAnimated> animatedObjects = new CopyOnWriteArrayList<>();
    private final AnimationTimer animation = new GameAnimation(movingObjects, animatedObjects);

    private IPacmanController controller;

    // --- GESTION DES NIVEAUX ---
    // Une file d'attente qui contient les usines pour créer les niveaux successifs
    private final Queue<GameLevelFactory> levels = new LinkedList<>();
    // L'usine du niveau actuel (pour pouvoir le recommencer en cas de mort)
    private GameLevelFactory currentLevelFactory;
    // Compteur pour l'affichage
    private int currentLevelNumber = 0;

    /**
     * Constructeur de PacmanGame.
     * Il initialise la liste des niveaux à jouer.
     */
    public PacmanGame(int gameWidth, int gameHeight, ISpriteStore spriteStore) {
        this.width = gameWidth;
        this.height = gameHeight;
        this.spriteStore = spriteStore;

        // On prépare la séquence des niveaux
        initLevels();
    }

    /**
     * Initialise la file des niveaux. C'est ici que l'ordre du jeu est défini.
     */
    private void initLevels() {
        levels.clear();
        levels.add(new Level1Factory()); // Niveau 1
        levels.add(new Level2Factory()); // Niveau 2
        levels.add(new Level3Factory()); // Niveau 3
    }

    public void setController(IPacmanController controller) {
        this.controller = controller;
    }

    public ISpriteStore getSpriteStore() {
        return spriteStore;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    /**
     * Prépare la partie.
     * Si c'est le début, lance le premier niveau.
     * Si on redémarre (après Game Over), recharge le niveau en cours.
     */
    public void prepare() {
        if (currentLevelFactory == null) {
            nextLevel(); // Premier lancement
        } else {
            loadLevel(currentLevelFactory); // Redémarrage
        }
    }

    /**
     * Charge un niveau spécifique en utilisant sa fabrique.
     * C'est la méthode clé qui utilise le polymorphisme de la Fabrique Abstraite.
     */
    private void loadLevel(GameLevelFactory factory) {
        // 1. La fabrique crée la carte
        this.gameMap = factory.createMap(width, height, spriteStore);
        // On met à jour la vue avec la nouvelle carte
        controller.prepare(this.gameMap);

        // 2. La fabrique crée les entités (Pacman, Fantômes, Bonus)
        createAnimated(factory);

        // 3. On relie le score à l'interface
        initStatistics();
    }

    /**
     * Passe au niveau suivant dans la file.
     */
    public void nextLevel() {
        if (!levels.isEmpty()) {
            currentLevelNumber++;
            // On sort la prochaine fabrique de la file
            currentLevelFactory = levels.poll();

            // On arrête tout mouvement résiduel
            stopMoving();

            if (currentLevelNumber > 1) {
                controller.gameOver("NIVEAU " + currentLevelNumber);
            }

            // On charge le niveau
            loadLevel(currentLevelFactory);
        } else {
            // Plus de niveaux ? Victoire !
            gameOver("VICTOIRE FINALE !");
        }
    }

    public void start() {
        // Si la map n'est pas chargée, on prépare. Sinon, on relance juste l'animation.
        if (gameMap == null) {
            prepare();
        }
        animation.start();
    }

    /**
     * Crée tous les objets animés du niveau via la fabrique.
     */
    private void createAnimated(GameLevelFactory factory) {
        // On vide les listes d'objets du niveau précédent
        clearAnimated();
        this.nbGums = 0; // On remet le compteur de gommes à zéro

        // Création de Pac-Man (toujours présent)
        Sprite pacmanSprite = spriteStore.getSprite(8, List.of(
                "pacman/open", "pacman/half-open", "pacman/closed"
        ));
        player = new PacMan(this, 0, 0, pacmanSprite);
        spawnAnimated(player);

        // Création des Fantômes (variable selon le niveau)
        List<Ghost> ghosts = factory.createGhosts(this);
        for (Ghost ghost : ghosts) {
            spawnAnimated(ghost);
        }

        // Création des Bonus (variable selon le niveau)
        // C'est cette méthode qui va appeler addBonus() et incrémenter nbGums
        factory.createBonuses(this, gameMap);
    }

    /**
     * Ajoute un bonus au jeu et incrémente le compteur de victoire.
     * Appelé par les fabriques de niveau.
     */
    public void addBonus(IAnimated bonus) {
        addAnimated(bonus);
        nbGums++;
    }

    private void initStatistics() {
        if (player instanceof PacMan) {
            PacMan pacman = (PacMan) player;
            // Réinitialiser les vies
            pacman.livesProperty().set(3);
            controller.bindLife(pacman.livesProperty());
            controller.bindScore(this.score);
        }
        // On remet le score à 0 uniquement au tout début
        if (currentLevelNumber == 1) {
            this.score.set(0);
        }
    }

    /**
     * Fait apparaitre un objet sur une case vide aléatoire.
     */
    private void spawnAnimated(IAnimated animated) {
        List<Cell> spawnableCells = gameMap.getEmptyCells();
        if (!spawnableCells.isEmpty()) {
            Cell cell = spawnableCells.get(RANDOM.nextInt(spawnableCells.size()));
            double spawnX = cell.getColumn() * spriteStore.getSpriteSize();
            double spawnY = cell.getRow() * spriteStore.getSpriteSize();

            animated.setX(spawnX);
            animated.setY(spawnY);

            // Pour les fantômes, on sauvegarde ce point comme point de retour
            if (animated instanceof Ghost) {
                ((Ghost) animated).setOrigin(spawnX, spawnY);
            }

            addMoving(animated);
        }
    }

    public void moveUp() { if(player instanceof PacMan) ((PacMan)player).setDesiredDirection(1); }
    public void moveDown() { if(player instanceof PacMan) ((PacMan)player).setDesiredDirection(2); }
    public void moveLeft() { if(player instanceof PacMan) ((PacMan)player).setDesiredDirection(3); }
    public void moveRight() { if(player instanceof PacMan) ((PacMan)player).setDesiredDirection(4); }
    public void stopMoving() { if(player instanceof PacMan) ((PacMan)player).setDesiredDirection(0); }

    public Cell getCellAt(int x, int y) {
        int row = y / spriteStore.getSpriteSize();
        int column = x / spriteStore.getSpriteSize();
        return gameMap.getAt(row, column);
    }

    public void addMoving(IAnimated object) {
        if (!movingObjects.contains(object)) movingObjects.add(object);
        addAnimated(object);
    }

    public void addAnimated(IAnimated object) {
        if (!animatedObjects.contains(object)) animatedObjects.add(object);
        controller.addAnimated(object);
        object.onSpawn();
    }

    public void removeAnimated(IAnimated object) {
        animatedObjects.remove(object);
        movingObjects.remove(object);
        object.onDespawn();
        object.onDestruction();
    }

    private void clearAnimated() {
        controller.reset();
        for (IAnimated animated : animatedObjects) {
            animated.onDespawn();
            animated.onDestruction();
        }
        animatedObjects.clear();
        movingObjects.clear();
    }

    /**
     * Appelé quand une gomme est mangée. Vérifie la fin du niveau.
     */
    public void pacGumEaten(IAnimated gum) {
        nbGums--;

        // Ajout de points avec multiplicateur
        if (gum instanceof MegaPacGum) {
            addScore(50);
        } else if (gum instanceof PacGum) {
            addScore(10);
        }

        removeAnimated(gum);

        // Si toutes les gommes sont mangées, on passe au niveau suivant
        if (nbGums <= 0) {
            animation.stop();
            nextLevel();
        }
    }

    public void addScore(int points) {
        this.score.set(this.score.get() + points);
    }

    public void makeGhostsVulnerable() {
        for (IAnimated animated : animatedObjects) {
            if (animated instanceof Ghost) {
                ((Ghost) animated).setState(new VulnerableState());
            }
        }
    }

    public void playerIsDead() {
        gameOver("VOUS AVEZ ÉTÉ TUÉ !");
    }

    private void gameOver(String message) {
        animation.stop();
        controller.gameOver(message);
    }

    public GameMap getGameMap() { return gameMap; }
    public IAnimated getPlayer() { return player; }
}