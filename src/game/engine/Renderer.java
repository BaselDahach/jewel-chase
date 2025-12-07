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
    private static final int FRAMES_PER_DIRECTION = 4;
    private static final int STANDING_FRAME = 0;
    private static final int ANIMATION_SPEED = 15;
    private static final int EXPLOSION_ANIMATION_SPEED = 8;

    private final int tileSize;
    private final Map<Entity, EntityAnimationState> entityAnimations = new HashMap<>();
    private final Map<Item, ItemAnimationState> itemAnimations = new HashMap<>();
    private final Map<Bomb, BombExplosionState> explosionStates = new HashMap<>();
    private final Image tileImage;
    private final Image explosionSheet;
    private final Image bombSheet;

    private static class BombExplosionState {
        int frame = 0;
        int counter = 0;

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

    private static class EntityAnimationState {
        Image[][] sprites;
        int currentFrame = 0;
        int animationCounter = 0;
        int idleCounter;
        int movementGracePeriod = 0;
        boolean isMoving = false;
        int lastX;
        int lastY;
        final int idleThreshold;
        final int gracePeriod;

        EntityAnimationState(String spriteSheetPath, Coord initialPosition, int idleThreshold, int gracePeriod) {
            this.lastX = initialPosition.getX();
            this.lastY = initialPosition.getY();
            this.idleThreshold = idleThreshold;
            this.gracePeriod = gracePeriod;
            this.idleCounter = idleThreshold;
            loadSpriteSheet(spriteSheetPath);
        }

        void loadSpriteSheet(String spriteSheetPath) {
            Image spriteSheet = new Image(spriteSheetPath);
            sprites = new Image[4][FRAMES_PER_DIRECTION];
            PixelReader reader = spriteSheet.getPixelReader();

            for (int col = 0; col < 4; col++) {
                for (int row = 0; row < FRAMES_PER_DIRECTION; row++) {
                    int x = col * SPRITE_WIDTH;
                    int y = row * SPRITE_HEIGHT;
                    sprites[col][row] = new WritableImage(reader, x, y, SPRITE_WIDTH, SPRITE_HEIGHT);
                }
            }
        }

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
                currentFrame = (currentFrame + 1) % 4;
            }

            return sprites[directionIndex][currentFrame];
        }

        int getDirectionIndex(Direction direction) {
            return switch (direction) {
                case DOWN -> 0;
                case UP -> 1;
                case LEFT -> 2;
                case RIGHT -> 3;
            };
        }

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

    private static class ItemAnimationState {
        Image[] sprites;
        int currentFrame = 0;
        int animationCounter = 0;
        boolean staticFrame = false;
        Item item = null;

        ItemAnimationState(String spriteSheetPath, int frameCount, int staticFrameIndex, int spriteWidth, int spriteHeight, Item item) {
            this.staticFrame = (staticFrameIndex >= 0);
            this.currentFrame = staticFrameIndex >= 0 ? staticFrameIndex : 0;
            this.item = item;
            loadSpriteSheet(spriteSheetPath, frameCount, spriteWidth, spriteHeight);
        }

        void loadSpriteSheet(String spriteSheetPath, int frameCount, int spriteWidth, int spriteHeight) {
            Image spriteSheet = new Image(spriteSheetPath);
            sprites = new Image[frameCount];
            PixelReader reader = spriteSheet.getPixelReader();

            for (int i = 0; i < frameCount; i++) {
                int x = i * spriteWidth;
                sprites[i] = new WritableImage(reader, x, 0, spriteWidth, spriteHeight);
            }
        }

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

    public Renderer(int tileSize) {
        this.tileSize = tileSize;
        this.tileImage = new Image("/assets/tile.png");
        this.explosionSheet = new Image("/assets/items/explosion_spritesheet.png");
        this.bombSheet = new Image("/assets/items/bomb_spritesheet.png");
    }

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

    private void renderTile(GraphicsContext gc, Tile tile, int x, int y) {
        Colour[] colours = tile.getColours();
        double tileW = tileSize / 2.0;
        double tileH = tileSize / 2.0;
        double baseX = x * tileSize;
        double baseY = y * tileSize;

        drawColoredTileRotated(gc, colours[2], baseX, baseY + tileH, tileW, tileH, 0);
        drawColoredTileRotated(gc, colours[3], baseX + tileW, baseY + tileH, tileW, tileH, -90);
        drawColoredTileRotated(gc, colours[1], baseX + tileW, baseY, tileW, tileH, 180);
        drawColoredTileRotated(gc, colours[0], baseX, baseY, tileW, tileH, -270);
    }

    private void drawColoredTileRotated(GraphicsContext gc, Colour colour, double x, double y, double width, double height, double rotation) {
        gc.save();

        double centerX = x + width / 2.0;
        double centerY = y + height / 2.0;

        gc.translate(centerX, centerY);
        gc.rotate(rotation);
        gc.translate(-width / 2.0, -height / 2.0);

        gc.drawImage(tileImage, 0, 0, width, height);

        gc.setGlobalAlpha(0.6);
        gc.setFill(getColorFromHex(colour));
        gc.fillRect(0, 0, width, height);

        gc.restore();
    }

    private Color getColorFromHex(Colour colour) {
        return switch (colour) {
            case RED -> Color.web("#E50000");
            case YELLOW -> Color.web("#FFD800");
            case GREEN -> Color.web("#37B700");
            case CYAN -> Color.web("#3DAEFF");
            case BLUE -> Color.web("#0026FF");
            case MAGENTA -> Color.web("#ED2BFF");
        };
    }

    private void renderEntity(GraphicsContext gc, Entity entity) {
        if (!entityAnimations.containsKey(entity)) {
            String spriteSheetPath = getSpriteSheetPath(entity);
            int idleThreshold = (entity instanceof Player) ? 10 : 60;
            int gracePeriod = (entity instanceof Player) ? 10 : 60;
            entityAnimations.put(entity, new EntityAnimationState(
                    spriteSheetPath,
                    entity.getPosition(),
                    idleThreshold,
                    gracePeriod
            ));
        }

        EntityAnimationState state = entityAnimations.get(entity);
        state.updateMoving(entity.getPosition());
        Image image = state.getFrame(entity.getCurrentDirection(), state.isMoving);

        int x = entity.getPosition().getX();
        int y = entity.getPosition().getY();

        gc.setImageSmoothing(false);
        gc.drawImage(image, x * tileSize, y * tileSize, tileSize, tileSize);
    }

    private String getSpriteSheetPath(Entity entity) {
        if (entity instanceof Player) {
            return "/assets/entities/player_spritesheet.png";
        } else if (entity instanceof FlyingAssassin) {
            return "/assets/entities/flyingassassin_spritesheet.png";
        } else if (entity instanceof FloorFollowingThief) {
            return "/assets/entities/floorthief_spritesheet.png";
        } else if (entity instanceof SmartThief) {
            return "/assets/entities/smartthief_spritesheet.png";
        }
        return null;
    }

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
            itemAnimations.put(item, new ItemAnimationState(spriteSheetPath, frameCount, staticFrame, spriteWidth, spriteHeight, item));
        }

        ItemAnimationState state = itemAnimations.get(item);
        Image image = state.getFrame();

        int x = item.getCoord().getX();
        int y = item.getCoord().getY();

        if (item instanceof Collectable) {
            double scale = 0.6;
            double scaledSize = tileSize * scale;
            double offset = (tileSize - scaledSize) / 2;
            gc.setImageSmoothing(false);
            gc.drawImage(image, x * tileSize + offset, y * tileSize + offset, scaledSize, scaledSize);
        } else {
            gc.setImageSmoothing(false);
            gc.drawImage(image, x * tileSize, y * tileSize, tileSize, tileSize);
        }
    }

    private void renderBomb(GraphicsContext gc, Bomb bomb) {
        if (bomb.getCountdown() == 0 && bomb.isArmed()) {
            renderExplosion(gc, bomb);
        } else {
            renderBombTicking(gc, bomb);
        }
    }

    private void renderBombTicking(GraphicsContext gc, Bomb bomb) {
        int frameIndex = bomb.isArmed() ? switch (bomb.getCountdown()) {
            case 3 -> 1;
            case 2 -> 2;
            case 1 -> 3;
            default -> 0;
        } : 0;

        PixelReader reader = bombSheet.getPixelReader();
        Image frame = new WritableImage(reader, frameIndex * BOMB_WIDTH, 0, BOMB_WIDTH, BOMB_HEIGHT);

        int x = bomb.getCoord().getX();
        int y = bomb.getCoord().getY();

        gc.setImageSmoothing(false);
        gc.drawImage(frame, x * tileSize, y * tileSize, tileSize, tileSize);
    }

    private void renderExplosion(GraphicsContext gc, Bomb bomb) {
        if (!explosionStates.containsKey(bomb)) {
            explosionStates.put(bomb, new BombExplosionState());
        }

        BombExplosionState state = explosionStates.get(bomb);
        state.update();

        PixelReader reader = explosionSheet.getPixelReader();
        Image frame = new WritableImage(reader, state.frame * EXPLOSION_WIDTH, 0, EXPLOSION_WIDTH, EXPLOSION_HEIGHT);

        int x = bomb.getCoord().getX();
        int y = bomb.getCoord().getY();

        gc.setImageSmoothing(false);
        gc.drawImage(frame, x * tileSize, y * tileSize, tileSize, tileSize);
    }

    private String getItemSpriteSheetPath(Item item) {
        if (item instanceof Jewel jewel) {
            String type = jewel.getJewelType().toLowerCase();
            return "/assets/items/" + type + "_spritesheet.png";
        }
        if (item instanceof Clock) {
            return "/assets/items/clock_spritesheet.png";
        }
        if (item instanceof Door) {
            return "/assets/items/door_spritesheet.png";
        }
        if (item instanceof Gate) {
            return "/assets/items/gate_spritesheet.png";
        }
        if (item instanceof Lever) {
            return "/assets/items/lever_spritesheet.png";
        }
        return null;
    }

    private int getItemFrameCount(Item item) {
        if (item instanceof Door || item instanceof Gate || item instanceof Lever) {
            return 2;
        }
        if (item instanceof Clock) {
            return 4;
        }
        return 4;
    }

    private int getStaticFrameIndex(Item item) {
        if (item instanceof Clock clock) {
            return switch (clock.getValue()) {
                case 10 -> 0;
                case 15 -> 1;
                case 20 -> 2;
                case 30 -> 3;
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

    public static ImageView createMuteButton(SoundPlayer sound, Runnable onMusicRestart) {
        Image muteImage = new Image(Objects.requireNonNull(
                Renderer.class.getResourceAsStream("/assets/mute.png")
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

        imageView.setStyle("-fx-cursor: hand;");
        return imageView;
    }

    private static void updateMuteButtonImage(ImageView imageView, SoundPlayer sound) {
        if (sound.isSoundEnabled()) {
            imageView.setFitWidth(30);
            imageView.setFitHeight(50);
            imageView.setViewport(new javafx.geometry.Rectangle2D(0, 0, 30, 50));
        } else {
            imageView.setFitWidth(50);
            imageView.setFitHeight(50);
            imageView.setViewport(new javafx.geometry.Rectangle2D(0, 0, 50, 50));
        }
    }
}