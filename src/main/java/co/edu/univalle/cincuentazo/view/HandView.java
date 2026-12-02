package co.edu.univalle.cincuentazo.view;

import co.edu.univalle.cincuentazo.model.Card;
import co.edu.univalle.cincuentazo.model.Player;
import javafx.scene.AccessibleRole;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;

import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Renders a player's hand inside an {@link HBox} and optionally wires the
 * interaction for the human player (mouse click and Enter/Space).
 */
public final class HandView {

    private HandView() {
    }

    /**
     * Renders the given player's hand.
     *
     * @param container       target container
     * @param player          player whose cards are rendered
     * @param faceUp          true for the human hand, false for machine backs
     * @param cardWidth       card width in pixels
     * @param cardHeight      card height in pixels
     * @param interactive     true when the human can act on the cards right now
     * @param isPlayable      tests whether a card can be played on the current table
     * @param onCardActivated invoked when the human activates a card
     */
    public static void render(HBox container,
                              Player player,
                              boolean faceUp,
                              double cardWidth,
                              double cardHeight,
                              boolean interactive,
                              Predicate<Card> isPlayable,
                              Consumer<Card> onCardActivated) {
        if (container == null) {
            return;
        }
        container.getChildren().clear();
        if (player.isEliminated()) {
            return;
        }

        for (Card card : player.getHand()) {
            CardView cardView = new CardView(card, faceUp, cardWidth, cardHeight);
            if (faceUp) {
                boolean playable = isPlayable.test(card);
                if (playable) {
                    cardView.getStyleClass().add("card-playable");
                    cardView.setFocusTraversable(true);
                    cardView.setOnMouseClicked(event -> onCardActivated.accept(card));
                    cardView.setOnKeyPressed(event -> {
                        if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
                            onCardActivated.accept(card);
                            event.consume();
                        }
                    });
                } else if (interactive) {
                    cardView.getStyleClass().add("card-blocked");
                }
                if (!interactive) {
                    cardView.getStyleClass().add("card-inactive");
                }
                String state = !interactive
                        ? ". En tu mano."
                        : playable ? ". Disponible para jugar." : ". No se puede jugar ahora.";
                cardView.setAccessibleRole(playable ? AccessibleRole.BUTTON : AccessibleRole.TEXT);
                cardView.setAccessibleText(CardView.describe(card) + state);
            }
            container.getChildren().add(cardView);
        }
    }
}
