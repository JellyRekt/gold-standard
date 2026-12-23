package com.jellyrekt.goldstandard.economy;

import java.util.function.Predicate;

public final class VaultUnlockedRequirement {

    // A name, not Economy.class: the class literal itself fails to resolve under legacy Vault.
    private static final String ECONOMY_CLASS = "net.milkbowl.vault2.economy.Economy";

    private final Predicate<String> classLoadable;

    public VaultUnlockedRequirement(Predicate<String> classLoadable) {
        this.classLoadable = classLoadable;
    }

    public void check() {
        if (!classLoadable.test(ECONOMY_CLASS)) {
            throw new IllegalStateException(String.format(
                    "VaultUnlocked is required, but %s isn't available. Legacy Vault isn't supported: "
                            + "install VaultUnlocked instead", ECONOMY_CLASS));
        }
    }
}
