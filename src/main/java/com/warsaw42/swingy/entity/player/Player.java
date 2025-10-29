package com.warsaw42.swingy.entity.player;

import com.warsaw42.swingy.entity.coordinates.Coordinates;

public class Player {
    public int getDbId() {
        return dbId;
    }

    public void setDbId(int dbId) {
        this.dbId = dbId;
    }

    public enum Archetype {
        KNIGHT,
        ROGUE,
        NECROMANCER
    }

    private int dbId;
    private int level;
    private int currentXP;
    private int requiredXP;
    private int attackPower;
    private int defensePoints;
    private int hitPoints;
    private boolean weaponEquipped;
    private boolean armorEquipped;
    private boolean helmEquipped;
    private boolean inFight;
    private String name;
    private Archetype classType;
    private Coordinates coordinates;

    private void buildStats() {
        switch (classType) {
            case KNIGHT:
                attackPower = 3;
                defensePoints = 5;
                hitPoints = 4;
                break;
            case ROGUE:
                attackPower = 5;
                defensePoints = 2;
                hitPoints = 3;
                break;
            case NECROMANCER:
                attackPower = 4;
                defensePoints = 2;
                hitPoints = 5;
                break;
        }
    }

    private void identifyClassType(String pClassType) {
        switch (pClassType) {
            case "KNIGHT":
                classType = Archetype.KNIGHT;
                break;
            case "ROGUE":
                classType = Archetype.ROGUE;
                break;
            case "NECROMANCER":
                classType = Archetype.NECROMANCER;
                break;
            default:
                break;
        }
    }

    public Player(final String pName, final String pClassType) {
        dbId = -1;
        level = 1;
        currentXP = 0;
        requiredXP = 1000;
        armorEquipped = false;
        helmEquipped = false;
        weaponEquipped = false;
        inFight = false;
        name = pName;
        coordinates = new Coordinates(5, 5);
        identifyClassType(pClassType);
        buildStats();
    }

    public void move(final int valX, final int valY) {
        coordinates.setX(coordinates.getX() + valX);
        coordinates.setY(coordinates.getY() + valY);
    }

    private int scaledStatBonus(String itemType, int heroLevel) {
        int scale = (int) Math.round(Math.sqrt(heroLevel + 1.0) * 2.0);

        return switch (itemType) {
            case "SWORD", "ARMOR" -> 2 + scale;
            case "HELM" -> 1 + scale;
            default -> 0;
        };
    }

    public void tryEquip(final String item) {

        int bonus = scaledStatBonus(item, level);

        switch (item) {
            case "SWORD":
                if (!isWeaponEquipped()) {
                    setWeaponEquipped(true);
                    setAttackPower(attackPower + bonus);
                }
                break;
            case "ARMOR":
                if (!isArmorEquipped()) {
                    setArmorEquipped(true);
                    setDefensePoints(defensePoints + bonus);
                }
                break;
            case "HELM":
                if (!isHelmEquipped()) {
                    setHelmEquipped(true);
                    setHitPoints(hitPoints + bonus);
                }
                break;
            default:
        }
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

    public boolean isInFight() {
        return inFight;
    }

    public void setInFight(boolean inFight) {
        this.inFight = inFight;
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
