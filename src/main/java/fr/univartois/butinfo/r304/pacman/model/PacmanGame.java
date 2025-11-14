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

import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

import fr.univartois.butinfo.r304.pacman.model.animated.AmbusherMovementStrategy;
import fr.univartois.butinfo.r304.pacman.model.animated.ChaserMovementStrategy;
import fr.univartois.butinfo.r304.pacman.model.animated.Ghost;
import fr.univartois.butinfo.r304.pacman.model.animated.MegaPacGum;
import fr.univartois.butinfo.r304.pacman.model.animated.PacGum;
import fr.univartois.butinfo.r304.pacman.model.animated.PacMan;
import fr.univartois.butinfo.r304.pacman.model.animated.PatrolMovementStrategy;
import fr.univartois.butinfo.r304.pacman.model.animated.RandomMovementStrategy;
import fr.univartois.butinfo.r304.pacman.model.ghost.state.IGhostState;
import fr.univartois.butinfo.r304.pacman.model.ghost.state.VulnerableState;
import fr.univartois.butinfo.r304.pacman.model.map.Cell;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import fr.univartois.butinfo.r304.pacman.model.map.IMapGenerator;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.Sprite;
import javafx.animation.AnimationTimer;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

/**
 * La classe {@link PacmanGame} gère une partie du jeu Pac-Man.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public final class PacmanGame {

    /**
     * Le génarateur de nombres aléatoires utilisé dans le jeu.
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
     * Le générateur de carte à utiliser.
     */
    private IMapGenerator mapGenerator;

    /**
     * Le personnage du joueur.
     */
    private IAnimated player;

    /**
     * Le nombre de fantômes initialement dans le jeu.
     */
    private int nbGhosts;

    /**
     * Le nombre de pac-gommes initialement dans le jeu.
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

    /**
     * Crée une nouvelle instance de PacmanGame.
     *
     * @param gameWidth La largeur de la carte du jeu.
     * @param gameHeight La hauteur de la carte du jeu.
     * @param spriteStore L'instance de {@link ISpriteStore} permettant de créer les
     * {@link Sprite} du jeu.
     * @param nbGhosts Le nombre de fantômes dans le jeu.
     */
    public PacmanGame(int gameWidth, int gameHeight, ISpriteStore spriteStore, int nbGhosts) {
        this.width = gameWidth;
        this.height = gameHeight;
        this.spriteStore = spriteStore;
        this.nbGhosts = nbGhosts;
        this.nbGums = 0;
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
     * Modifie le générateur de carte à utiliser.
     *
     * @param mapGenerator Le générateur de carte.
     */
    public void setMapGenerator(IMapGenerator mapGenerator) {
        this.mapGenerator = mapGenerator;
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
     * Prépare une partie de Pac-Man avant qu'elle ne démarre.
     */
    public void prepare() {
        gameMap = createMap();
        controller.prepare(gameMap);
    }

    /**
     * Crée la carte du jeu, en respectant les dimensions de la fenêtre.
     *
     * @return La carte du jeu ayant été créée.
     */
    private GameMap createMap() {
        if (mapGenerator != null) {
            return mapGenerator.generateMap(width, height, spriteStore);
        }
        return null;
    }

    /**
     * Démarre la partie de Pac-Man.
     */
    public void start() {
        prepare();
        createAnimated(); // Crée Pac-Man et les Fantômes
        addGumsToMap();   // Crée les Gommes et Méga-Gommes
        initStatistics(); // Initialise les scores et vies
        animation.start();
    }

    /**
     * Crée les différents objets animés présents au début de la partie.
     */
    private void createAnimated() {
        // On commence par enlever tous les éléments mobiles encore présents.
        clearAnimated();

        // Création du joueur sur la carte avec les bons noms d'images
        Sprite pacmanSprite = spriteStore.getSprite(8, List.of(
                "pacman/open", "pacman/half-open", "pacman/closed"
        ));
        player = new PacMan(this, 0, 0, pacmanSprite);
        // 'spawnAnimated' s'en charge via 'addMoving'
        spawnAnimated(player);

        // On crée ensuite les fantômes sur la carte avec leurs stratégies
        if (nbGhosts >= 1) {
            // Fantôme Rouge (Blinky) - Poursuiveur direct
            Ghost redGhost = new Ghost(this, 0, 0, Ghost.CouleurFantome.ROUGE,
                    new ChaserMovementStrategy(this));
            spawnAnimated(redGhost);
        }

        if (nbGhosts >= 2) {
            // Fantôme Rose (Pinky) - Embuscade
            Ghost pinkGhost = new Ghost(this, 0, 0, Ghost.CouleurFantome.ROSE,
                    new AmbusherMovementStrategy(this));
            spawnAnimated(pinkGhost);
        }

        if (nbGhosts >= 3) {
            // Fantôme Bleu (Inky) - Patrouille avec fuite
            Ghost blueGhost = new Ghost(this, 0, 0, Ghost.CouleurFantome.BLEU,
                    new PatrolMovementStrategy(this));
            spawnAnimated(blueGhost);
        }

        if (nbGhosts >= 4) {
            // Fantôme Orange (Clyde) - Mouvement aléatoire
            Ghost orangeGhost = new Ghost(this, 0, 0, Ghost.CouleurFantome.ORANGE,
                    new RandomMovementStrategy());
            spawnAnimated(orangeGhost);
        }
    }

    /**
     * Ajoute les pac-gommes et méga-gommes à la carte.
     */
    private void addGumsToMap() {
        nbGums = 0; // Réinitialiser le compteur
        Sprite pacGumSprite = spriteStore.getSprite("pacgum");
        Sprite megaPacGumSprite = spriteStore.getSprite("megagum");

        for (int r = 0; r < gameMap.getHeight(); r++) {
            for (int c = 0; c < gameMap.getWidth(); c++) {
                Cell cell = gameMap.getAt(r, c);

                // Si la cellule est vide (pas un mur)
                if (cell.getWall() == null) {
                    double x = c * spriteStore.getSpriteSize();
                    double y = r * spriteStore.getSpriteSize();

                    // --- MODIFICATION ICI ---

                    // Éviter la zone de spawn (où le joueur a été placé)
                    boolean isSpawn = false;
                    if (player != null && (Math.abs(player.getX() - x) < spriteStore.getSpriteSize()) && (Math.abs(player.getY() - y) < spriteStore.getSpriteSize())) {
                        isSpawn = true;
                    }

                    // Si ce n'est pas une zone de spawn, on place une gomme
                    if (!isSpawn) {
                        // Nouvelle logique : 10% de chance pour une MegaPacGum
                        if (RANDOM.nextDouble() < 0.05) { // 10% chance
                            MegaPacGum megaGum = new MegaPacGum(this, x, y, megaPacGumSprite);
                            addAnimated(megaGum);
                        } else { // 90% chance
                            PacGum gum = new PacGum(this, x, y, pacGumSprite);
                            addAnimated(gum);
                        }
                        nbGums++; // Incrémenter dans les deux cas
                    }
                    // --- FIN MODIFICATION ---
                }
            }
        }
    }


    /**
     * Initialise les statistiques de cette partie.
     */
    private void initStatistics() {
        // Lier les propriétés du joueur avec celles du contrôleur
        if (player instanceof PacMan) {
            PacMan pacman = (PacMan) player;
            controller.bindLife(pacman.livesProperty());
            // Lier la propriété score de la partie
            controller.bindScore(this.score);
        }
        // Réinitialiser le score
        this.score.set(0);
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

            // On mémorise le point de spawn si c'est un fantôme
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
     * Récupére la cellule correspondant à la position d'un objet mobile.
     * Il s'agit de la cellule sur laquelle l'objet en question occupe le plus de place.
     *
     * @param animated L'objet mobile dont la cellule doit être récupérée.
     *
     * @return La cellule occupée par l'objet mobile.
     */
    private Cell getCellOf(IAnimated animated) {
        // On commence par récupérer la position du centre de l'objet.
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
        // On traduit cette position en position dans la carte.
        int row = y / spriteStore.getSpriteSize();
        int column = x / spriteStore.getSpriteSize();

        // On récupère enfin la cellule à cette position dans la carte.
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
     * Supprime tous les objets animé dans le jeu.
     */
    private void clearAnimated() {
        // Supprimer les objets de l'affichage
        controller.reset();

        // Appeler les callbacks de destruction
        for (IAnimated animated : animatedObjects) {
            animated.onDespawn();
            animated.onDestruction();
        }

        // Vider les listes
        animatedObjects.clear();
        movingObjects.clear();
    }

    /**
     * Indique que le joueur a mangé une pac-gomme.
     *
     * @param gum La pac-gomme qui a été mangée.
     */
    public void pacGumEaten(IAnimated gum) {
        nbGums--;

        // Ajout de points
        if (gum instanceof MegaPacGum) {
            addScore(50);
        } else if (gum instanceof PacGum) {
            addScore(10);
        }

        // La gomme est déjà marquée "destroyed" (ce qui gère l'affichage)
        // On la retire des listes de logique
        animatedObjects.remove(gum);
        movingObjects.remove(gum); // Au cas où

        if (nbGums <= 0) {
            gameOver("YOU WIN!");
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
                // Utilise le setter de l'état
                ((Ghost) animated).setState((IGhostState) new VulnerableState());
            }
        }
    }


    /**
     * Termine la partie lorsque le joueur est tué.
     */
    public void playerIsDead() {
        gameOver("YOU HAVE BEEN KILLED!");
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