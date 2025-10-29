package com.warsaw42.swingy.map;

import com.warsaw42.swingy.entity.coordinates.Coordinates;
import com.warsaw42.swingy.entity.player.Player;
import com.warsaw42.swingy.entity.villain.Villain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Map {
    private int size;
    private List<Villain> villains = new ArrayList<>();
    private final Random rand = new Random();

    public Map(int size) {
        this.size = size;
    }

    private double distanceFromCenter(int x, int y, int center) {
        int dx = x - center;
        int dy = y - center;
        return Math.sqrt((double) dx * dx + dy * dy);
    }

    private int scaleVillainPower(int heroLevel, double distance) {
        double distFactor = 1.0 + (distance / (size / 2.0)) * 0.2;

        double base = heroLevel * 2.8 + Math.pow(heroLevel, 1.25);
        double randFactor = 0.9 + rand.nextDouble() * 0.2;

        return (int) Math.max(1, base * distFactor * randFactor);
    }

    private void spawnBorderVillains(int heroLevel, int center) {
        for (int i = 1; i < size - 1; i++) {
            villains.add(new Villain(scaleVillainPower(heroLevel, center), new Coordinates(i, 0)));
            villains.add(new Villain(scaleVillainPower(heroLevel, center), new Coordinates(i, size - 1)));
            villains.add(new Villain(scaleVillainPower(heroLevel, center), new Coordinates(0, i)));
            villains.add(new Villain(scaleVillainPower(heroLevel, center), new Coordinates(size - 1, i)));
        }
    }

    private void spawnInnerVillains(int heroLevel, int center) {
        for (int y = 1; y < size - 1; y++) {
            for (int x = 1; x < size - 1; x++) {
                if (x == center && y == center)
                    continue;

                if (heroLevel == 1 || rand.nextDouble() < 0.30) {
                    double distance = distanceFromCenter(x, y, center);
                    int villainPower = scaleVillainPower(heroLevel, distance);
                    if (rand.nextDouble() < 0.08) {
                        villainPower *= 2; // -> miniboss :)
                    }
                    villains.add(new Villain(villainPower, new Coordinates(x, y)));
                }
            }
        }
    }

    public void spawnVillains(final int heroLevel) {
        int center = size / 2;

        spawnBorderVillains(heroLevel, center);
        spawnInnerVillains(heroLevel, center);
    }

    public Villain isPlayerOnEnemyPos(Player player) {
        Coordinates playerPos = player.getCoordinates();
        int playerX = playerPos.getX();
        int playerY = playerPos.getY();

        for (Villain v: villains) {
            Coordinates villainPos = v.getCoordinates();
            int villainX = villainPos.getX();
            int villainY = villainPos.getY();
            if (playerX == villainX && playerY == villainY) {
                player.setInFight(true);
                return v;
            }
        }
        return null;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public List<Villain> getVillains() {
        return villains;
    }

    public void setVillains(List<Villain> villains) {
        this.villains = villains;
    }
}
