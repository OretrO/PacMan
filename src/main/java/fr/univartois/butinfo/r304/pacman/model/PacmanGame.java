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
// Assurez-vous d'avoir créé l'interface et les classes concrètes dans le package factories
import fr.univartois.butinfo.r304.pacman.model.factories.GameLevelFactory;
import fr.univartois.butinfo.r304.pacman.model.factories.Level1Factory;
import fr.univartois.butinfo.r304.pacman.model.factories.Level2Factory;
import fr.univartois.butinfo.r304.pacman.model.map.Cell;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.state.IGhostState;
import fr.univartois.butinfo.r304.pacman.state.VulnerableState;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import javafx.animation.AnimationTimer;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

/**
 * La classe {@link PacmanGame} gère une partie du jeu Pac-Man.
 * Elle utilise le patron de conception Fabrique Abstraite pour déléguer la création
 * des niveaux (cartes, ennemis, bonus).
 *
 * @author Romain Wallon
 * @version 0.2.0
 */
public final class PacmanGame {

    /**
     * Le générateur de nombres aléatoires utilisé dans le jeu.
     */
    public static final Random RANDOM = new Random();

    /**
     * La vitesse de déplacement du joueur (en pixels/s).
     */
    public static final int DEFAULT_SPEED = 150;

    /**
     * La largeur de la carte du jeu (en pixels).
     */
    private final int width;

    /**
     * La hauteur de la carte du jeu (en pixels).
     */
    private final int height;

    /**
     * L'instance de {@link ISpriteStore} permettant de créer les {@link Sprite} du jeu.
     */
    private final ISpriteStore spriteStore;

    /**
     * La carte du jeu.
     */
    private GameMap gameMap;

    /**
     * Le personnage du joueur.
     */
    private IAnimated player;

    /**
     * Le nombre de pac-gommes restantes dans le niveau actuel.
     */
    private int nbGums = 0;

    /**
     * Le score actuel du joueur.
     */
    private final IntegerProperty score = new SimpleIntegerProperty(0);

    /**
     * La liste des objets mobiles du jeu.
     */
    private final List<IAnimated> movingObjects = new CopyOnWriteArrayList<>();

    /**
     * La liste des objets animés du jeu.
     */
    private final List<IAnimated> animatedObjects = new CopyOnWriteArrayList<>();

    /**
     * L'animation du jeu, qui s'assure que les différents objets évoluent.
     */
    private final AnimationTimer animation = new GameAnimation(movingObjects, animatedObjects);

    /**
     * Le contrôleur du jeu.
     */
    private IPacmanController controller;

    // --- GESTION DES NIVEAUX (Abstract Factory) ---

    /**
     * La file d'attente contenant les fabriques pour les niveaux successifs.
     */
    private Queue<GameLevelFactory> levels;

    /**
     * La fabrique du niveau actuellement joué.
     */
    private GameLevelFactory currentLevelFactory;

    /**
     * Le numéro du niveau actuel.
     */
    private int currentLevelNumber = 0;

    /**
     * Crée une nouvelle instance de PacmanGame.
     *
     * @param gameWidth La largeur de la carte du jeu.
     * @param gameHeight La hauteur de la carte du jeu.
     * @param spriteStore L'instance de {@link ISpriteStore} permettant de créer les
     * {@link Sprite} du jeu.
     */
    public PacmanGame(int gameWidth, int gameHeight, ISpriteStore spriteStore) {
        this.width = gameWidth;
        this.height = gameHeight;
        this.spriteStore = spriteStore;
        this.nbGums = 0;

        // On initialise la liste des niveaux dès la création du jeu
        initLevels();
    }

    /**
     * Initialise la séquence des niveaux du jeu.
     */
    private void initLevels() {
        levels = new LinkedList<>();
        // Ajout des fabriques de niveaux dans l'ordre
        levels.add(new Level1Factory()); // Niveau 1
        levels.add(new Level2Factory()); // Niveau 2
        // Vous pourrez ajouter Level3Factory ici plus tard
    }

    /**
     * Modifie le contrôleur avec lequel interagir pour mettre à jour l'affichage.
     *
     * @param controller Le contrôleur avec lequel interagir.
     */
    public void setController(IPacmanController controller) {
        this.controller = controller;
    }

    /**
     * Donne l'instance de {@link ISpriteStore} permettant de créer les {@link Sprite} du
     * jeu.
     *
     * @return L'instance de {@link ISpriteStore} permettant de créer les {@link Sprite}
     * du jeu.
     */
    public ISpriteStore getSpriteStore() {
        return spriteStore;
    }

    /**
     * Donne la largeur de la carte du jeu (en pixels).
     *
     * @return La largeur de la carte du jeu.
     */
    public int getWidth() {
        return width;
    }

    /**
     * Donne la hauteur de la carte du jeu (en pixels).
     *
     * @return La hauteur de la carte du jeu.
     */
    public int getHeight() {
        return height;
    }

    /**
     * Prépare une partie de Pac-Man.
     * Si c'est le début, charge le premier niveau.
     * Si un niveau est déjà chargé (ex: redémarrage après mort), le recharge.
     */
    public void prepare() {
        if (currentLevelFactory == null) {
            // Premier lancement : on charge le premier niveau de la file
            nextLevel();
        } else {
            // Redémarrage du niveau courant
            loadLevel(currentLevelFactory);
        }
    }

    /**
     * Charge un niveau donné en utilisant sa fabrique.
     *
     * @param factory La fabrique du niveau à charger.
     */
    private void loadLevel(GameLevelFactory factory) {
        // 1. Création de la carte via la fabrique
        gameMap = factory.createMap(width, height, spriteStore);
        controller.prepare(gameMap);

        // 2. Création des entités (Pac-Man, Fantômes, Bonus)
        createAnimated(factory);

        // 3. Initialisation des statistiques
        initStatistics();
    }

    /**
     * Passe au niveau suivant.
     * Si la file est vide, le jeu est terminé (Victoire).
     */
    public void nextLevel() {
        if (!levels.isEmpty()) {
            currentLevelNumber++;
            currentLevelFactory = levels.poll(); // Récupère et retire le prochain niveau

            stopMoving(); // Arrête le mouvement du joueur précédent s'il y en a un

            // Affichage d'un message de transition
            if (currentLevelNumber > 1) {
                controller.gameOver("NIVEAU " + currentLevelNumber);
            }

            // Chargement effectif du niveau
            loadLevel(currentLevelFactory);

        } else {
            // Plus de niveaux disponibles
            gameOver("VICTOIRE FINALE !");
        }
    }

    /**
     * Démarre la partie de Pac-Man.
     */
    public void start() {
        prepare();
        animation.start();
    }

    /**
     * Crée les différents objets animés (Joueur, Fantômes, Bonus) via la fabrique.
     */
    private void createAnimated(GameLevelFactory factory) {
        // Nettoyage complet des anciens objets
        clearAnimated();
        this.nbGums = 0;

        // 1. Création du joueur (Pac-Man)
        Sprite pacmanSprite = spriteStore.getSprite(8, List.of(
                "pacman/open", "pacman/half-open", "pacman/closed"
        ));
        player = new PacMan(this, 0, 0, pacmanSprite);
        spawnAnimated(player);

        // 2. Création des Fantômes via la fabrique
        List<Ghost> ghosts = factory.createGhosts(this);
        for (Ghost ghost : ghosts) {
            spawnAnimated(ghost);
        }

        // 3. Création des Bonus (Gommes) via la fabrique
        // La fabrique s'occupera d'appeler addBonus() ou addAnimated()
        factory.createBonuses(this, gameMap);
    }

    /**
     * Ajoute un bonus (PacGum, Fruit...) au jeu et incrémente le compteur.
     * Cette méthode est destinée à être appelée par les fabriques.
     *
     * @param bonus L'objet animé représentant le bonus.
     */
    public void addBonus(IAnimated bonus) {
        addAnimated(bonus);
        nbGums++;
    }

    /**
     * Initialise les statistiques de cette partie.
     */
    private void initStatistics() {
        if (player instanceof PacMan) {
            PacMan pacman = (PacMan) player;
            controller.bindLife(pacman.livesProperty());
            controller.bindScore(this.score);
        }
        // On réinitialise le score uniquement au tout début du jeu
        if (currentLevelNumber == 1) {
            this.score.set(0);
        }
    }

    /**
     * Fait apparaître un objet animé sur la carte du jeu.
     *
     * @param animated L'objet à faire apparaître.
     */
    private void spawnAnimated(IAnimated animated) {
        List<Cell> spawnableCells = gameMap.getEmptyCells();
        if (!spawnableCells.isEmpty()) {
            Cell cell = spawnableCells.get(RANDOM.nextInt(spawnableCells.size()));
            double spawnX = cell.getColumn() * spriteStore.getSpriteSize();
            double spawnY = cell.getRow() * spriteStore.getSpriteSize();

            animated.setX(spawnX);
            animated.setY(spawnY);

            // Si c'est un fantôme, on sauvegarde son point de spawn pour le respawn
            if (animated instanceof Ghost) {
                ((Ghost) animated).setOrigin(spawnX, spawnY);
            }

            addMoving(animated);
        }
    }

    /**
     * Déplace le personnage du joueur vers le haut.
     */
    public void moveUp() {
        if (player == null) return;
        if (player instanceof PacMan) {
            ((PacMan) player).setDesiredDirection(1); // 1 = haut
        }
    }

    /**
     * Déplace le personnage du joueur vers la droite.
     */
    public void moveRight() {
        if (player == null) return;
        if (player instanceof PacMan) {
            ((PacMan) player).setDesiredDirection(4); // 4 = droite
        }
    }

    /**
     * Déplace le personnage du joueur vers le bas.
     */
    public void moveDown() {
        if (player == null) return;
        if (player instanceof PacMan) {
            ((PacMan) player).setDesiredDirection(2); // 2 = bas
        }
    }

    /**
     * Déplace le personnage du joueur vers la gauche.
     */
    public void moveLeft() {
        if (player == null) return;
        if (player instanceof PacMan) {
            ((PacMan) player).setDesiredDirection(3); // 3 = gauche
        }
    }

    /**
     * Arrête le déplacement du joueur.
     */
    public void stopMoving() {
        if (player == null) return;
        if (player instanceof PacMan) {
            ((PacMan) player).setDesiredDirection(0); // 0 = arrêt
        }
    }

    /**
     * Récupère la cellule correspondant à la position d'un objet mobile.
     *
     * @param animated L'objet mobile dont la cellule doit être récupérée.
     *
     * @return La cellule occupée par l'objet mobile.
     */
    private Cell getCellOf(IAnimated animated) {
        int midX = animated.getX() + (animated.getWidth() / 2);
        int midY = animated.getY() + (animated.getHeight() / 2);
        return getCellAt(midX, midY);
    }

    /**
     * Donne la cellule à la position donnée sur la carte.
     *
     * @param x La position en x de la cellule.
     * @param y La position en y de la cellule.
     *
     * @return La cellule à la position donnée.
     */
    public Cell getCellAt(int x, int y) {
        int row = y / spriteStore.getSpriteSize();
        int column = x / spriteStore.getSpriteSize();
        return gameMap.getAt(row, column);
    }

    /**
     * Ajoute un objet mobile dans le jeu.
     *
     * @param object L'objet à ajouter.
     */
    public void addMoving(IAnimated object) {
        if (!movingObjects.contains(object)) {
            movingObjects.add(object);
        }
        addAnimated(object);
    }

    /**
     * Ajoute un objet animé dans le jeu.
     *
     * @param object L'objet à ajouter.
     */
    public void addAnimated(IAnimated object) {
        if (!animatedObjects.contains(object)) {
            animatedObjects.add(object);
        }
        controller.addAnimated(object);
        object.onSpawn();
    }

    /**
     * Supprime un objet animé dans le jeu.
     *
     * @param object L'objet à supprimer.
     */
    public void removeAnimated(IAnimated object) {
        animatedObjects.remove(object);
        movingObjects.remove(object);
        object.onDespawn();
        object.onDestruction();
    }

    /**
     * Supprime tous les objets animés dans le jeu (utilisé lors du changement de niveau).
     */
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
     * Indique que le joueur a mangé une pac-gomme.
     * Si c'était la dernière, on passe au niveau suivant.
     *
     * @param gum La pac-gomme qui a été mangée.
     */
    public void pacGumEaten(IAnimated gum) {
        nbGums--;

        if (gum instanceof MegaPacGum) {
            addScore(50);
        } else if (gum instanceof PacGum) {
            addScore(10);
        }

        removeAnimated(gum);

        if (nbGums <= 0) {
            // Niveau terminé !
            animation.stop();
            nextLevel();
        }
    }

    /**
     * Ajoute des points au score du joueur.
     * @param points Le nombre de points à ajouter.
     */
    public void addScore(int points) {
        this.score.set(this.score.get() + points);
    }

    /**
     * Rend tous les fantômes actuellement sur la carte vulnérables.
     */
    public void makeGhostsVulnerable() {
        for (IAnimated animated : animatedObjects) {
            if (animated instanceof Ghost) {
                ((Ghost) animated).setState((IGhostState) new VulnerableState());
            }
        }
    }

    /**
     * Termine la partie lorsque le joueur est tué.
     */
    public void playerIsDead() {
        gameOver("VOUS AVEZ ÉTÉ TUÉ !");
    }

    /**
     * Termine la partie en cours.
     *
     * @param message Le message indiquant le résultat de la partie.
     */
    private void gameOver(String message) {
        animation.stop();
        controller.gameOver(message);
    }

    public GameMap getGameMap() {
        return gameMap;
    }

    /**
     * Récupère le joueur de la partie.
     *
     * @return Le joueur.
     */
    public IAnimated getPlayer() {
        return player;
    }
}