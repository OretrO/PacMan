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
 * La classe PacmanController fournit le contrôleur permettant de jouer au jeu
 * Pac-Man dans une interface JavaFX.
 */
public final class PacmanController implements IPacmanController {

    private PacmanGame game;
    private Stage stage;

    @FXML private GridPane backgroundPane;
    @FXML private Pane animatedPane;
    @FXML private Label message;
    @FXML private Label score;
    @FXML private Label life;

    private boolean started = false;

    @Override
    public void setGame(PacmanGame game) {
        this.game = game;
        if (message != null) {
            message.setText("CHOISISSEZ VOTRE NIVEAU :\nAPPUI SUR F1, F2 OU F3");
        }
    }

    public void setStage(Stage stage) {
        this.stage = stage;
        addKeyListeners();
    }

    private void addKeyListeners() {
        stage.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (!started) {
                // Sélection du niveau
                if (e.getCode() == KeyCode.F1) startGameWithLevel(1);
                else if (e.getCode() == KeyCode.F2) startGameWithLevel(2);
                else if (e.getCode() == KeyCode.F3) startGameWithLevel(3);
            } else {
                // Jeu
                if (e.getCode() == KeyCode.UP) game.moveUp();
                else if (e.getCode() == KeyCode.LEFT) game.moveLeft();
                else if (e.getCode() == KeyCode.DOWN) game.moveDown();
                else if (e.getCode() == KeyCode.RIGHT) game.moveRight();
            }
        });
    }

    private void startGameWithLevel(int level) {
        game.startSpecificLevel(level);
        started = true;
        message.setVisible(false);
        game.start();
    }

    @Override
    public void prepare(GameMap map) {
        createBackground(map);
    }

    private void createBackground(GameMap map) {
        backgroundPane.getChildren().clear();
        for (int row = 0; row < map.getHeight(); row++) {
            for (int column = 0; column < map.getWidth(); column++) {
                Cell cell = map.getAt(row, column);
                ImageView view = new ImageView();
                view.imageProperty().bind(cell.imageProperty());
                backgroundPane.add(view, column, row);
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
        view.rotateProperty().bind(animated.rotateProperty());
        animatedPane.getChildren().add(view);
        view.imageProperty().bind(animated.imageProperty());

        animated.destroyedProperty().addListener((p, o, n) -> {
            if (n == Boolean.TRUE) animatedPane.getChildren().remove(view);
        });
    }

    @Override
    public void gameOver(String endMessage) {
        started = false;
        message.setVisible(true);
        message.setText(endMessage + "\nAPPUYEZ SUR F1, F2 OU F3 POUR REJOUER");
    }

    @Override
    public void reset() {
        animatedPane.getChildren().clear();
    }

    @Override
    public void updateCell(Cell cell) {
        // On pourrait forcer un rafraîchissement visuel ici si le binding ne suffit pas
        // Mais normalement le binding dans createBackground gère cela.
        // Cette méthode est présente pour satisfaire les besoins des bonus de porte.
    }
}