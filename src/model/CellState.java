package model;

import java.io.Serializable;

public enum CellState implements Serializable {
    EMPTY,
    SHIP,
    HIT,
    MISS,
}
