package com.jellyrekt.goldstandard.economy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import net.milkbowl.vault2.economy.Economy;
import org.bukkit.plugin.ServicesManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EconomyLookupTests {

    private static final String PLUGIN_NAME = "GoldStandard";

    private ServicesManager services;

    @BeforeEach
    void setUp() {
        services = mock(ServicesManager.class);
    }

    @Test
    void findsNothingWithoutAProvider() {
        EconomyLookup lookup = new EconomyLookup(services, PLUGIN_NAME, Optional.empty());

        assertTrue(lookup.economy().isEmpty());
    }

    @Test
    void findsTheProviderRegisteredAtTheTimeOfEachCall() {
        Economy first = mock(Economy.class);
        Economy replacement = mock(Economy.class);
        when(services.load(Economy.class)).thenReturn(null, first, replacement);
        EconomyLookup lookup = new EconomyLookup(services, PLUGIN_NAME, Optional.empty());

        assertTrue(lookup.economy().isEmpty());
        assertSame(first, lookup.economy().orElseThrow());
        assertSame(replacement, lookup.economy().orElseThrow());
    }

    @Test
    void usesTheConfiguredCurrencyWhenTheProviderHasIt() {
        Economy economy = mock(Economy.class);
        when(economy.hasCurrency("Gold")).thenReturn(true);
        when(economy.getDefaultCurrency(PLUGIN_NAME)).thenReturn("Dollar");
        EconomyLookup lookup = new EconomyLookup(services, PLUGIN_NAME, Optional.of("Gold"));

        assertEquals(Optional.of("Gold"), lookup.currency(economy));
    }

    @Test
    void findsNoCurrencyRatherThanTheDefaultWhenTheConfiguredOneIsMissing() {
        Economy economy = mock(Economy.class);
        when(economy.hasCurrency("Gold")).thenReturn(false);
        when(economy.getDefaultCurrency(PLUGIN_NAME)).thenReturn("Dollar");
        EconomyLookup lookup = new EconomyLookup(services, PLUGIN_NAME, Optional.of("Gold"));

        assertEquals(Optional.empty(), lookup.currency(economy));
    }

    @Test
    void usesTheProvidersDefaultCurrencyForGoldStandardWhenNoneIsConfigured() {
        Economy economy = mock(Economy.class);
        when(economy.getDefaultCurrency(PLUGIN_NAME)).thenReturn("Dollar");
        EconomyLookup lookup = new EconomyLookup(services, PLUGIN_NAME, Optional.empty());

        assertEquals(Optional.of("Dollar"), lookup.currency(economy));
    }
}
