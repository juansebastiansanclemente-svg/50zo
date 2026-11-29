package co.edu.univalle.cincuentazo.model;


import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TableTest {

    @Test
    void canPlayRespectsMaximumSum() {
        Table table = new Table();
        assertTrue(table.canPlay(50));
        assertFalse(table.canPlay(51));
    }
}
