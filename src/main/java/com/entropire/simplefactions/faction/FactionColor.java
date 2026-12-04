package com.entropire.simplefactions.faction;

import com.entropire.simplefactions.objects.Result;

public record FactionColor(String value) {
    private static final String PATTERN = "^#[a-fA-F0-9]{6}$";

    public FactionColor {
        if (value == null || !value.matches(PATTERN)) {
            throw new IllegalArgumentException("Invalid faction color: " + value);
        }
    }

    public static Result<FactionColor> parse(String input) {
        if (input == null || input.isBlank()) return new Result.Failure<>("A faction color can't be empty.");
        if (!input.matches(PATTERN)) return new Result.Failure<>("A faction color must be a hex color like #ff0000.");
        return new Result.Success<>(new FactionColor(input.toLowerCase()));
    }

    @Override
    public String toString() { return value; }
}
    