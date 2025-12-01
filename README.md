# *Pac-Man* en JavaFX

## Description

Ce projet fournit une implémentation de base du jeu *Pac-Man* en *JavaFX*.
Pour pouvoir développer votre propre implémentation de ce projet, vous devez
en créer une **divergence** en cliquant sur le bouton `Fork` en haut à droite
de cette page.

Lorsque ce sera fait, vous pourrez inviter les membres de votre groupe en tant
que *Developer* pour vous permettre de travailler ensemble sur ce projet.

## Consignes

Vous pouvez retrouver ci-dessous les liens vers les sujets de TP vous guidant
dans le développement de votre projet :

- [Lancement du projet](https://gitlab.univ-artois.fr/enseignements-rwa/modules/but-2/r3-04/tp/-/tree/main/tp/TP03)
- [Des patrons de conception dans *Pac-Man* (1)](https://gitlab.univ-artois.fr/enseignements-rwa/modules/but-2/r3-04/tp/-/tree/main/tp/TP04)
- [Des patrons de conception dans *Pac-Man* (2)](https://gitlab.univ-artois.fr/enseignements-rwa/modules/but-2/r3-04/tp/-/tree/main/tp/TP05)
- [Des patrons de conception dans *Pac-Man* (3)](https://gitlab.univ-artois.fr/enseignements-rwa/modules/but-2/r3-04/tp/-/tree/main/tp/TP06)
- [Bonnes pratiques de la POO dans le projet *Pac-Man*](https://gitlab.univ-artois.fr/enseignements-rwa/modules/but-2/r3-04/tp/-/tree/main/tp/TP07)

## Diagramme de classes

### Vue d'ensemble de l'architecture

```plantuml
@startuml
!define LIGHTBLUE #E3F2FD
!define LIGHTGREEN #E8F5E9
!define LIGHTYELLOW #FFF9C4
!define LIGHTPINK #FCE4EC
!define LIGHTPURPLE #F3E5F5
!define LIGHTORANGE #FFF3E0

package "View Layer" LIGHTBLUE {
    [Sprites & Resources]
}

package "Controller Layer" LIGHTGREEN {
    [JavaFX Controller]
}

package "Model Layer" LIGHTYELLOW {
    package "Core Game" {
        [PacmanGame]
        [GameAnimation]
    }
    
    package "Map System" {
        [GameMap]
        [MapGenerators]
    }
    
    package "Animated Objects" {
        [Characters]
        [Collectibles]
    }
    
    package "Design Patterns" {
        [State Pattern]
        [Strategy Pattern]
        [Factory Pattern]
    }
}

[JavaFX Controller] --> [PacmanGame]
[PacmanGame] --> [Sprites & Resources]
[PacmanGame] --> [GameMap]
[PacmanGame] --> [Characters]
[PacmanGame] --> [Collectibles]
[Characters] --> [State Pattern]
[Characters] --> [Strategy Pattern]
[PacmanGame] --> [Factory Pattern]
[MapGenerators] --> [GameMap]
[Factory Pattern] --> [MapGenerators]
@enduml
```

**Cliquez sur les liens ci-dessous pour voir les diagrammes détaillés de chaque module :**

- [Module 1: Gestion des Sprites](#module-1-gestion-des-sprites)
- [Module 2: Gestion de la Carte](#module-2-gestion-de-la-carte)
- [Module 3: Moteur de Jeu](#module-3-moteur-de-jeu)
- [Module 4: Objets Animés](#module-4-objets-animés)
- [Module 5: Patron État (State)](#module-5-patron-état-state)
- [Module 6: Patron Stratégie](#module-6-patron-stratégie)
- [Module 7: Patron Fabrique Abstraite](#module-7-patron-fabrique-abstraite)
- [Module 8: Système de Bonus (Composite)](#module-8-système-de-bonus-composite)
- [Module 9: Contrôleur JavaFX](#module-9-contrôleur-javafx)

---

### Module 1: Gestion des Sprites

```plantuml
@startuml
skinparam classAttributeIconSize 0
hide empty members

package "fr.univartois.butinfo.r304.pacman.view" {
    
    abstract class Sprite {
        - imageProperty : ObjectBinding<Image>
        # Sprite(imageProperty : ObjectBinding<Image>)
        + getWidth() : int
        + getHeight() : int
        + imageProperty() : ObjectBinding<Image>
        + {abstract} destroy() : void
    }

    class StaticSprite extends Sprite {
        - StaticSprite(imageProperty : ObjectBinding<Image>)
        + {static} newInstance(image : Image) : Sprite
        + destroy() : void
    }

    class AnimatedSprite extends Sprite {
        - timeline : Timeline
        - AnimatedSprite(imageProperty : ObjectBinding<Image>, timeline : Timeline)
        + {static} newInstance(images : ObservableList<Image>, frameRate : int) : Sprite
        + destroy() : void
    }

    interface ISpriteStore {
        + {static} DEFAULT_SPRITE_SIZE : int
        + {static} DEFAULT_FRAME_RATE : int
        + {abstract} getSprite(identifier : String) : Sprite
        + getSprite(identifiers : String[]) : Sprite
        + getSprite(frameRate : int, identifiers : String[]) : Sprite
        + getSprite(identifiers : List<String>) : Sprite
        + {abstract} getSprite(frameRate : int, identifiers : List<String>) : Sprite
        + getSpriteSize() : int
    }

    class SpriteStore implements ISpriteStore {
        - {static} INSTANCE : SpriteStore
        - spriteCache : Map<String, Sprite>
        - SpriteStore()
        + {static} getInstance() : SpriteStore
        + getSprite(identifier : String) : Sprite
        + getSprite(frameRate : int, identifiers : List<String>) : Sprite
        - loadImage(name : String) : Image
    }
    
    note right of SpriteStore
        **Patron Singleton**
        Une seule instance pour 
        gérer tous les sprites
    end note
}

ISpriteStore --> Sprite : << crée >>
SpriteStore ..> StaticSprite : << crée >>
SpriteStore ..> AnimatedSprite : << crée >>

@enduml
```

---

### Module 2: Gestion de la Carte

```plantuml
@startuml
skinparam classAttributeIconSize 0
hide empty members

package "fr.univartois.butinfo.r304.pacman.model.map" {

    class GameMap {
        - height : int
        - width : int
        - cells : Cell[][]
        + GameMap(height : int, width : int)
        - init() : void
        + getHeight() : int
        + getWidth() : int
        + isOnMap(row : int, column : int) : boolean
        + getAt(row : int, column : int) : Cell
        + setAt(row : int, column : int, cell : Cell) : void
        + getEmptyCells() : List<Cell>
    }

    class Cell {
        - row : int
        - column : int
        - spriteProperty : ObjectProperty<Sprite>
        - wallProperty : ObjectProperty<Wall>
        - imageProperty : ObjectProperty<Image>
        # Cell(row : int, column : int)
        + Cell(sprite : Sprite)
        + Cell(wall : Wall)
        + getRow() : int
        + getColumn() : int
        + isEmpty() : boolean
        + getSprite() : Sprite
        + spriteProperty() : ObjectProperty<Sprite>
        + getWall() : Wall
        + wallProperty() : ObjectProperty<Wall>
        + setWall(wall : Wall) : void
        + imageProperty() : ObjectProperty<Image>
        + replaceBy(cell : Cell) : void
    }

    class Wall {
        - sprite : Sprite
        + Wall(sprite : Sprite)
        + getSprite() : Sprite
    }
    
    interface IMapGenerator {
        + {abstract} generateMap(width : int, height : int, spriteStore : ISpriteStore) : GameMap
    }
    
    class MapGenerator implements IMapGenerator {
        + generateMap(width : int, height : int, spriteStore : ISpriteStore) : GameMap
        # fillWalls(map : GameMap, spriteStore : ISpriteStore) : void
        # completeMap(map : GameMap, spriteStore : ISpriteStore) : void
    }
    
    class Map1 extends MapGenerator {
        + generateMap(width : int, height : int, spriteStore : ISpriteStore) : GameMap
    }
    
    class Map2 extends MapGenerator {
        + generateMap(width : int, height : int, spriteStore : ISpriteStore) : GameMap
    }
    
    class Map3 extends MapGenerator {
        + generateMap(width : int, height : int, spriteStore : ISpriteStore) : GameMap
    }
    
    class Map4 extends MapGenerator {
        + generateMap(width : int, height : int, spriteStore : ISpriteStore) : GameMap
    }
    
    note right of IMapGenerator
        **Patron Stratégie**
        Différentes stratégies
        de génération de carte
    end note
}

GameMap *-- "*" Cell
Cell o-- "0..1" Wall
Cell o-- "0..1" Sprite
Wall o-- "1" Sprite
IMapGenerator ..> GameMap : << crée >>

@enduml
```

---

### Module 3: Moteur de Jeu

```plantuml
@startuml
skinparam classAttributeIconSize 0

package "fr.univartois.butinfo.r304.pacman.model" {

    class PacmanGame {
        + {static} RANDOM : Random
        + {static} DEFAULT_SPEED : int
        - width : int
        - height : int
        - spriteStore : ISpriteStore
        - gameMap : GameMap
        - player : PacMan
        - ghosts : List<Ghost>
        - currentLevel : int
        - levelFactory : GameLevelFactory
        - nbGums : int
        - score : IntegerProperty
        - lives : IntegerProperty
        - movingObjects : List<IAnimated>
        - animatedObjects : List<IAnimated>
        - animation : GameAnimation
        - controller : IPacmanController
        - scheduledEffects : List<ScheduledEffect>
        + PacmanGame(width : int, height : int, spriteStore : ISpriteStore, level : int)
        + setController(controller : IPacmanController) : void
        + prepare() : void
        + start() : void
        + restart() : void
        + moveUp() : void
        + moveRight() : void
        + moveDown() : void
        + moveLeft() : void
        + stopMoving() : void
        + pacGumEaten(gum : IAnimated) : void
        + makeGhostsVulnerable() : void
        + playerIsDead() : void
        + scheduleEffect(effect : Runnable, delay : long) : void
        + getGhosts() : List<Ghost>
        + openDoor(row : int, column : int) : void
        - gameOver(message : String) : void
        - checkVictory() : void
        - nextLevel() : void
    }

    interface IPacmanController {
        + {abstract} setGame(game : PacmanGame) : void
        + {abstract} prepare(map : GameMap) : void
        + {abstract} bindScore(scoreProperty : IntegerExpression) : void
        + {abstract} bindLife(lifeProperty : IntegerExpression) : void
        + {abstract} addAnimated(movable : IAnimated) : void
        + {abstract} gameOver(endMessage : String) : void
        + {abstract} reset() : void
    }

    class GameAnimation {
        - previousTimestamp : long
        - movingObjects : List<IAnimated>
        - animatedObjects : List<IAnimated>
        + GameAnimation(movingObjects : List<IAnimated>, animatedObjects : List<IAnimated>)
        + start() : void
        + handle(now : long) : void
        - updateObjects(delta : long) : void
        - checkCollisions() : void
    }
}

PacmanGame o-- "1" ISpriteStore
PacmanGame o-- "1" GameMap
PacmanGame o-- "*" IAnimated
PacmanGame o-- "1" GameAnimation
PacmanGame o-- "1" IPacmanController
PacmanGame o-- "1" GameLevelFactory
GameAnimation o-- "*" IAnimated

@enduml
```

---

### Module 4: Objets Animés

```plantuml
@startuml
skinparam classAttributeIconSize 0
hide empty members

package "fr.univartois.butinfo.r304.pacman.model" {
    
    interface IAnimated {
        + {abstract} getWidth() : int
        + {abstract} getHeight() : int
        + {abstract} setX(xPosition : double) : void
        + {abstract} getX() : int
        + {abstract} xProperty() : DoubleProperty
        + {abstract} setY(yPosition : double) : void
        + {abstract} getY() : int
        + {abstract} yProperty() : DoubleProperty
        + {abstract} setHorizontalSpeed(speed : double) : void
        + {abstract} getHorizontalSpeed() : double
        + {abstract} setVerticalSpeed(speed : double) : void
        + {abstract} getVerticalSpeed() : double
        + {abstract} setSprite(sprite : Sprite) : void
        + {abstract} getSprite() : Sprite
        + {abstract} spriteProperty() : ObjectProperty<Sprite>
        + {abstract} imageProperty() : ObjectProperty<Image>
        + {abstract} setDestroyed(destroyed : boolean) : void
        + {abstract} isDestroyed() : boolean
        + {abstract} destroyedProperty() : BooleanProperty
        + {abstract} onCreation() : void
        + {abstract} onSpawn() : void
        + {abstract} onStep(timeDelta : long) : boolean
        + {abstract} isCollidingWith(other : IAnimated) : boolean
        + {abstract} onCollisionWith(other : IAnimated) : void
        + {abstract} onCollisionWithPacMan(pacMan : PacMan) : void
        + {abstract} onCollisionWithGhost(ghost : Ghost) : void
        + {abstract} onCollisionWithPacGum(pacGum : PacGum) : void
        + {abstract} onCollisionWithMegaPacGum(megaPacGum : MegaPacGum) : void
        + {abstract} onCollisionWithBonus(bonus : Bonus) : void
        + {abstract} onDespawn() : void
        + {abstract} onDestruction() : void
        + {abstract} self() : IAnimated
    }
    
    class PacmanGame
}

package "fr.univartois.butinfo.r304.pacman.model.animated" {

    abstract class AbstractAnimated implements IAnimated {
        - {static} MARGIN : int
        # game : PacmanGame
        # xPosition : DoubleProperty
        # yPosition : DoubleProperty
        # horizontalSpeed : double
        # verticalSpeed : double
        # destroyed : BooleanProperty
        # sprite : ObjectProperty<Sprite>
        # image : ObjectProperty<Image>
        # AbstractAnimated(game : PacmanGame, xPosition : double, yPosition : double, sprite : Sprite)
    }

    class PacMan extends AbstractAnimated {
        - lives : IntegerProperty
        - invincibilityTimer : long
        - currentDirection : int
        - desiredDirection : int
        - targetX : double
        - targetY : double
        + PacMan(game : PacmanGame, xPosition : double, yPosition : double, sprite : Sprite)
        + getLives() : int
        + livesProperty() : IntegerProperty
        + loseLife() : void
        + isInvincible() : boolean
        + onCollisionWithPacGum(pacGum : PacGum) : void
        + onCollisionWithMegaPacGum(megaPacGum : MegaPacGum) : void
        + onCollisionWithGhost(ghost : Ghost) : void
        + onCollisionWithBonus(bonus : Bonus) : void
    }

    class Ghost extends AbstractAnimated {
        + {static} enum CouleurFantome
        - couleur : CouleurFantome
        - originX : double
        - originY : double
        - movementStrategy : GhostMovementStrategy
        - defaultMovementStrategy : GhostMovementStrategy
        - state : IGhostState
        + Ghost(game : PacmanGame, xPosition : double, yPosition : double, sprite : Sprite, couleur : CouleurFantome, strategy : GhostMovementStrategy)
        + getCouleur() : CouleurFantome
        + getState() : IGhostState
        + setState(state : IGhostState) : void
        + setMovementStrategy(strategy : GhostMovementStrategy) : void
        + getMovementStrategy() : GhostMovementStrategy
        + getDefaultMovementStrategy() : GhostMovementStrategy
        + returnToOrigin() : void
        + onCollisionWithPacMan(pacMan : PacMan) : void
    }

    class PacGum extends AbstractAnimated {
        + PacGum(game : PacmanGame, xPosition : double, yPosition : double, sprite : Sprite)
        + onCollisionWithPacMan(pacMan : PacMan) : void
    }

    class MegaPacGum extends AbstractAnimated {
        + MegaPacGum(game : PacmanGame, xPosition : double, yPosition : double, sprite : Sprite)
        + onCollisionWithPacMan(pacMan : PacMan) : void
    }
    
    abstract class Bonus extends AbstractAnimated
}

package "fr.univartois.butinfo.r304.pacman.view" {
    class Sprite
}

package "fr.univartois.butinfo.r304.pacman.state" {
    interface IGhostState
}

package "fr.univartois.butinfo.r304.pacman.model.animated" as strategies {
    interface GhostMovementStrategy
}

AbstractAnimated o-- "1" PacmanGame
AbstractAnimated o-- "1" Sprite
Ghost o-- "1" IGhostState
Ghost o-- "1" GhostMovementStrategy

note right of IAnimated
    **Double Dispatch Pattern**
    Permet la gestion spécifique
    des collisions entre objets
end note

@enduml
```

---

### Module 5: Patron État (State)

```plantuml
@startuml
skinparam classAttributeIconSize 0

package "fr.univartois.butinfo.r304.pacman.state" {

    interface IGhostState {
        + {abstract} onCollisionWithPacMan(ghost : Ghost, pacman : PacMan) : void
        + {abstract} onStep(ghost : Ghost, timeDelta : long) : void
        + {abstract} onEnterState(ghost : Ghost) : void
    }

    class InvulnerableState implements IGhostState {
        - {static} INSTANCE : InvulnerableState
        - InvulnerableState()
        + {static} getInstance() : InvulnerableState
        + onCollisionWithPacMan(ghost : Ghost, pacman : PacMan) : void
        + onStep(ghost : Ghost, timeDelta : long) : void
        + onEnterState(ghost : Ghost) : void
    }

    class VulnerableState implements IGhostState {
        - {static} INSTANCE : VulnerableState
        - {static} VULNERABLE_DURATION : long
        - vulnerableTimer : long
        - VulnerableState()
        + {static} getInstance() : VulnerableState
        + onCollisionWithPacMan(ghost : Ghost, pacman : PacMan) : void
        + onStep(ghost : Ghost, timeDelta : long) : void
        + onEnterState(ghost : Ghost) : void
    }

    class EndingVulnerabilityState implements IGhostState {
        - {static} INSTANCE : EndingVulnerabilityState
        - {static} ENDING_DURATION : long
        - endingTimer : long
        - EndingVulnerabilityState()
        + {static} getInstance() : EndingVulnerabilityState
        + onCollisionWithPacMan(ghost : Ghost, pacman : PacMan) : void
        + onStep(ghost : Ghost, timeDelta : long) : void
        + onEnterState(ghost : Ghost) : void
    }

    class FleeingState implements IGhostState {
        - {static} INSTANCE : FleeingState
        - FleeingState()
        + {static} getInstance() : FleeingState
        + onCollisionWithPacMan(ghost : Ghost, pacman : PacMan) : void
        + onStep(ghost : Ghost, timeDelta : long) : void
        + onEnterState(ghost : Ghost) : void
    }
}

package "fr.univartois.butinfo.r304.pacman.model.animated" {
    class Ghost {
        - state : IGhostState
        + setState(state : IGhostState) : void
        + getState() : IGhostState
    }
}

Ghost o-- "1" IGhostState
IGhostState ..> Ghost : << modifie >>

note top of IGhostState
    **Patron State (État)**
    Les fantômes changent de comportement
    selon leur état:
    - Invulnérable (normal)
    - Vulnérable (mangeable)
    - Fin de vulnérabilité (clignotant)
    - En fuite (retour à l'origine)
end note

note right of InvulnerableState
    **Patron Singleton**
    Une seule instance par état
end note

@enduml
```

---

### Module 6: Patron Stratégie

```plantuml
@startuml
skinparam classAttributeIconSize 0

package "fr.univartois.butinfo.r304.pacman.model.animated" {

    interface GhostMovementStrategy {
        + {abstract} chooseDirection(ghost : Ghost) : void
    }

    class ChaserMovementStrategy implements GhostMovementStrategy {
        + chooseDirection(ghost : Ghost) : void
    }

    class AmbusherMovementStrategy implements GhostMovementStrategy {
        - AMBUSH_DISTANCE : int
        + chooseDirection(ghost : Ghost) : void
    }

    class PatrolMovementStrategy implements GhostMovementStrategy {
        - targetRow : int
        - targetColumn : int
        + PatrolMovementStrategy(targetRow : int, targetColumn : int)
        + chooseDirection(ghost : Ghost) : void
    }

    class RandomMovementStrategy implements GhostMovementStrategy {
        + chooseDirection(ghost : Ghost) : void
    }

    class CompositeMovementStrategy implements GhostMovementStrategy {
        - strategies : List<GhostMovementStrategy>
        + CompositeMovementStrategy(strategies : GhostMovementStrategy...)
        + addStrategy(strategy : GhostMovementStrategy) : void
        + chooseDirection(ghost : Ghost) : void
    }
    
    class Ghost {
        - movementStrategy : GhostMovementStrategy
        - defaultMovementStrategy : GhostMovementStrategy
        + setMovementStrategy(strategy : GhostMovementStrategy) : void
        + getMovementStrategy() : GhostMovementStrategy
    }
}

package "fr.univartois.butinfo.r304.pacman.movement" {
    class FleeStrategy implements GhostMovementStrategy {
        + chooseDirection(ghost : Ghost) : void
    }
    
    class GoToOriginStrategy implements GhostMovementStrategy {
        + chooseDirection(ghost : Ghost) : void
    }
}

Ghost o-- "1" GhostMovementStrategy
CompositeMovementStrategy o-- "*" GhostMovementStrategy

note top of GhostMovementStrategy
    **Patron Stratégie**
    Différentes stratégies de déplacement
    pour les fantômes:
    - Chasseur (poursuit Pac-Man)
    - Embuscade (anticipe la position)
    - Patrouille (zone définie)
    - Aléatoire
    - Fuite (s'éloigne de Pac-Man)
    - Retour à l'origine
end note

note right of CompositeMovementStrategy
    **Patron Composite**
    Combine plusieurs stratégies
end note

@enduml
```

---

### Module 7: Patron Fabrique Abstraite

```plantuml
@startuml
skinparam classAttributeIconSize 0

package "fr.univartois.butinfo.r304.pacman.model.factories" {

    interface GameLevelFactory {
        + {abstract} createMap(width : int, height : int, spriteStore : ISpriteStore) : GameMap
        + {abstract} createGhosts(game : PacmanGame) : List<Ghost>
        + {abstract} createBonuses(game : PacmanGame, map : GameMap) : void
        + {abstract} spawnRandomBonus(game : PacmanGame) : void
    }

    class Level1Factory implements GameLevelFactory {
        + createMap(width : int, height : int, spriteStore : ISpriteStore) : GameMap
        + createGhosts(game : PacmanGame) : List<Ghost>
        + createBonuses(game : PacmanGame, map : GameMap) : void
        + spawnRandomBonus(game : PacmanGame) : void
    }

    class Level2Factory implements GameLevelFactory {
        + createMap(width : int, height : int, spriteStore : ISpriteStore) : GameMap
        + createGhosts(game : PacmanGame) : List<Ghost>
        + createBonuses(game : PacmanGame, map : GameMap) : void
        + spawnRandomBonus(game : PacmanGame) : void
    }

    class Level3Factory implements GameLevelFactory {
        + createMap(width : int, height : int, spriteStore : ISpriteStore) : GameMap
        + createGhosts(game : PacmanGame) : List<Ghost>
        + createBonuses(game : PacmanGame, map : GameMap) : void
        + spawnRandomBonus(game : PacmanGame) : void
    }
}

package "fr.univartois.butinfo.r304.pacman.model" {
    class PacmanGame {
        - levelFactory : GameLevelFactory
        - currentLevel : int
        + PacmanGame(width : int, height : int, spriteStore : ISpriteStore, level : int)
    }
}

PacmanGame o-- "1" GameLevelFactory
GameLevelFactory ..> GameMap : << crée >>
GameLevelFactory ..> Ghost : << crée >>
GameLevelFactory ..> PacGum : << crée >>
GameLevelFactory ..> MegaPacGum : << crée >>
GameLevelFactory ..> Bonus : << crée >>

note top of GameLevelFactory
    **Patron Fabrique Abstraite (Abstract Factory)**
    Chaque niveau définit:
    - La carte (labyrinthe)
    - Le nombre et type de fantômes
    - Les bonus initiaux (gommes)
    - Les bonus aléatoires périodiques
    
    Cela permet de créer facilement
    de nouveaux niveaux avec des
    configurations différentes.
end note

@enduml
```

---

### Module 8: Système de Bonus (Composite)

```plantuml
@startuml
skinparam classAttributeIconSize 0

package "fr.univartois.butinfo.r304.pacman.model.animated" {

    abstract class Bonus extends AbstractAnimated {
        # {static} DEFAULT_DURATION : long
        # Bonus(game : PacmanGame, xPosition : double, yPosition : double, sprite : Sprite)
        + onCollisionWithPacMan(pacMan : PacMan) : void
        # {abstract} applyEffect(pacMan : PacMan) : void
        + applyEffectPublic(pacMan : PacMan) : void
    }

    class SpeedBonus extends Bonus {
        - {static} SPEED_MULTIPLIER : double
        - {static} SPEED_BONUS_DURATION : long
        + SpeedBonus(game : PacmanGame, xPosition : double, yPosition : double, sprite : Sprite)
        # applyEffect(pacMan : PacMan) : void
    }

    class SlowGhostsBonus extends Bonus {
        - {static} GHOST_SPEED_MULTIPLIER : double
        - {static} SLOW_GHOSTS_DURATION : long
        + SlowGhostsBonus(game : PacmanGame, xPosition : double, yPosition : double, sprite : Sprite)
        # applyEffect(pacMan : PacMan) : void
    }

    class ScoreMultiplierBonus extends Bonus {
        - {static} SCORE_MULTIPLIER : int
        - {static} MULTIPLIER_DURATION : long
        + ScoreMultiplierBonus(game : PacmanGame, xPosition : double, yPosition : double, sprite : Sprite)
        # applyEffect(pacMan : PacMan) : void
    }

    class InvincibilityBonus extends Bonus {
        - {static} INVINCIBILITY_DURATION : long
        + InvincibilityBonus(game : PacmanGame, xPosition : double, yPosition : double, sprite : Sprite)
        # applyEffect(pacMan : PacMan) : void
    }

    class DoorBonus extends Bonus {
        + DoorBonus(game : PacmanGame, xPosition : double, yPosition : double, sprite : Sprite)
        # applyEffect(pacMan : PacMan) : void
    }

    class CompositeBonus extends Bonus {
        - bonuses : List<Bonus>
        + CompositeBonus(game : PacmanGame, xPosition : double, yPosition : double, sprite : Sprite, bonuses : Bonus...)
        + addBonus(bonus : Bonus) : void
        + removeBonus(bonus : Bonus) : void
        # applyEffect(pacMan : PacMan) : void
    }
}

CompositeBonus o-- "*" Bonus

note top of Bonus
    **Patron Template Method**
    La méthode applyEffect() définit
    l'effet spécifique de chaque bonus
end note

note bottom of CompositeBonus
    **Patron Composite**
    Permet de combiner plusieurs
    bonus en un seul super-bonus
    qui applique tous les effets
end note

note right of SpeedBonus
    Augmente la vitesse
    de Pac-Man pendant 7s
end note

note right of SlowGhostsBonus
    Ralentit tous les
    fantômes pendant 8s
end note

note right of ScoreMultiplierBonus
    Double les points
    pendant 10s
end note

note right of InvincibilityBonus
    Rend Pac-Man invincible
    pendant 10s
end note

note right of DoorBonus
    Ouvre un passage secret
    dans un mur
end note

@enduml
```

---

### Module 9: Contrôleur JavaFX

```plantuml
@startuml
skinparam classAttributeIconSize 0

package "fr.univartois.butinfo.r304.pacman.controller" {

    class PacmanController implements IPacmanController {
        - game : PacmanGame
        - stage : Stage
        - backgroundPane : GridPane
        - animatedPane : Pane
        - message : Label
        - score : Label
        - life : Label
        - started : boolean
        + setGame(game : PacmanGame) : void
        + setStage(stage : Stage) : void
        - addKeyListeners() : void
        + prepare(map : GameMap) : void
        - createBackground(map : GameMap) : void
        + bindScore(scoreProperty : IntegerExpression) : void
        + bindLife(lifeProperty : IntegerExpression) : void
        + addAnimated(animated : IAnimated) : void
        + gameOver(endMessage : String) : void
        + reset() : void
    }
}

package "fr.univartois.butinfo.r304.pacman" {
    class PacmanApplication {
        + start(stage : Stage) : void
        + {static} main(args : String[]) : void
    }
}

PacmanController o-- "1" PacmanGame
PacmanApplication ..> PacmanController : << utilise >>
PacmanApplication ..> PacmanGame : << crée >>

note right of PacmanController
    **Contrôleur MVC**
    Gère l'interface JavaFX:
    - Affichage de la carte
    - Affichage des objets animés
    - Gestion des entrées clavier
    - Mise à jour du score et des vies
end note

@enduml
```

---

### Diagramme de séquence: Gestion d'une collision avec un bonus

```plantuml
@startuml
actor Joueur
participant GameAnimation
participant PacMan
participant Bonus
participant PacmanGame

Joueur -> PacMan : Déplacement
GameAnimation -> GameAnimation : checkCollisions()
GameAnimation -> PacMan : isCollidingWith(bonus)
PacMan --> GameAnimation : true

GameAnimation -> PacMan : onCollisionWith(bonus)
PacMan -> Bonus : onCollisionWithPacMan(this)
Bonus -> Bonus : setDestroyed(true)
Bonus -> Bonus : applyEffect(pacMan)
alt SpeedBonus
    Bonus -> PacMan : setHorizontalSpeed(speed * 1.5)
    Bonus -> PacmanGame : scheduleEffect(restore, 7000ms)
else SlowGhostsBonus
    Bonus -> PacmanGame : getGhosts()
    PacmanGame --> Bonus : List<Ghost>
    loop pour chaque Ghost
        Bonus -> Ghost : setSpeed(speed * 0.5)
    end
    Bonus -> PacmanGame : scheduleEffect(restore, 8000ms)
else CompositeBonus
    loop pour chaque bonus contenu
        Bonus -> Bonus : applyEffectPublic(pacMan)
    end
end

@enduml
```

## Tâches réalisées

### Jalon n°1 - TP n°3

| Fonctionnalité                             | Terminée ? | Auteur(s)       |
| ------------------------------------------ |------------|-----------------|
| Gestion des collisions spécifiques         | x          | Matheo Kmieciak |
| Représentation des pac-gommes              | x          | Tristan bras    |
| Représentation de Pac-Man                  | x          | Matheo Kmieciak |
| Intégration de Pac-Man dans la partie      | x          | Matheo Kmieciak |
| Représentation des fantômes                | x          | Tristan Bras    |
| Intégration des fantômes dans la partie    | x          | Nathan Plouvin  |
| Création de la carte du jeu                | x          | Nathan Plouvin  |
| Ajout des pac-gommes sur la carte          | x          | tristan Bras    |

### Jalon n°2 - TP n°4

| Fonctionnalité                             | Patron de Conception ? | Terminée ? | Auteur(s)      |
| ------------------------------------------ |------------------------|------------|----------------|
| Variantes de génération de labyrinthe      | Stratégie              | x          | Nathan Plouvin |
| Complétion d'un labyrinthe existant        | Stratégie              | x          | Nathan Plouvin |
| Variantes de déplacement pour les fantômes | Stratégie              | x          |    Matheo Kmieciak             |

### Jalon n°3 - TP n°5

| Fonctionnalité                             | Patron de Conception ? | Terminée ? | Auteur(s)       |
| ------------------------------------------ |------------------------|------------|-----------------|
| Pac-Man vulnérable                         | state                  | x          |    Tristan Bras               |
| Pac-Man invulnérable                       | state                  | x          |     Tristan Bras              |
| Fantômes vulnérables                       | state                  | x          |     Matheo Kmieciak             |
| Fantômes fuyants                           | state                  | x          |     Matheo Kmieciak             |
| Fantômes presque invulnérables             | state                  | x          |     Matheo Kmieciak             |
| Fantômes invulnérables                     | state                  | x          |      Matheo Kmieciak            |
| Réutilisation des fantômes existants       | state                  | x          | Matheo Kmieciak |
| Ajout des méga-gommes                      | aucun                  | x          | Nathan Plouvin  |

### Jalon n°4 - TP n°6

| Fonctionnalité                                       | Patron de Conception ? | Terminée ? | Auteur(s)      |
| ---------------------------------------------------- |------------------------|------------|----------------|
| Définition d'un seul `SpriteStore`                   | singleton              | x          | Nathan Plouvin |
| Définition d'une seule instance quand c'est possible | singleton              | x          | Nathan Plouvin |
| Ajout des bonus (préciser lesquels)                  | composite              | x          | Tristan Bras   |
| Ajout des bonus multiples                            | composite              | x          | Tristan Bras   |
| Gestion des différents niveaux                       | abstract factory       | x          | Matheo Kmieciak |


### Jalon n°5 - TP n°7

| Fonctionnalité                         | Patron de Conception ? | Terminée ? | Auteur(s) |
|----------------------------------------|------------------------|------------|-----------|
| Correction des avertissements          |                        |            |           |
| Correction des défauts sur *SonarQube* |                        |            |           |
| Rangement des classes en paquetages    |                        |            |           |
| Modularisation du projet               |                        |            |           |
| Diagrammes de classes et de séquence   |                        | x          | Tristan   |
