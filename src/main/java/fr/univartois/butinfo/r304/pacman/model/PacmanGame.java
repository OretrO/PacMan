/**
 * Ce logiciel est distribué à des fins éducatives.
 * (etc.)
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
import fr.univartois.butinfo.r304.pacman.model.animated.Bonus;
import fr.univartois.butinfo.r304.pacman.model.animated.SpeedBonus;
import fr.univartois.butinfo.r304.pacman.model.animated.InvincibilityBonus;
import fr.univartois.butinfo.r304.pacman.model.animated.SlowGhostsBonus;
import fr.univartois.butinfo.r304.pacman.model.animated.ScoreMultiplierBonus;
import fr.univartois.butinfo.r304.pacman.model.animated.DoorBonus;
import fr.univartois.butinfo.r304.pacman.model.animated.CompositeBonus;
import fr.univartois.butinfo.r304.pacman.model.map.Wall;
import fr.univartois.butinfo.r304.pacman.state.IGhostState;
import fr.univartois.butinfo.r304.pacman.state.VulnerableState;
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
        // D'abord arrêter l'animation si elle tourne
        animation.stop();

        // Arrêter le spawn de bonus en cours
        stopBonusSpawning();

        // Nettoyer complètement l'affichage et les listes
        clearAnimated();

        // Réinitialiser les variables de jeu
        player = null;
        nbGums = 0;
        scoreMultiplier = 1;
        openedDoors.clear();

        // Recréer une nouvelle carte propre
        gameMap = createMap();

        // Préparer l'affichage avec la nouvelle carte
        controller.prepare(gameMap);

        // Créer les nouveaux objets
        createAnimated(); // Crée Pac-Man et les Fantômes
        addGumsToMap();   // Crée les Gommes et Méga-Gommes
        initStatistics(); // Initialise les scores et vies

        // Démarrer le système de spawn de bonus si activé
        if (bonusSpawnEnabled) {
            startBonusSpawning();
        }

        animation.start();
    }

    /**
     * Crée les différents objets animés présents au début de la partie.
     */
    private void createAnimated() {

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

                    // Mettre des méga-gommes dans les coins (exemple)
                    boolean isCorner = (r < 2 && (c < 2 || c >= gameMap.getWidth() - 2)) ||
                            (r >= gameMap.getHeight() - 2 && (c < 2 || c >= gameMap.getWidth() - 2));

                    // Ne pas mettre de gomme là où le joueur ou les fantômes spawnent
                    boolean isSpawn = false;
                    if (player != null && (Math.abs(player.getX() - x) < spriteStore.getSpriteSize()) && (Math.abs(player.getY() - y) < spriteStore.getSpriteSize())) {
                        isSpawn = true;
                    }


                    if (isCorner && !isSpawn) {
                        MegaPacGum megaGum = new MegaPacGum(this, x, y, megaPacGumSprite);
                        addAnimated(megaGum); // Utilise addAnimated (pas addMoving)
                        nbGums++;

                    } else if (!isSpawn) {
                        // Placer une pac-gomme standard
                        PacGum gum = new PacGum(this, x, y, pacGumSprite);
                        addAnimated(gum); // Utilise addAnimated (pas addMoving)
                        nbGums++;
                    }
                }
            }
        }
    }


    /**
     * Initialise les statistiques de cette partie.
     */
    private void initStatistics() {
        // Réinitialiser le score AVANT de binder
        this.score.set(0);

        // Lier les propriétés du joueur avec celles du contrôleur
        if (player instanceof PacMan) {
            PacMan pacman = (PacMan) player;
            // Réinitialiser les vies
            pacman.livesProperty().set(3);
            controller.bindLife(pacman.livesProperty());
            // Lier la propriété score de la partie
            controller.bindScore(this.score);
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

            // --- MODIFICATION ICI ---
            // On mémorise le point de spawn si c'est un fantôme
            if (animated instanceof Ghost) {
                ((Ghost) animated).setOrigin(spawnX, spawnY);
            }
            // --- FIN MODIFICATION ---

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

        // Ajout de points avec multiplicateur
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
     * Ajoute des points au score du joueur en appliquant le multiplicateur actuel.
     * @param points Le nombre de points à ajouter.
     */
    public void addScore(int points) {
        int finalPoints = points * scoreMultiplier;
        this.score.set(this.score.get() + finalPoints);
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
     * Multiplicateur de score pour les bonus.
     */
    private int scoreMultiplier = 1;

    /**
     * Indique si le système de spawn automatique de bonus est activé.
     */
    private boolean bonusSpawnEnabled = true;

    /**
     * Timer pour le spawn de bonus (à arrêter lors du reset).
     */
    private javafx.animation.Timeline bonusSpawnTimer;

    /**
     * Délai entre les apparitions de bonus (en millisecondes).
     * Par défaut : 20 secondes.
     */
    private long bonusSpawnInterval = 20000;

    /**
     * Durée de vie d'un bonus avant qu'il ne disparaisse (en millisecondes).
     * Temps pendant lequel le bonus reste visible sur la carte.
     * Par défaut : 15 secondes.
     */
    private long bonusLifetime = 15000;

    /**
     * Définit le multiplicateur de score.
     * @param multiplier Le nouveau multiplicateur de score.
     */
    public void setScoreMultiplier(int multiplier) {
        this.scoreMultiplier = multiplier;
    }

    /**
     * Récupère le multiplicateur de score actuel.
     * @return Le multiplicateur de score.
     */
    public int getScoreMultiplier() {
        return scoreMultiplier;
    }

    /**
     * Active ou désactive le spawn automatique des bonus.
     * @param enabled true pour activer, false pour désactiver.
     */
    public void setBonusSpawnEnabled(boolean enabled) {
        this.bonusSpawnEnabled = enabled;
    }

    /**
     * Définit l'intervalle entre les spawns de bonus.
     * @param intervalMs L'intervalle en millisecondes.
     */
    public void setBonusSpawnInterval(long intervalMs) {
        this.bonusSpawnInterval = intervalMs;
    }

    /**
     * Définit la durée de vie d'un bonus.
     * @param lifetimeMs La durée de vie en millisecondes.
     */
    public void setBonusLifetime(long lifetimeMs) {
        this.bonusLifetime = lifetimeMs;
    }

    /**
     * Démarre le système de spawn automatique de bonus.
     */
    private void startBonusSpawning() {
        scheduleNextBonusSpawn();
    }

    /**
     * Programme l'apparition du prochain bonus.
     */
    private void scheduleNextBonusSpawn() {
        scheduleEffect(() -> {
            spawnRandomBonus();
            // Reprogrammer le prochain bonus
            scheduleNextBonusSpawn();
        }, bonusSpawnInterval);
    }

    /**
     * Fait apparaître un bonus aléatoire sur la carte.
     */
    public void spawnRandomBonus() {
        List<Cell> emptyCells = gameMap.getEmptyCells();
        if (emptyCells.isEmpty()) {
            return;
        }

        // Choisir une cellule aléatoire
        Cell cell = emptyCells.get(RANDOM.nextInt(emptyCells.size()));
        double x = cell.getColumn() * spriteStore.getSpriteSize();
        double y = cell.getRow() * spriteStore.getSpriteSize();

        // Choisir un bonus aléatoire
        // 70% de chance d'avoir un bonus simple
        // 20% de chance d'avoir un bonus rare
        // 10% de chance d'avoir un super bonus composite
        int chance = RANDOM.nextInt(100);
        Bonus bonus;

        if (chance < 70) {
            // Bonus simple (70%)
            bonus = createSimpleBonus(x, y);
        } else if (chance < 90) {
            // Bonus rare (20%)
            bonus = createRareBonus(x, y);
        } else {
            // Super bonus composite (10%)
            bonus = createCompositeBonus(x, y);
        }

        if (bonus != null) {
            addAnimated(bonus);

            // Programmer la disparition du bonus après bonusLifetime
            scheduleEffect(() -> {
                if (!bonus.isDestroyed()) {
                    bonus.setDestroyed(true);
                    removeAnimated(bonus);
                }
            }, bonusLifetime);
        }
    }

    /**
     * Crée un bonus simple aléatoire.
     */
    private Bonus createSimpleBonus(double x, double y) {
        int type = RANDOM.nextInt(4);

        switch (type) {
            case 0:
                // Bonus de vitesse (cerises)
                return new SpeedBonus(this, x, y,
                    spriteStore.getSprite("bonus/cherries"));
            case 1:
                // Bonus de ralentissement des fantômes (fraise)
                return new SlowGhostsBonus(this, x, y,
                    spriteStore.getSprite("bonus/strawberry"));
            case 2:
                // Bonus de multiplicateur de score (orange)
                return new ScoreMultiplierBonus(this, x, y,
                    spriteStore.getSprite("bonus/orange"));
            case 3:
                // Bonus d'invincibilité (cloche)
                return new InvincibilityBonus(this, x, y,
                    spriteStore.getSprite("bonus/bell"));
            default:
                return null;
        }
    }

    /**
     * Crée un bonus rare aléatoire.
     */
    private Bonus createRareBonus(double x, double y) {
        int type = RANDOM.nextInt(3);

        switch (type) {
            case 0:
                // Pomme (bonus de vitesse amélioré)
                return new SpeedBonus(this, x, y,
                    spriteStore.getSprite("bonus/apple"));
            case 1:
                // Melon (bonus de score amélioré)
                return new ScoreMultiplierBonus(this, x, y,
                    spriteStore.getSprite("bonus/melon"));
            case 2:
                Cell wallCell = findRandomWallCell();
                if (wallCell != null) {
                    return new DoorBonus(this, x, y,
                        spriteStore.getSprite("bonus/key"),
                        wallCell.getColumn(), wallCell.getRow(), false);
                }
                return new ScoreMultiplierBonus(this, x, y,
                    spriteStore.getSprite("bonus/melon"));
            default:
                return null;
        }
    }

    /**
     * Crée un super bonus composite combinant plusieurs effets.
     */
    private Bonus createCompositeBonus(double x, double y) {
        // Créer des bonus factices pour leurs effets (sans sprites visibles)
        Sprite dummySprite = spriteStore.getSprite("bonus/cherries");

        SpeedBonus speedEffect = new SpeedBonus(this, 0, 0, dummySprite);
        InvincibilityBonus invincibilityEffect = new InvincibilityBonus(this, 0, 0, dummySprite);
        SlowGhostsBonus slowEffect = new SlowGhostsBonus(this, 0, 0, dummySprite);

        // Créer le composite avec le sprite Galaxian
        return new CompositeBonus(this, x, y,
            spriteStore.getSprite("bonus/galaxian"),
            speedEffect, invincibilityEffect, slowEffect);
    }

    /**
     * Récupère tous les fantômes de la partie.
     * @return La liste des fantômes.
     */
    public List<Ghost> getGhosts() {
        List<Ghost> ghosts = new java.util.ArrayList<>();
        for (IAnimated animated : animatedObjects) {
            if (animated instanceof Ghost) {
                ghosts.add((Ghost) animated);
            }
        }
        return ghosts;
    }

    /**
     * Trouve une cellule avec un mur de manière aléatoire.
     * @return Une cellule contenant un mur, ou null si aucune n'est trouvée.
     */
    private Cell findRandomWallCell() {
        List<Cell> wallCells = new java.util.ArrayList<>();

        // Parcourir toutes les cellules pour trouver celles avec des murs
        for (int row = 0; row < gameMap.getHeight(); row++) {
            for (int col = 0; col < gameMap.getWidth(); col++) {
                Cell cell = gameMap.getAt(row, col);
                if (cell != null && cell.getWall() != null) {
                    // Vérifier que ce n'est pas un mur de bordure (pour éviter de casser le labyrinthe)
                    if (row > 0 && row < gameMap.getHeight() - 1 &&
                        col > 0 && col < gameMap.getWidth() - 1) {
                        wallCells.add(cell);
                    }
                }
            }
        }

        // Retourner un mur aléatoire parmi ceux trouvés
        if (!wallCells.isEmpty()) {
            return wallCells.get(RANDOM.nextInt(wallCells.size()));
        }
        return null;
    }

    /**
     * Programme l'exécution d'un effet après un certain délai.
     * @param effect L'effet à exécuter (Runnable).
     * @param delayMs Le délai en millisecondes.
     */
    public void scheduleEffect(Runnable effect, long delayMs) {
        // Utilise un timer JavaFX pour exécuter l'effet après le délai
        new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(
                javafx.util.Duration.millis(delayMs),
                event -> effect.run()
            )
        ).play();
    }

    /**
     * Sauvegarde temporaire des murs ouverts (pour pouvoir les refermer).
     */
    private final java.util.Map<Cell, Wall> openedDoors = new java.util.HashMap<>();

    /**
     * Ouvre une porte en retirant le mur de la cellule spécifiée.
     * @param column Position en colonne de la cellule (coordonnée X de grille).
     * @param row Position en ligne de la cellule (coordonnée Y de grille).
     */
    public void openDoor(int column, int row) {
        if (gameMap != null) {
            Cell cell = gameMap.getAt(row, column);
            if (cell != null && cell.getWall() != null) {
                Wall wall = cell.getWall();

                if (wall.getSprite() != null) {
                    openedDoors.put(cell, wall);
                    cell.setWall(null);
                    controller.updateCell(cell);

                    System.out.println("Porte ouverte à la position (col=" + column + ", row=" + row + ")");
                } else {
                    System.out.println("Impossible d'ouvrir la porte : le mur n'a pas de sprite à (col=" + column + ", row=" + row + ")");
                }
            } else {
                System.out.println("Impossible d'ouvrir la porte : pas de mur à (col=" + column + ", row=" + row + ")");
            }
        }
    }

    /**
     * Ferme une porte en ajoutant un mur à la cellule spécifiée.
     * @param column Position en colonne de la cellule (coordonnée X de grille).
     * @param row Position en ligne de la cellule (coordonnée Y de grille).
     */
    public void closeDoor(int column, int row) {
        if (gameMap != null) {
            Cell cell = gameMap.getAt(row, column);
            if (cell != null) {
                // Récupérer le mur sauvegardé
                Wall wall = openedDoors.get(cell);
                if (wall != null && cell.getWall() == null) {
                    // Restaurer le mur uniquement si la cellule est vide et qu'on a un mur sauvegardé
                    openedDoors.remove(cell);
                    cell.setWall(wall);
                    controller.updateCell(cell);
                    System.out.println("Porte fermée à la position (col=" + column + ", row=" + row + ")");
                }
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
     * Arrête le système de spawn automatique de bonus.
     */
    private void stopBonusSpawning() {
        if (bonusSpawnTimer != null) {
            bonusSpawnTimer.stop();
            bonusSpawnTimer = null;
        }
    }

    /**
     * Termine la partie en cours.
     *
     * @param message Le message indiquant le résultat de la partie.
     */
    private void gameOver(String message) {
        animation.stop();
        stopBonusSpawning();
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

