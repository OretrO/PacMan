package fr.univartois.butinfo.r304.pacman.controller;

import fr.univartois.butinfo.r304.pacman.model.IAnimated;
import fr.univartois.butinfo.r304.pacman.model.IPacmanController;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.model.map.Cell;
import fr.univartois.butinfo.r304.pacman.model.map.GameMap;
import javafx.beans.binding.IntegerExpression;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

/**
 * Contrôleur Pac-Man pour JavaFX.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public final class PacmanController implements IPacmanController {

    /** La partie du jeu en cours. */
    private PacmanGame game;

    /** La fenêtre principale de l'application. */
    private Stage stage;

    /** Panneau contenant le fond (murs et cellules). */
    @FXML
    private GridPane backgroundPane;

    /** Panneau contenant les objets animés. */
    @FXML
    private Pane animatedPane;

    /** Label affichant les messages du jeu. */
    @FXML
    private Label message;

    /** Label affichant le score. */
    @FXML
    private Label score;

    /** Label affichant les vies. */
    @FXML
    private Label life;

    /** Indique si le jeu a démarré. */
    private boolean started = false;

    @Override
    public void setGame(PacmanGame game) {
        this.game = game;
    }

    /**
     * Associe la fenêtre principale au contrôleur et configure les listeners.
     *
     * @param stage La fenêtre principale
     */
    public void setStage(Stage stage) {
        this.stage = stage;
        addKeyListeners();
    }

    /**
     * Ajoute les listeners pour gérer les événements clavier.
     */
    private void addKeyListeners() {
        // Démarrage du jeu à la première touche
        stage.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            if (!started) {
                started = true;
                message.setVisible(false);
                reset();
                game.start();
            }
        });

        // Déplacements via flèches - le mouvement continue automatiquement
        stage.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (!started) return;
            KeyCode code = e.getCode();
            if (code == KeyCode.UP) {
                game.moveUp();
                e.consume();
            } else if (code == KeyCode.DOWN) {
                game.moveDown();
                e.consume();
            } else if (code == KeyCode.LEFT) {
                game.moveLeft();
                e.consume();
            } else if (code == KeyCode.RIGHT) {
                game.moveRight();
                e.consume();
            }
        });
    }

    @Override
    public void prepare(GameMap map) {
        createBackground(map);
    }

    /**
     * Crée le fond du jeu (murs et cellules).
     *
     * @param map La carte du jeu
     */
    private void createBackground(GameMap map) {
        backgroundPane.getChildren().clear();
        for (int row = 0; row < map.getHeight(); row++) {
            for (int col = 0; col < map.getWidth(); col++) {
                Cell cell = map.getAt(row, col);
                ImageView view = new ImageView();
                view.imageProperty().bind(cell.imageProperty());
                backgroundPane.add(view, col, row);
            }
        }
    }

    @Override
    public void bindScore(IntegerExpression scoreProperty) {
        score.textProperty().bind(scoreProperty.asString());
    }

    @Override
    public void bindLife(IntegerExpression lifeProperty) {
        life.textProperty().bind(lifeProperty.asString());
    }

    @Override
    public void addAnimated(IAnimated animated) {
        ImageView view = new ImageView();
        view.xProperty().bind(animated.xProperty());
        view.yProperty().bind(animated.yProperty());
        view.imageProperty().bind(animated.imageProperty());
        animatedPane.getChildren().add(view);

        animated.destroyedProperty().addListener((p, o, n) -> {
            if (n) {
                animatedPane.getChildren().remove(view);
            }
        });
    }

    @Override
    public void gameOver(String endMessage) {
        started = false;
        message.setVisible(true);
        message.setText(endMessage + "\nPRESS ANY KEY TO RESTART...");
    }

    @Override
    public void reset() {
        animatedPane.getChildren().clear();
    }
}