package edu.io.state;

import edu.io.token.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CellTypeTest {

    @Test
    void maps_tokens_to_cell_types() {
        assertEquals(CellType.EMPTY,   CellType.from(new EmptyToken()));
        assertEquals(CellType.GOLD,    CellType.from(new GoldToken()));
        assertEquals(CellType.WATER,   CellType.from(new WaterToken()));
        assertEquals(CellType.PICKAXE, CellType.from(new PickaxeToken()));
        assertEquals(CellType.ANVIL,   CellType.from(new AnvilToken()));
    }

    @Test
    void pyrite_looks_like_gold() {
        assertEquals(CellType.GOLD, CellType.from(new PyriteToken()));
    }
}