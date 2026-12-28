package com.jellyrekt.goldstandard.commodity;

import java.util.Locale;
import org.bukkit.Material;

/**
 * A setting that names the material behind the economy, wherever it is stored. It turns the stored name
 * into a material that can work, and explains in the setting's own terms why one can't.
 */
public final class MaterialSetting {

    private final String description;
    private final String advice;

    public MaterialSetting(String description, String advice) {
        this.description = description;
        this.advice = advice;
    }

    /**
     * @throws IllegalStateException if the name is missing or names a material that can't back an economy
     */
    public Material material(String name) {
        if (name == null) {
            throw new IllegalStateException(String.format("%s is missing. %s", description, advice));
        }
        Material material = Material.matchMaterial(name.toLowerCase(Locale.ROOT));
        if (material == null) {
            throw invalid(name, "this server version has no material with that name");
        }
        if (material.isLegacy()) {
            throw invalid(name, "that is a legacy material. Use its current name");
        }
        if (!material.isItem()) {
            throw invalid(name, "that isn't an item");
        }
        return material;
    }

    private IllegalStateException invalid(String name, String reason) {
        return new IllegalStateException(
                String.format("%s is '%s', but %s. %s", description, name, reason, advice));
    }
}
