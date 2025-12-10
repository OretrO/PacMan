/**
 * Module de l'application Pac-Man.
 */
module fr.univartois.butinfo.r304.pacman {
    // Modules JavaFX requis
    requires transitive javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // Processeur d'annotations pour les patrons de conception
    requires fr.univartois.dpprocessor;

    // Export des packages publics de l'application
    exports fr.univartois.butinfo.r304.pacman;
    exports fr.univartois.butinfo.r304.pacman.controller;
    exports fr.univartois.butinfo.r304.pacman.model;
    exports fr.univartois.butinfo.r304.pacman.model.animated;
    exports fr.univartois.butinfo.r304.pacman.model.factories;
    exports fr.univartois.butinfo.r304.pacman.model.map;
    exports fr.univartois.butinfo.r304.pacman.view;
    exports fr.univartois.butinfo.r304.pacman.movement;
    exports fr.univartois.butinfo.r304.pacman.state;

    // Ouverture du package controller à JavaFX pour l'injection FXML
    opens fr.univartois.butinfo.r304.pacman.controller to javafx.fxml;
}

