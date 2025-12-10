module fr.univartois.butinfo.r304.pacman {
    // c. Modules JavaFX requis (transitive pour javafx.controls - point e)
    requires transitive javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // d. Processeur d'annotations pour les patrons de conception
    requires fr.univartois.dpprocessor;

    // f. Ouvrir les packages contenant des contrôleurs FXML pour l'accès réflexif
    opens fr.univartois.butinfo.r304.pacman to javafx.fxml;
    opens fr.univartois.butinfo.r304.pacman.controller to javafx.fxml;
    opens fr.univartois.butinfo.r304.pacman.view to javafx.fxml;

    // b. Exporter les packages du projet
    exports fr.univartois.butinfo.r304.pacman;
    exports fr.univartois.butinfo.r304.pacman.controller;
    exports fr.univartois.butinfo.r304.pacman.model;
    exports fr.univartois.butinfo.r304.pacman.model.animated;
    exports fr.univartois.butinfo.r304.pacman.model.factories;
    exports fr.univartois.butinfo.r304.pacman.model.map;
    exports fr.univartois.butinfo.r304.pacman.movement;
    exports fr.univartois.butinfo.r304.pacman.state;
    exports fr.univartois.butinfo.r304.pacman.view;
}
