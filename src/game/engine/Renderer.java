package game.engine;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import game.entities.Direction;
import game.entities.Entity;
import game.entities.Player;
import game.entities.FlyingAssassin;
import game.entities.FloorFollowingThief;
import game.entities.SmartThief;
import game.items.*;
import game.level.Colour;
import game.level.Tile;
import game.level.Level;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Handles the rendering of game elements including tiles, entities and items.
 * Manages the animations for entities and items.
 *
 * @author Basel Dahach
 */
public class Renderer {
    private static final int SPRITE_WIDTH = 15;
    private static final int SPRITE_HEIGHT = 16;
    private static final int DOOR_WIDTH = 16;
    private static final int DOOR_HEIGHT = 25;
    private static final int LEVER_WIDTH = 15;
    private static final int LEVER_HEIGHT = 16;
    private static final int GATE_WIDTH = 50;
    private static final int GATE_HEIGHT = 50;
    private static final int BOMB_WIDTH = 15;
    private static final int BOMB_HEIGHT = 16;
    private static final int EXPLOSION_WIDTH = 40;
    private static final int EXPLOSION_HEIGHT = 33;
    private static final int EXPLOSION_FRAMES = 9;
    private static final int PLAYER_IDLE_THRESHOLD = 10;
    private static final int PLAYER_GRACE_PERIOD = 10;
    private static final int ENEMY_IDLE_THRESHOLD = 60;
    private static final int ENEMY_GRACE_PERIOD = 60;
    private static final int STANDING_FRAME = 0;
    private static final int ANIMATION_SPEED = 15;
    private static final int EXPLOSION_ANIMATION_SPEED = 8;
    public static final int MUTE_WIDTH_HEIGHT = 50;
    public static final int MUTE_WIDTH = 30;
    public static final int CLOCK_15 = 15;
    public static final int CLOCK_20 = 20;
    public static final int CLOCK_30 = 30;
    public static final int TWO_FRAMES = 2;
    public static final int FOUR_FRAMES = 4;
    public static final int COUNTDOWN_3 = 3;
    public static final int COUNTDOWN_2 = 2;
    public static final int COUNTDOWN_1 = 1;
    public static final double SCALE_OF_COLLECTABLES = 0.6;
    public static final String RED_HEX = "#E50000";
    public static final String YELLOW_HEX = "#FFD800";
    public static final String GREEN_HEX = "#37B700";
    public static final String CYAN_HEX = "#3DAEFF";
    public static final String BLUE_HEX = "#0026FF";
    public static final String MAGENTA_HEX = "#ED2BFF";
    public static final double TILE_DIMENSION_DIVIDED_BY = 2.0;
    public static final int SPRITESHEET_COLUMNS = 4;
    public static final int ROTATE_LEFT = -90;
    public static final int ROTATE_LEFT_270 = -270;
    public static final int ROTATE_180 = 180;
    public static final String PLAYER_SPRITESHEET_PATH
            = "/assets/entities/player_spritesheet.png";
    public static final String FLYINGASSASSIN_SPRITESHEET_PATH
            = "/assets/entities/flyingassassin_spritesheet.png";
    public static final String FLOORTHIEF_SPRITESHEET_PATH
            = "/assets/entities/floorthief_spritesheet.png";
    public static final String SMARTTHIEF_SPRITESHEET_PATH
            = "/assets/entities/smartthief_spritesheet.png";
    public static final String ITEMS_PATH = "/assets/items/";
    public static final String SPRITESHEET_PNG = "_spritesheet.png";
    public static final String CLOCK_SPRITESHEET_PATH
            = "/assets/items/clock_spritesheet.png";
    public static final String DOOR_SPRITESHEET_PATH
            = "/assets/items/door_spritesheet.png";
    public static final String GATE_SPRITESHEET_PATH
            = "/assets/items/gate_spritesheet.png";
    public static final String LEVER_SPRITESHEET_PATH
            = "/assets/items/lever_spritesheet.png";
    public static final String MUTE_ICON_PATH = "/assets/mute.png";
    public static final String MUTE_CSS_STYLE = "-fx-cursor: hand;";

    private final int tileSize;
    private final Map<Entity, EntityAnimationState> entityAnimations
            = new HashMap<>();
    private final Map<Item, ItemAnimationState> itemAnimations
            = new HashMap<>();
    private final Map<Bomb, BombExplosionState> explosionStates
            = new HashMap<>();
    private final Image tileImage;
    private final Image explosionSheet;
    private final Image bombSheet;

    /**
     * Tracks animation state for bomb explosions.
     */
    private static class BombExplosionState {
        private int frame = 0;
        private int counter = 0;

        /**
         * Updates the explosion animation frame.
         */
        void update() {
            counter++;
            if (counter >= EXPLOSION_ANIMATION_SPEED) {
                counter = 0;
                if (frame < EXPLOSION_FRAMES - 1) {
                    frame++;
                }
            }
        }
    }

    /**
     * Tracks the animation state for entities.
     */
    private static class EntityAnimationState {
        private Image[][] sprites;
        private int currentFrame = 0;
        private int animationCounter = 0;
        private int idleCounter;
        private int movementGracePeriod = 0;
        private boolean isMoving = false;
        private int lastX;
        private int lastY;
        private final int idleThreshold;
        private final int gracePeriod;

        /**
         * Constructs an entityAnimationState.
         * @param spriteSheetPath path to the sprite sheet
         * @param initialPosition initial position of the entity
         * @param idleThreshold frames before idle animation starts
         * @param gracePeriod grace period for movement detection
         */
        EntityAnimationState(String spriteSheetPath, Coord initialPosition,
                             int idleThreshold, int gracePeriod) {
            this.lastX = initialPosition.getX();
            this.lastY = initialPosition.getY();
            this.idleThreshold = idleThreshold;
            this.gracePeriod = gracePeriod;
            this.idleCounter = idleThreshold;
            loadSpriteSheet(spriteSheetPath);
        }

        /**
         * Loads the sprite sheet from the given path.
         * @param spriteSheetPath path to the sprite sheet
         */
        void loadSpriteSheet(String spriteSheetPath) {
            Image spriteSheet = new Image(spriteSheetPath);
            sprites = new Image[4][FOUR_FRAMES];
            PixelReader reader = spriteSheet.getPixelReader();

            for (int col = 0; col < SPRITESHEET_COLUMNS; col++) {
                for (int row = 0; row < FOUR_FRAMES; row++) {
                    int x = col * SPRITE_WIDTH;
                    int y = row * SPRITE_HEIGHT;
                    sprites[col][row] = new WritableImage(reader, x, y,
                            SPRITE_WIDTH, SPRITE_HEIGHT);
                }
            }
        }

        /**
         * Gets the current animation frame.
         * @param direction the entity's direction
         * @param moving is the entity moving
         * @return the current frame image
         */
        Image getFrame(Direction direction, boolean moving) {
            int directionIndex = getDirectionIndex(direction);

            if (movementGracePeriod > 0) {
                movementGracePeriod--;
                moving = true;
            }

            if (!moving) {
                idleCounter++;
                if (idleCounter >= idleThreshold) {
                    currentFrame = STANDING_FRAME;
                    animationCounter = 0;
                    return sprites[directionIndex][STANDING_FRAME];
                }
            } else {
                idleCounter = 0;
            }

            animationCounter++;
            if (animationCounter >= ANIMATION_SPEED) {
                animationCounter = 0;
                currentFrame = (currentFrame + 1) % SPRITESHEET_COLUMNS;
            }

            return sprites[directionIndex][currentFrame];
        }

        /**
         * Converts the direction to sprite sheet column index.
         * @param direction the direction
         * @return column index in sprite sheet
         */
        private int getDirectionIndex(Direction direction) {
            return switch (direction) {
                case DOWN -> 0;
                case UP -> 1;
                case LEFT -> 2;
                case RIGHT -> 3;
            };
        }

        /**
         * Update the movement state based on new position.
         * @param newPosition the new position
         */
        void updateMoving(Coord newPosition) {
            int newX = newPosition.getX();
            int newY = newPosition.getY();

            isMoving = (newX != lastX || newY != lastY);

            if (isMoving) {
                idleCounter = 0;
                movementGracePeriod = gracePeriod;
            }

            lastX = newX;
            lastY = newY;
        }
    }

    /**
     * Tracks the animation state for items.
     */
    private static class ItemAnimationState {
        private Image[] sprites;
        private int currentFrame = 0;
        private int animationCounter = 0;
        private boolean staticFrame = false;
        private Item item = null;

        /**
         * Constructs an item animation state.
         * @param spriteSheetPath path to the spirte sheet
         * @param frameCount number of frames
         * @param staticFrameIndex index of static frames
         * @param spriteWidth width of each sprite
         * @param spriteHeight height of each sprite
         * @param item the item being animated
         */
        ItemAnimationState(String spriteSheetPath, int frameCount,
                           int staticFrameIndex, int spriteWidth,
                           int spriteHeight, Item item) {
            this.staticFrame = (staticFrameIndex >= 0);
            this.currentFrame = Math.max(staticFrameIndex, 0);
            this.item = item;
            loadSpriteSheet(spriteSheetPath, frameCount, spriteWidth,
                    spriteHeight);
        }

        /**
         * Loads sprite sheet from the given path.
         * @param spriteSheetPath path to the sprite sheet
         * @param frameCount number of frames
         * @param spriteWidth width of each sprite
         * @param spriteHeight height of each sprite
         */
        private void loadSpriteSheet(String spriteSheetPath, int frameCount,
                                     int spriteWidth, int spriteHeight) {
            Image spriteSheet = new Image(spriteSheetPath);
            sprites = new Image[frameCount];
            PixelReader reader = spriteSheet.getPixelReader();

            for (int i = 0; i < frameCount; i++) {
                int x = i * spriteWidth;
                sprites[i] = new WritableImage(reader, x, 0, spriteWidth,
                        spriteHeight);
            }
        }

        /**
         * Gets the current animation frame
         * @return the current frame image
         */
        Image getFrame() {
            if (item instanceof Door door) {
                return sprites[door.onInteraction() ? 1 : 0];
            }

            if (staticFrame) {
                return sprites[currentFrame];
            }

            animationCounter++;
            if (animationCounter >= ANIMATION_SPEED) {
                animationCounter = 0;
                currentFrame = (currentFrame + 1) % sprites.length;
            }

            return sprites[currentFrame];
        }
    }

    /**
     * Constructs a renderer with the specified tile size.
     * @param tileSize the size of each tile in pixels
     */
    public Renderer(int tileSize) {
        this.tileSize = tileSize;
        this.tileImage = new Image("/assets/tile.png");
        this.explosionSheet = new Image(
                "/assets/items/explosion_spritesheet.png");
        this.bombSheet = new Image("/assets/items/bomb_spritesheet.png");
    }

    /**
     * Draws the entire game state to the canvas.
     * @param canvas the canvas to draw on
     * @param level the level to render
     */
    public void drawGame(Canvas canvas, Level level) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        Tile[][] board = level.getBoard();

        canvas.setWidth(tileSize * board[0].length);
        canvas.setHeight(tileSize * board.length);

        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setFill(Color.GRAY);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (int y = 0; y < board.length; y++) {
            for (int x = 0; x < board[y].length; x++) {
                Tile tile = board[y][x];
                renderTile(gc, tile, x, y);

                if (tile.hasItem()) {
                    renderItem(gc, tile.getItem());
                }
            }
        }

        Player foundPlayer = null;
        for (Entity entity : level.getEntities()) {
            renderEntity(gc, entity);
            if (entity instanceof Player) {
                foundPlayer = (Player) entity;
            }
        }

        if (foundPlayer == null) {
            level.setLevelStatus(false);
        }
    }

    /**
     * Renders a single tile.
     * @param gc the graphics context
     * @param tile the tile to render
     * @param x the x coordinate
     * @param y the y coordinate
     */
    private void renderTile(GraphicsContext gc, Tile tile, int x, int y) {
        Colour[] colours = tile.getColours();
        double tileW = tileSize / TILE_DIMENSION_DIVIDED_BY;
        double tileH = tileSize / TILE_DIMENSION_DIVIDED_BY;
        double baseX = x * tileSize;
        double baseY = y * tileSize;

        drawColouredTileRotated(gc, colours[2], baseX, baseY + tileH, tileW,
                tileH, 0);
        drawColouredTileRotated(gc, colours[3], baseX + tileW,
                baseY + tileH, tileW, tileH, ROTATE_LEFT);
        drawColouredTileRotated(gc, colours[1], baseX + tileW, baseY, tileW,
                tileH, ROTATE_180);
        drawColouredTileRotated(gc, colours[0], baseX, baseY, tileW, tileH,
                ROTATE_LEFT_270);
    }

    /**
     * Draws a coloured tile with rotation.
     * @param gc the graphics context
     * @param colour the colour of the tile quadrant
     * @param x the x coordinate
     * @param y the y coordinate
     * @param width the width
     * @param height the height
     * @param rotation the rotation in degrees
     */
    private void drawColouredTileRotated(GraphicsContext gc, Colour colour,
                                         double x, double y, double width,
                                         double height, double rotation) {
        gc.save();

        double centerX = x + width / TILE_DIMENSION_DIVIDED_BY;
        double centerY = y + height / TILE_DIMENSION_DIVIDED_BY;

        gc.translate(centerX, centerY);
        gc.rotate(rotation);
        gc.translate(-width / TILE_DIMENSION_DIVIDED_BY, -height
                / TILE_DIMENSION_DIVIDED_BY);

        gc.drawImage(tileImage, 0, 0, width, height);

        gc.setGlobalAlpha(SCALE_OF_COLLECTABLES);
        gc.setFill(getColourFromHex(colour));
        gc.fillRect(0, 0, width, height);

        gc.restore();
    }

    /**
     * Converts colour enum to JavaFX colour.
     * @param colour the colour enum
     * @return the corresponding colour JavaFx colour
     */
    private Color getColourFromHex(Colour colour) {
        return switch (colour) {
            case RED -> Color.web(RED_HEX);
            case YELLOW -> Color.web(YELLOW_HEX);
            case GREEN -> Color.web(GREEN_HEX);
            case CYAN -> Color.web(CYAN_HEX);
            case BLUE -> Color.web(BLUE_HEX);
            case MAGENTA -> Color.web(MAGENTA_HEX);
        };
    }

    /**
     * Renders an entity
     * @param gc the graphics context
     * @param entity the entity to render
     */
    private void renderEntity(GraphicsContext gc, Entity entity) {
        if (!entityAnimations.containsKey(entity)) {
            String spriteSheetPath = getSpriteSheetPath(entity);
            int idleThreshold = (entity instanceof Player)
                    ? PLAYER_IDLE_THRESHOLD : ENEMY_IDLE_THRESHOLD;
            int gracePeriod = (entity instanceof Player)
                    ? PLAYER_GRACE_PERIOD : ENEMY_GRACE_PERIOD;
            entityAnimations.put(entity, new EntityAnimationState(
                    spriteSheetPath,
                    entity.getPosition(),
                    idleThreshold,
                    gracePeriod
            ));
        }

        EntityAnimationState state = entityAnimations.get(entity);
        state.updateMoving(entity.getPosition());
        Image image = state.getFrame(entity.getCurrentDirection(),
                state.isMoving);

        int x = entity.getPosition().getX();
        int y = entity.getPosition().getY();

        gc.setImageSmoothing(false);
        gc.drawImage(image, x * tileSize, y * tileSize, tileSize,
                tileSize);
    }

    /**
     * Gets the sprite sheet path for an entity.
     * @param entity the entity
     * @return path to the sprite sheet
     */
    private String getSpriteSheetPath(Entity entity) {
        if (entity instanceof Player) {
            return PLAYER_SPRITESHEET_PATH;
        } else if (entity instanceof FlyingAssassin) {
            return FLYINGASSASSIN_SPRITESHEET_PATH;
        } else if (entity instanceof FloorFollowingThief) {
            return FLOORTHIEF_SPRITESHEET_PATH;
        } else if (entity instanceof SmartThief) {
            return SMARTTHIEF_SPRITESHEET_PATH;
        }
        return null;
    }

    /**
     * Renders an item.
     * @param gc the graphics context
     * @param item the item to render
     */
    private void renderItem(GraphicsContext gc, Item item) {
        if (item instanceof Bomb bomb) {
            renderBomb(gc, bomb);
            return;
        }

        String spriteSheetPath = getItemSpriteSheetPath(item);

        if (spriteSheetPath == null) {
            return;
        }

        if (!itemAnimations.containsKey(item)) {
            int frameCount = getItemFrameCount(item);
            int staticFrame = getStaticFrameIndex(item);
            int spriteWidth = getSpriteWidth(item);
            int spriteHeight = getSpriteHeight(item);
            itemAnimations.put(item, new ItemAnimationState(spriteSheetPath,
                    frameCount, staticFrame, spriteWidth, spriteHeight, item));
        }

        ItemAnimationState state = itemAnimations.get(item);
        Image image = state.getFrame();

        int x = item.getCoord().getX();
        int y = item.getCoord().getY();

        if (item instanceof Collectable) {
            double scaledSize = tileSize * SCALE_OF_COLLECTABLES;
            double offset = (tileSize - scaledSize) / TILE_DIMENSION_DIVIDED_BY;
            gc.setImageSmoothing(false);
            gc.drawImage(image, x * tileSize + offset, y * tileSize
                            + offset,
                    scaledSize, scaledSize);
        } else {
            gc.setImageSmoothing(false);
            gc.drawImage(image, x * tileSize, y * tileSize, tileSize,
                    tileSize);
        }
    }

    /**
     * Renders a bomb.
     * @param gc the graphics context
     * @param bomb the bomb to render
     */
    private void renderBomb(GraphicsContext gc, Bomb bomb) {
        if (bomb.getCountdown() == 0 && bomb.isArmed()) {
            renderExplosion(gc, bomb);
        } else {
            renderBombTicking(gc, bomb);
        }
    }

    /**
     * Renders a ticking bomb.
     * @param gc the graphics context
     * @param bomb the bomb to render
     */
    private void renderBombTicking(GraphicsContext gc, Bomb bomb) {
        int frameIndex = bomb.isArmed() ? switch (bomb.getCountdown()) {
            case COUNTDOWN_3 -> 1;
            case COUNTDOWN_2 -> 2;
            case COUNTDOWN_1 -> 3;
            default -> 0;
        } : 0;

        PixelReader reader = bombSheet.getPixelReader();
        Image frame = new WritableImage(reader, frameIndex * BOMB_WIDTH, 0,
                BOMB_WIDTH, BOMB_HEIGHT);

        int x = bomb.getCoord().getX();
        int y = bomb.getCoord().getY();

        gc.setImageSmoothing(false);
        gc.drawImage(frame, x * tileSize, y * tileSize, tileSize,
                tileSize);
    }

    /**
     * Renders a bomb explosion.
     * @param gc the graphics context
     * @param bomb the exploding bomb
     */
    private void renderExplosion(GraphicsContext gc, Bomb bomb) {
        if (!explosionStates.containsKey(bomb)) {
            explosionStates.put(bomb, new BombExplosionState());
        }

        BombExplosionState state = explosionStates.get(bomb);
        state.update();

        PixelReader reader = explosionSheet.getPixelReader();
        Image frame = new WritableImage(reader, state.frame
                * EXPLOSION_WIDTH, 0, EXPLOSION_WIDTH, EXPLOSION_HEIGHT);

        int x = bomb.getCoord().getX();
        int y = bomb.getCoord().getY();

        gc.setImageSmoothing(false);
        gc.drawImage(frame, x * tileSize, y * tileSize, tileSize,
                tileSize);
    }

    /**
     * Gets the spirte sheet path for an item.
     * @param item the item
     * @return path to the sprite sheet
     */
    private String getItemSpriteSheetPath(Item item) {
        if (item instanceof Jewel jewel) {
            String type = jewel.getJewelType().toLowerCase();
            return ITEMS_PATH + type + SPRITESHEET_PNG;
        }
        if (item instanceof Clock) {
            return CLOCK_SPRITESHEET_PATH;
        }
        if (item instanceof Door) {
            return DOOR_SPRITESHEET_PATH;
        }
        if (item instanceof Gate) {
            return GATE_SPRITESHEET_PATH;
        }
        if (item instanceof Lever) {
            return LEVER_SPRITESHEET_PATH;
        }
        return null;
    }

    /**
     * Gets the frame count for an items' animation.
     * @param item the item
     * @return number of frames
     */
    private int getItemFrameCount(Item item) {
        if (item instanceof Door || item instanceof Gate
                || item instanceof Lever) {
            return TWO_FRAMES;
        }
        if (item instanceof Clock) {
            return FOUR_FRAMES;
        }
        return FOUR_FRAMES;
    }

    /**
     * Gets the static frame index for an item.
     * @param item the item
     * @return frame index
     */
    private int getStaticFrameIndex(Item item) {
        if (item instanceof Clock clock) {
            return switch (clock.getValue()) {
                case CLOCK_15 -> 1;
                case CLOCK_20 -> 2;
                case CLOCK_30 -> 3;
                default -> 0;
            };
        }
        if (item instanceof Door door) {
            return door.onInteraction() ? 1 : 0;
        }
        if (item instanceof Gate gate) {
            return gate.getValue();
        }
        if (item instanceof Lever lever) {
            return lever.getValue();
        }
        return -1;
    }

    /**
     * Gets the sprite width for an item.
     * @param item the item
     * @return sprite width in pixels
     */
    private int getSpriteWidth(Item item) {
        if (item instanceof Door) {
            return DOOR_WIDTH;
        }
        if (item instanceof Gate) {
            return GATE_WIDTH;
        }
        if (item instanceof Lever) {
            return LEVER_WIDTH;
        }
        return SPRITE_WIDTH;
    }

    /**
     * Gets the sprite height for an item.
     * @param item the item
     * @return sprite height in pixels
     */
    private int getSpriteHeight(Item item) {
        if (item instanceof Door) {
            return DOOR_HEIGHT;
        }
        if (item instanceof Gate) {
            return GATE_HEIGHT;
        }
        if (item instanceof Lever) {
            return LEVER_HEIGHT;
        }
        return SPRITE_HEIGHT;
    }

    /**
     * Creates a mute button for controlling the sound.
     * @param sound the soundPlayer instance
     * @param onMusicRestart call back to restart the music
     * @return the mute button as an ImageView
     */
    public static ImageView createMuteButton(SoundPlayer sound,
                                             Runnable onMusicRestart) {
        Image muteImage = new Image(Objects.requireNonNull(
                Renderer.class.getResourceAsStream(MUTE_ICON_PATH)
        ));
        ImageView imageView = new ImageView(muteImage);
        imageView.setPreserveRatio(false);
        updateMuteButtonImage(imageView, sound);

        imageView.setOnMouseClicked(_ -> {
            sound.setSoundEnabled(!sound.isSoundEnabled());
            updateMuteButtonImage(imageView, sound);
            if (sound.isSoundEnabled() && onMusicRestart != null) {
                onMusicRestart.run();
            }
        });

        imageView.setStyle(MUTE_CSS_STYLE);
        return imageView;
    }

    /**
     * Updates the mute button image based on sound state.
     * @param imageView the imageView to update
     * @param sound the soundPlayer instance
     */
    private static void updateMuteButtonImage(ImageView imageView,
                                              SoundPlayer sound) {
        if (sound.isSoundEnabled()) {
            imageView.setFitWidth(MUTE_WIDTH);
            imageView.setFitHeight(MUTE_WIDTH_HEIGHT);
            imageView.setViewport(new javafx.geometry.Rectangle2D(0,
                    0, MUTE_WIDTH, MUTE_WIDTH_HEIGHT));
        } else {
            imageView.setFitWidth(MUTE_WIDTH_HEIGHT);
            imageView.setFitHeight(MUTE_WIDTH_HEIGHT);
            imageView.setViewport(new javafx.geometry.Rectangle2D(0,
                    0, MUTE_WIDTH_HEIGHT, MUTE_WIDTH_HEIGHT));
        }
    }
}
