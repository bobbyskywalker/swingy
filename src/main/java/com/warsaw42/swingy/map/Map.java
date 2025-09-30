package com.warsaw42.swingy.map;

import com.warsaw42.swingy.villain.Villain;

import java.util.List;

public class Map {
    private int size;
    private List<Villain> villains;

    public Map(int size) {
        this.size = size;
    }

    public void spawnVillains() {
        // TODO: randomly spawn villains on the map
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
