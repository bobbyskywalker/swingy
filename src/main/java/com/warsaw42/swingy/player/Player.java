package com.warsaw42.swingy.player;

import com.warsaw42.swingy.coordinates.Coordinates;

public class Player {
    public enum Archetype {
        KNIGHT,
        ROGUE,
        NECROMANCER
    }

    private int level;
    private int currentXP = 0;
    private int requiredXP = 1000;
    private int attackPower;
    private int defensePoints;
    private int hitPoints;
    private boolean weaponEquipped = false;
    private boolean armorEquipped = false;
    private boolean helmEquipped = false;
    private String name;
    private Archetype classType;
    private Coordinates coordinates = new Coordinates(0, 0); // TODO: center of the map


    public Player(final int pLevel, final int pAttackPower,
                  final int pDefensePoints, final int pHitPoints,
                  final String pName, final Archetype pClassType) {
        level = pLevel;
        attackPower = pAttackPower;
        defensePoints = pDefensePoints;
        hitPoints = pHitPoints;
        name = pName;
        classType = pClassType;
    }

    public void move(final int valX, final int valY) {
        coordinates.setX(coordinates.getX() + valX);
        coordinates.setY(coordinates.getY() + valY);
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getCurrentXP() {
        return currentXP;
    }

    public void setCurrentXP(int currentXP) {
        this.currentXP = currentXP;
    }

    public int getRequiredXP() {
        return requiredXP;
    }

    public void setRequiredXP(int requiredXP) {
        this.requiredXP = requiredXP;
    }

    public int getAttackPower() {
        return attackPower;
    }

    public void setAttackPower(int attackPower) {
        this.attackPower = attackPower;
    }

    public int getDefensePoints() {
        return defensePoints;
    }

    public void setDefensePoints(int defensePoints) {
        this.defensePoints = defensePoints;
    }

    public int getHitPoints() {
        return hitPoints;
    }

    public void setHitPoints(int hitPoints) {
        this.hitPoints = hitPoints;
    }

    public boolean isWeaponEquipped() {
        return weaponEquipped;
    }

    public void setWeaponEquipped(boolean weaponEquipped) {
        this.weaponEquipped = weaponEquipped;
    }

    public boolean isArmorEquipped() {
        return armorEquipped;
    }

    public void setArmorEquipped(boolean armorEquipped) {
        this.armorEquipped = armorEquipped;
    }

    public boolean isHelmEquipped() {
        return helmEquipped;
    }

    public void setHelmEquipped(boolean helmEquipped) {
        this.helmEquipped = helmEquipped;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Archetype getClassType() {
        return classType;
    }

    public void setClassType(Archetype classType) {
        this.classType = classType;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
    }
}
