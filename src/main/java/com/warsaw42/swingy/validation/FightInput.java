package com.warsaw42.swingy.validation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class FightInput {
    @NotBlank(message = "Please type a valid command: RUN or FIGHT")
    @Pattern(
            regexp = "^(FIGHT|RUN)$",
            flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "Please type a valid command: RUN or FIGHT"
    )
    private final String heroFightCommand;

    public FightInput(final String command) {
        heroFightCommand = command;
    }

    public String getHeroFightCommand() {
        return heroFightCommand;
    }
}
