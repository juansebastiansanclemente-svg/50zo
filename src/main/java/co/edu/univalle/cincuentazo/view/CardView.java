package co.edu.univalle.cincuentazo.view;

import co.edu.univalle.cincuentazo.model.Card;
import co.edu.univalle.cincuentazo.model.Rank;
import co.edu.univalle.cincuentazo.model.Suit;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Visual node for a single playing card.
 *
 * <p>It renders the card face or back using the PNG assets when they are available
 * and falls back to a text-based design so the game stays playable without images.
 * It also centralizes the card dimensions used by the board.</p>
 */
public class CardView extends StackPane {

    public static final double HUMAN_WIDTH = 80;
    public static final double HUMAN_HEIGHT = 115;
    public static final double MACHINE_WIDTH = 50;
    public static final double MACHINE_HEIGHT = 72;
    public static final double TABLE_WIDTH = 96;
    public static final double TABLE_HEIGHT = 138;

    private static final Map<String, Optional<Image>> IMAGE_CACHE = new HashMap<>();

    private final Card card;

    /**
     * Builds the visual representation of a card.
     *
     * @param card   the card to render
     * @param faceUp true to show the face, false to show the back
     * @param width  card width in pixels
     * @param height card height in pixels
     */
    public CardView(Card card, boolean faceUp, double width, double height) {
        this.card = card;
        setPrefSize(width, height);
        setMinSize(width, height);
        setMaxSize(width, height);
        getStyleClass().add("card-placeholder");
        if (width <= MACHINE_WIDTH) {
            getStyleClass().add("card-mini");
        } else if (width >= TABLE_WIDTH) {
            getStyleClass().add("card-table");
        }

        if (faceUp) {
            renderFace(width, height);
        } else {
            renderBack(width, height);
        }
    }

    public Card getCard() {
        return card;
    }

    private void renderBack(double width, double height) {
        Image back = loadImage(false);
        if (back != null) {
            getStyleClass().add("card-image");
            getChildren().add(imageView(back, width, height));
            return;
        }
        getStyleClass().add("card-back");
        Label backLabel = new Label("50ZO");
        backLabel.getStyleClass().add("card-back-label");
        getChildren().add(backLabel);
    }

    private void renderFace(double width, double height) {
        Image face = loadImage(true);
        if (face != null) {
            getStyleClass().add("card-image");
            getChildren().add(imageView(face, width, height));
            return;
        }

        getStyleClass().add("card-face");
        boolean red = card.getSuit() == Suit.HEARTS || card.getSuit() == Suit.DIAMONDS;
        String colorClass = red ? "card-face-red" : "card-face-black";

        Label rankLabel = new Label(rankLabel(card.getRank()));
        rankLabel.getStyleClass().addAll("card-rank", colorClass);
        Label suitLabel = new Label(suitSymbol(card.getSuit()));
        suitLabel.getStyleClass().addAll("card-suit", colorClass);

        VBox content = new VBox(rankLabel, suitLabel);
        content.setAlignment(Pos.CENTER);
        getChildren().add(content);
    }

    private ImageView imageView(Image image, double width, double height) {
        ImageView view = new ImageView(image);
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        return view;
    }

    /**
     * Loads a card image from {@code resources/images/cards/}, caching the result so a
     * refresh does not decode the same file again.
     */
    private Image loadImage(boolean faceUp) {
        String path = faceUp
                ? "/images/cards/" + card.getRank() + "_" + card.getSuit() + ".png"
                : "/images/cards/BACK.png";
        return IMAGE_CACHE.computeIfAbsent(path, CardView::readImage).orElse(null);
    }

    private static Optional<Image> readImage(String path) {
        try (InputStream stream = CardView.class.getResourceAsStream(path)) {
            return stream == null ? Optional.empty() : Optional.of(new Image(stream));
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    /**
     * @return the short label printed on the card (A, 2..10, J, Q, K)
     */
    public static String rankLabel(Rank rank) {
        return switch (rank) {
            case ACE -> "A";
            case JACK -> "J";
            case QUEEN -> "Q";
            case KING -> "K";
            case NINE -> "9";
            case TEN -> "10";
            default -> String.valueOf(rank.getValue());
        };
    }

    /**
     * @return the suit symbol for the given suit
     */
    public static String suitSymbol(Suit suit) {
        return switch (suit) {
            case HEARTS -> "♥";
            case DIAMONDS -> "♦";
            case CLUBS -> "♣";
            case SPADES -> "♠";
        };
    }

    /**
     * Builds a human-readable description of a card for accessibility tools.
     *
     * @param card the card to describe
     * @return a description such as "As de corazones"
     */
    public static String describe(Card card) {
        String rank = switch (card.getRank()) {
            case ACE -> "As";
            case JACK -> "Jota";
            case QUEEN -> "Reina";
            case KING -> "Rey";
            case NINE -> "Nueve";
            case TEN -> "Diez";
            default -> String.valueOf(card.getRank().getValue());
        };
        String suit = switch (card.getSuit()) {
            case HEARTS -> "corazones";
            case DIAMONDS -> "diamantes";
            case CLUBS -> "tréboles";
            case SPADES -> "espadas";
        };
        return rank + " de " + suit;
    }
}
