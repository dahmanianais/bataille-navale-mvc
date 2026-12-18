package model;

import java.io.Serializable;

public enum ShotResult implements Serializable {
    INVALID,
    ALREADY_SHOT,
    MISS,
    HIT,
    SUNK
}
