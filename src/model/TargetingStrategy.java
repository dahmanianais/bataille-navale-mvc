package model;

import java.awt.Point;
import java.io.Serializable;

/**
 * Interface de stratégie de tir pour l'IA (Patron Stratégie).
 */
public interface TargetingStrategy extends Serializable {
    Point chooseTarget(Board enemyBoard);
    String getStrategyName();
}