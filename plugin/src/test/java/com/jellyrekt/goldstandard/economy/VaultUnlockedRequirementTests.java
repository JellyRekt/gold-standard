package com.jellyrekt.goldstandard.economy;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VaultUnlockedRequirementTests {

    @Test
    void passesWhenVaultUnlockedsEconomyIsLoadable() {
        VaultUnlockedRequirement requirement =
                new VaultUnlockedRequirement(name -> name.equals("net.milkbowl.vault2.economy.Economy"));

        assertDoesNotThrow(requirement::check);
    }

    @Test
    void failsNamingVaultUnlockedWhenItsEconomyIsNotLoadable() {
        VaultUnlockedRequirement requirement = new VaultUnlockedRequirement(name -> false);

        IllegalStateException failure = assertThrows(IllegalStateException.class, requirement::check);

        assertTrue(failure.getMessage().contains("VaultUnlocked is required"));
    }
}
