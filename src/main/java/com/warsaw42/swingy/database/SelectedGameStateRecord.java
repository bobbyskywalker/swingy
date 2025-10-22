package com.warsaw42.swingy.database;

public record SelectedGameStateRecord(int id, String name, String archetype, int level, int currentXp, int requiredXp,
                                      int defense, int attack, int hp, boolean armor_eq, boolean weapon_eq,
                                      boolean helm_eq, int posX, int posY, int mapSize) {}
