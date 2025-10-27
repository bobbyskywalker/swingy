package com.warsaw42.swingy.validation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class MovementInput {
    @NotBlank(message = "Please type a direction (N, S, W, E) or 'SAVE' to save the game")
    @Pattern(
            regexp = "^(?i)([NSWE]|SAVE|WINDOW)$",
            message = "Please type a direction (N, S, W, E) or 'SAVE' to save the game"
    )
    private final String heroMovementDir;

    public MovementInput(final String command) {
        heroMovementDir = command;
    }

    public String getHeroMovementDir() {
        return heroMovementDir;
    }
}
