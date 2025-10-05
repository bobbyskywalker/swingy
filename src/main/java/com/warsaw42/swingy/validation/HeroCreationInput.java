package com.warsaw42.swingy.validation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class HeroCreationInput {
        @NotBlank(message = "Please type a class.")
        @Pattern(
                regexp = "^(KNIGHT|ROGUE|NECROMANCER)$",
                flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "Please type the name of the class: KNIGHT, ROGUE, or NECROMANCER."
        )
        private final String heroClass;

        @NotBlank(message = "Please enter a hero name.")
        @Size(min = 3, max = 15, message = "Hero name must be between 3 and 15 characters.")
        @Pattern(
                regexp = "^[A-Za-z]+$",
                message = "Hero name must only contain letters."
        )
        private final String heroName;

        public HeroCreationInput(String heroClass, String heroName) {
            this.heroClass = heroClass;
            this.heroName = heroName;
        }

        public String getHeroClass() { return heroClass; }
        public String getHeroName() { return heroName; }
}
