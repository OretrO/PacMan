package fr.univartois.butinfo.r304.pacman;

import java.io.IOException;
import fr.univartois.butinfo.r304.pacman.controller.PacmanController;
import fr.univartois.butinfo.r304.pacman.model.PacmanGame;
import fr.univartois.butinfo.r304.pacman.view.ISpriteStore;
import fr.univartois.butinfo.r304.pacman.view.SpriteStore;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Point d'entrée principal de l'application Pac-Man.
 */
public final class PacmanApplication extends Application {

    private static final int GAME_WIDTH = 1080;
    private static final int GAME_HEIGHT = 720;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("view/pacman.fxml"));
        Parent viewContent = fxmlLoader.load();
        PacmanController controller = fxmlLoader.getController();
        controller.setStage(stage);

        // TODO: Remplacer par SpriteStore.getInstance() quand votre collègue aura fini le Singleton.
        ISpriteStore spriteStore = new SpriteStore();

        // Création du jeu. Notez qu'on ne passe plus le nombre de fantômes ni le générateur de carte ici,
        // car tout est maintenant géré dynamiquement par les Fabriques de Niveaux (GameLevelFactory).
        PacmanGame game = new PacmanGame(GAME_WIDTH, GAME_HEIGHT, spriteStore);

        controller.setGame(game);
        game.setController(controller);

        try {
            game.prepare();
        } catch (Exception e) {
            System.err.println("⚠️ Erreur lors de l'initialisation du jeu : " + e.getMessage());
            e.printStackTrace();
        }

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