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

        // 4. Démarrer le système de spawn automatique de bonus
        if (bonusSpawnEnabled) {
            startBonusSpawning();
        }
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

    /**
     * Ajoute des points au score du joueur en appliquant le multiplicateur actuel.
     * @param points Le nombre de points à ajouter.
     */
    public void addScore(int points) {
        int finalPoints = points * scoreMultiplier;
        this.score.set(this.score.get() + finalPoints);
    }

    public void makeGhostsVulnerable() {
        for (IAnimated animated : animatedObjects) {
            if (animated instanceof Ghost) {
                ((Ghost) animated).setState(new VulnerableState());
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
        gameOver("VOUS AVEZ ÉTÉ TUÉ !");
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

    /**
     * Récupère la carte de jeu.
     *
     * @return La carte de jeu.
     */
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

