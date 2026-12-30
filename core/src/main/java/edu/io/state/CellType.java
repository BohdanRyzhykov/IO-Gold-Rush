package edu.io.state;

import edu.io.token.*;

public enum CellType {
    EMPTY, PLAYER, GOLD, WATER, PICKAXE, ANVIL;

    public static CellType from(Token token) {
        return switch (token) {
            case PlayerToken player   -> PLAYER;
            case GoldToken gold       -> GOLD;
            case WaterToken water     -> WATER;
            case PickaxeToken pickaxe -> PICKAXE;
            case AnvilToken anvil     -> ANVIL;
            default                   -> EMPTY;
        };
    }
}