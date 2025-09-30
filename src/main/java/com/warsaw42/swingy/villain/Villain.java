package com.warsaw42.swingy.villain;

import com.warsaw42.swingy.coordinates.Coordinates;

public class Villain {
    private int power;
    private Coordinates coordinates;

    public Villain(int power, Coordinates coordinates) {
        this.power = power;
        this.coordinates = coordinates;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
    }

    public int getPower() {
        return power;
    }

    public void setPower(int power) {
        this.power = power;
    }
}
