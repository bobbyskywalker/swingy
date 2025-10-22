package com.warsaw42.swingy.player;

import com.warsaw42.swingy.coordinates.Coordinates;

public class PlayerBuilder {
    private String name;
    private Player.Archetype classType;
    private int level = 1;
    private int currentXP = 0;
    private int requiredXP = 1000;
    private int attackPower;
    private int defensePoints;
    private int hitPoints;
    private boolean weaponEquipped = false;
    private boolean armorEquipped = false;
    private boolean helmEquipped = false;
    private boolean inFight = false;
    private Coordinates coordinates = new Coordinates(5, 5);

    public PlayerBuilder setName(String name) {
        this.name = name;
        return this;
    }

    public PlayerBuilder setClassType(Player.Archetype classType) {
        this.classType = classType;
        return this;
    }

    public PlayerBuilder setClassType(String classType) {
        this.classType = switch (classType.toUpperCase()) {
            case "KNIGHT" -> Player.Archetype.KNIGHT;
            case "ROGUE" -> Player.Archetype.ROGUE;
            case "NECROMANCER" -> Player.Archetype.NECROMANCER;
            default -> throw new IllegalArgumentException("Unknown class type: " + classType);
        };
        return this;
    }

    public PlayerBuilder setLevel(int level) {
        this.level = level;
        return this;
    }

    public PlayerBuilder setCurrentXP(int currentXP) {
        this.currentXP = currentXP;
        return this;
    }

    public PlayerBuilder setRequiredXP(int requiredXP) {
        this.requiredXP = requiredXP;
        return this;
    }

    public PlayerBuilder setAttackPower(int attackPower) {
        this.attackPower = attackPower;
        return this;
    }

    public PlayerBuilder setDefensePoints(int defensePoints) {
        this.defensePoints = defensePoints;
        return this;
    }

    public PlayerBuilder setHitPoints(int hitPoints) {
        this.hitPoints = hitPoints;
        return this;
    }

    public PlayerBuilder setWeaponEquipped(boolean weaponEquipped) {
        this.weaponEquipped = weaponEquipped;
        return this;
    }

    public PlayerBuilder setArmorEquipped(boolean armorEquipped) {
        this.armorEquipped = armorEquipped;
        return this;
    }

    public PlayerBuilder setHelmEquipped(boolean helmEquipped) {
        this.helmEquipped = helmEquipped;
        return this;
    }

    public PlayerBuilder setInFight(boolean inFight) {
        this.inFight = inFight;
        return this;
    }

    public PlayerBuilder setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
        return this;
    }

    public PlayerBuilder setCoordinates(int x, int y) {
        this.coordinates = new Coordinates(x, y);
        return this;
    }

    public Player build() {
        if (name == null || name.isEmpty()) {
            throw new IllegalStateException("Player name cannot be null or empty");
        }
        if (classType == null) {
            throw new IllegalStateException("Player class type cannot be null");
        }

        Player player = new Player(name, classType.name());

        player.setLevel(level);
        player.setCurrentXP(currentXP);
        player.setRequiredXP(requiredXP);

        if (attackPower > 0) player.setAttackPower(attackPower);
        if (defensePoints > 0) player.setDefensePoints(defensePoints);
        if (hitPoints > 0) player.setHitPoints(hitPoints);

        player.setWeaponEquipped(weaponEquipped);
        player.setArmorEquipped(armorEquipped);
        player.setHelmEquipped(helmEquipped);
        player.setInFight(inFight);
        player.setCoordinates(coordinates);

        return player;
    }
}