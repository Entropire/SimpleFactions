package com.entropire.simplefactions.testharness.framework;

import java.util.Arrays;
import java.util.List;

public final class ListedNames {

    private static final String BULLET = "• ";

    private ListedNames() {}

    public static List<String> of(String chatText) {
        return Arrays.stream(chatText.split("\\R"))
                .filter(line -> line.startsWith(BULLET))
                .map(line -> line.substring(BULLET.length()).trim())
                .toList();
    }
}
