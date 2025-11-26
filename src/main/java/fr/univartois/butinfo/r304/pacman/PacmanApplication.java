/**
 * Ce logiciel est distribué à des fins éducatives.
 * Il est fourni "tel quel", sans garantie d'aucune sorte.
 * (c) 2022-2025 Romain Wallon - Université d'Artois.
 * Tous droits réservés.
 */

package fr.univartois.butinfo.r304.pacman;

import java.io.IOException;
import fr.univartois.butinfo.r304.pacman.controller.PacmanController;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.SpriteStore;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * La classe PacmanApplication est le point d'entrée de l'interface JavaFX.
 * Elle initialise la fenêtre et délègue la logique du jeu à PacmanGame.
 *
 * @author Romain Wallon
 * @version 0.1.0
 */
public final class PacmanApplication extends Application {

    /**
     * La largeur (en pixels) de la fenêtre affichant le jeu.
     */
    private static final int GAME_WIDTH = 1080;

    /**
     * La hauteur (en pixels) de la fenêtre affichant le jeu.
     */
    private static final int GAME_HEIGHT = 720;

    @Override
    public void start(Stage stage) throws IOException {
        // Chargement de la vue FXML
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("view/pacman.fxml"));
        Parent viewContent = fxmlLoader.load();
        PacmanController controller = fxmlLoader.getController();
        controller.setStage(stage);

        // Création du jeu
        // Nous ne passons plus de paramètres de carte ou de nombre de fantômes ici.
        // C'est PacmanGame qui gère cela via les niveaux (LevelFactory).
        PacmanGame game = new PacmanGame(GAME_WIDTH, GAME_HEIGHT, SpriteStore.getInstance());

        // Connexion MVC
        controller.setGame(game);
        game.setController(controller);

        // Initialisation du premier niveau
        game.prepare();

        // Affichage de la fenêtre
        Scene scene = new Scene(viewContent, GAME_WIDTH, GAME_HEIGHT);
        stage.setScene(scene);
        stage.setTitle("PacmanFX");
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}