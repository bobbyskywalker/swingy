package com.warsaw42.swingy.validation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class MovementInput {
    @NotBlank(message = "Please type direction to move (N, S, W, E)")
    @Pattern(
            regexp = "^([NSWE])$",
            flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "Please type direction to move (N, S, W, E)"
    )
    private final String heroMovementDir;

    public MovementInput(final String command) {
        heroMovementDir = command;
    }

    public String getHeroMovementDir() {
        return heroMovementDir;
    }
}
