package dev.simulated_team.simulated.data;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * PORT-NOTE(mc26.1): stand-in for Create 6.0.10's {@code com.simibubi.create.foundation.data.recipe.CommonMetal},
 * which Create Fly doesn't have. Upstream Simulated 1.3.2 uses it in datagen recipes for the {@code c:} metal tags.
 * Only datagen code uses it (datagen is stubbed on 26.1, see PORTING-26.1.md).
 */
public enum CommonMetal {
    IRON("iron"),
    GOLD("gold"),
    COPPER("copper"),
    BRASS("brass"),
    ZINC("zinc");

    public final TagKey<Item> ingots;
    public final TagKey<Item> nuggets;
    public final TagKey<Item> plates;

    CommonMetal(final String name) {
        this.ingots = tag("ingots/" + name);
        this.nuggets = tag("nuggets/" + name);
        this.plates = tag("plates/" + name);
    }

    private static TagKey<Item> tag(final String path) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", path));
    }
}
