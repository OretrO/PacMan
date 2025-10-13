package fr.univartois.butinfo.r304.pacman.model;

import fr.univartois.butinfo.r304.pacman.model.animated.*;
import fr.univartois.butinfo.r304.pacman.model.map.Cell;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.model.map.IMapGenerator;
import fr.univartois.butinfo.r304.pacman.model.map.MapGenerator;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * La classe {@link PacmanGame} gère une partie du jeu Pac-Man.
 *
 * Elle contient le joueur, les fantômes, les pac-gums, et s'occupe des déplacements et
 * de la logique du jeu.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public final class PacmanGame {

    /** Générateur de nombres aléatoires pour le jeu. */
    public static final Random RANDOM = new Random();

    /** Vitesse de déplacement par défaut du joueur (pixels/s). */
    public static final int DEFAULT_SPEED = 150;

    /** Largeur de la carte en pixels. */
    private final int width;

    /** Hauteur de la carte en pixels. */
    private final int height;

    private IMapGenerator mapGenerator;

    /**
     * L'instance de {@link ISpriteStore} permettant de créer les {@link Sprite} du jeu.
     */
    private final ISpriteStore spriteStore;

    /** Carte du jeu. */
    private GameMap gameMap;

    /** Joueur Pac-Man. */
    private PacMan player;

    /** Nombre de fantômes. */
    private int nbGhosts;

    /** Nombre de pac-gums. */
    private int nbGums;

    /** Score du joueur. */
    private final IntegerProperty score = new SimpleIntegerProperty(0);

    /** Liste des objets en mouvement. */
    private final List<IAnimated> movingObjects = new CopyOnWriteArrayList<>();

    /** Liste de tous les objets animés. */
    private final List<IAnimated> animatedObjects = new CopyOnWriteArrayList<>();

    /** Animation principale du jeu. */
    private GameAnimation animation;

    /** Contrôleur du jeu. */
    private IPacmanController controller;

    /** Niveau actuel du jeu. */
    private int currentLevel = 0;

    /**
     * Crée une partie Pac-Man.
     *
     * @param gameWidth largeur de la fenêtre
     * @param gameHeight hauteur de la fenêtre
     * @param spriteStore stockage des sprites
     * @param nbGhosts nombre de fantômes
     */
    public PacmanGame(int gameWidth, int gameHeight, ISpriteStore spriteStore, int nbGhosts) {
        this.width = gameWidth;
        this.height = gameHeight;
        this.spriteStore = spriteStore;
        this.nbGhosts = nbGhosts;
    }

    /**
     * Définit le contrôleur.
     *
     * @param controller Le contrôleur du jeu
     */
    public void setController(IPacmanController controller) {
        this.controller = controller;
    }

    /**
     * Donne le sprite store.
     *
     * @return Le stockage des sprites
     */
    public ISpriteStore getSpriteStore() {
        return spriteStore;
    }

    /**
     * Donne la largeur.
     *
     * @return La largeur de la fenêtre
     */
    public int getWidth() {
        return width;
    }

    /**
     * Donne la hauteur.
     *
     * @return La hauteur de la fenêtre
     */
    public int getHeight() {
        return height;
    }

    /**
     * Prépare la partie avant démarrage.
     */
    public void prepare() {
        gameMap = createMap();
        controller.prepare(gameMap);
    }

    /**
     * Crée la carte du jeu en fonction du niveau actuel.
     * Chaque niveau a une configuration de labyrinthe différente.
     *
     * @return La carte générée
     */
    private GameMap createMap() {
        int cellSize = spriteStore.getSpriteSize();
        int widthInCells = width / cellSize;
        int heightInCells = height / cellSize;
        if (mapGenerator == null) {
            mapGenerator = new MapGenerator();  // Valeur par défaut
        }

        return mapGenerator.generateMap(widthInCells, heightInCells, spriteStore);
    }

    public void setMapGenerator(IMapGenerator mapGenerator) {
        this.mapGenerator = mapGenerator;
    }

    /**
     * Démarre la partie.
     */
    public void start() {
        prepare();
        createAnimated();
        initStatistics();
        startGameLoop();
    }

    /**
     * Initialise le joueur, les fantômes et les pac-gums.
     * Les fantômes utilisent différentes stratégies selon le niveau et leur index.
     */
    private void createAnimated() {
        clearAnimated();
        nbGums = 0;
        score.set(0);

        // Pac-Man
        List<String> frames = List.of("pacman/closed", "pacman/half-open", "pacman/open", "pacman/half-open");
        Sprite pacSprite = spriteStore.getSprite(4, frames);
        player = new PacMan(this, 0, 0, pacSprite);
        animatedObjects.add(player);
        movingObjects.add(player);
        spawnAnimated(player);

        // Fantômes : 1 chasseur, 2 embusqueurs, 1 patrouilleur
        for (int i = 0; i < nbGhosts; i++) {
            Ghost.CouleurFantome couleur;
            GhostMovementStrategy strategy;

            // Répartition des rôles selon les règles du Pac-Man
            switch (i % 4) {
                case 0:
                    // Blinky (Rouge) : Poursuit directement Pac-Man
                    couleur = Ghost.CouleurFantome.ROUGE;
                    strategy = new ChaserMovementStrategy(this);
                    break;
                case 1:
                    // Pinky (Rose) : Embusqueur qui anticipe
                    couleur = Ghost.CouleurFantome.ROSE;
                    strategy = new AmbusherMovementStrategy(this);
                    break;
                case 2:
                    // Inky (Bleu) : Deuxième embusqueur
                    couleur = Ghost.CouleurFantome.BLEU;
                    strategy = new AmbusherMovementStrategy(this);
                    break;
                default:
                    // Clyde (Orange) : Alterne entre poursuite et fuite
                    couleur = Ghost.CouleurFantome.ORANGE;
                    strategy = new PatrolMovementStrategy(this);
                    break;
            }

            Ghost ghost = new Ghost(this, 0, 0, couleur, strategy);
            animatedObjects.add(ghost);
            movingObjects.add(ghost);
            spawnAnimated(ghost);
        }

        // Pac-gums
        for (Cell cell : gameMap.getEmptyCells()) {
            int x = cell.getColumn() * spriteStore.getSpriteSize();
            int y = cell.getRow() * spriteStore.getSpriteSize();
            PacGum gum = new PacGum(this, x, y, spriteStore.getSprite("pacgum"));
            addAnimated(gum);
            nbGums++;
        }
    }

    /**
     * Lie les statistiques du joueur à la vue.
     */
    private void initStatistics() {
        controller.bindLife(player.livesProperty());
        controller.bindScore(score);
    }

    /**
     * Place un objet animé sur la carte.
     *
     * @param animated L'objet à placer
     */
    private void spawnAnimated(IAnimated animated) {
        List<Cell> cells = gameMap.getEmptyCells();
        if (!cells.isEmpty()) {
            Cell cell = cells.get(RANDOM.nextInt(cells.size()));
            animated.setX(cell.getColumn() * spriteStore.getSpriteSize());
            animated.setY(cell.getRow() * spriteStore.getSpriteSize());
            addAnimated(animated);
        }
    }

    /**
     * Déplacement vers le haut.
     */
    public void moveUp() {
        player.setVerticalSpeed(-DEFAULT_SPEED);
        player.setHorizontalSpeed(0);
    }

    /**
     * Déplacement vers le bas.
     */
    public void moveDown() {
        player.setVerticalSpeed(DEFAULT_SPEED);
        player.setHorizontalSpeed(0);
    }

    /**
     * Déplacement vers la gauche.
     */
    public void moveLeft() {
        player.setHorizontalSpeed(-DEFAULT_SPEED);
        player.setVerticalSpeed(0);
    }

    /**
     * Déplacement vers la droite.
     */
    public void moveRight() {
        player.setHorizontalSpeed(DEFAULT_SPEED);
        player.setVerticalSpeed(0);
    }

    /**
     * Arrêt du mouvement.
     */
    public void stopMoving() {
        player.setHorizontalSpeed(0);
        player.setVerticalSpeed(0);
    }

    /**
     * Ajoute un objet animé.
     *
     * @param obj L'objet à ajouter
     */
    public void addAnimated(IAnimated obj) {
        animatedObjects.add(obj);
        controller.addAnimated(obj);
        obj.onSpawn();
    }

    /**
     * Retire un objet animé.
     *
     * @param obj L'objet à retirer
     */
    public void removeAnimated(IAnimated obj) {
        animatedObjects.remove(obj);
        movingObjects.remove(obj);
        obj.onDespawn();
        obj.onDestruction();
    }

    /**
     * Vide toutes les listes d'objets animés.
     */
    private void clearAnimated() {
        for (IAnimated obj : animatedObjects) {
            obj.onDespawn();
            obj.onDestruction();
        }
        animatedObjects.clear();
        movingObjects.clear();
    }

    /**
     * Signale qu'une pac-gum a été mangée.
     *
     * @param gum La pac-gum mangée
     */
    public void pacGumEaten(IAnimated gum) {
        nbGums--;
        score.set(score.get() + 10);
        removeAnimated(gum);
        // Système de victoire à partir de 3000 points
        if (score.get() >= 3000) {
            gameOver("VICTOIRE ! Vous avez atteint 3000 points.");
            return;
        }
        if (nbGums <= 0) {
            // Victoire du niveau : passer au suivant
            currentLevel++;
            gameOver("NIVEAU " + currentLevel + " TERMINÉ! NIVEAU SUIVANT...");
        }
    }

    /**
     * Signale que le joueur est mort.
     */
    public void playerIsDead() {
        if (player.livesProperty().get() <= 0) {
            // Partie gratuite ! Réinitialiser et recommencer
            currentLevel = 0;
            gameOver("GAME OVER! PARTIE GRATUITE - APPUYEZ SUR UNE TOUCHE");
        } else {
            gameOver("VIE PERDUE! VIES RESTANTES: " + player.livesProperty().get());
        }
    }

    /**
     * Termine la partie.
     *
     * @param message Le message de fin
     */
    private void gameOver(String message) {
        if (animation != null) {
            animation.stop();
        }
        controller.gameOver(message);
    }

    /**
     * Lance la boucle de mise à jour des objets animés.
     */
    private void startGameLoop() {
        animation = new GameAnimation(movingObjects, animatedObjects);
        animation.start();
    }

    /**
     * Récupère le joueur.
     *
     * @return Le joueur Pac-Man
     */
    public PacMan getPlayer() {
        return player;
    }

    /**
     * Récupère la carte du jeu.
     *
     * @return La carte du jeu
     */
    public GameMap getGameMap() {
        return gameMap;
    }
}
