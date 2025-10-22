package com.warsaw42.swingy.validation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class HeroSelectionInput {
    @NotBlank(message = "Please type a number.")
    @Pattern(
            regexp = "^\\d+$",
            message = "Please type a valid numeric hero ID"
    )
    private final String heroID;

    public HeroSelectionInput(final String command) {
        heroID = command;
    }

    public String getHeroID() {
        return heroID;
    }
}
