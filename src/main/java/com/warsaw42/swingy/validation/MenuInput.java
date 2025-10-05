package com.warsaw42.swingy.validation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/* DESIGNED FOR CONSOLE VIEW */

public final class MenuInput {
        @NotBlank(message = "Please type something.")
        @Pattern(regexp = "[NLQ]", flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "Use N (New), L (Load), or Q (Quit).")
        String command;

        public MenuInput(String command) { this.command = command; }
}
