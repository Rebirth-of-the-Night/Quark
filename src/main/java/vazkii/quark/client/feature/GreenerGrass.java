/**
 * This class was created by <Vazkii>. It's distributed as
 * part of the Quark Mod. Get the Source Code in github:
 * https://github.com/Vazkii/Quark
 *
 * Quark is Open Source and distributed under the
 * CC-BY-NC-SA 3.0 License: https://creativecommons.org/licenses/by-nc-sa/3.0/deed.en_GB
 *
 * File Created @ [09/04/2016, 22:38:05 (GMT)]
 */
package vazkii.quark.client.feature;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import vazkii.quark.base.module.Feature;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

public class GreenerGrass extends Feature {

    public static boolean affectFoliage;
    public static boolean alphaGrass;
    public static boolean absoluteValues;
    public static int redShift, greenShift, blueShift;

    private static String[] biomeBlacklistNames;
    private static Set<Biome> biomeBlacklist = Collections.emptySet();

    @Override
    public void setupConfig() {
        affectFoliage = loadPropBool("Should affect foliage", "", true);
        alphaGrass = loadPropBool("Alpha grass",
                "Sets the grass color to be a \"Minecraft Alpha\" tone.\nThis will override all manual shift values.",
                false);
        absoluteValues = loadPropBool("Treat shifts as absolute and ignore biome colors", "", false);
        redShift = loadPropInt("Shift reds by", "", -30);
        greenShift = loadPropInt("Shift greens by", "", 30);
        blueShift = loadPropInt("Shift blues by", "", -30);

        biomeBlacklistNames = loadPropStringList("Biome blacklist",
                "Biomes whose grass and foliage keep their own colors, such as biomes that are meant to look pale or dead.",
                new String[] { "palebloom:pale_garden" });
        resolveBiomeBlacklist();
    }

    @Override
    public void postInit() {
        resolveBiomeBlacklist();
    }

    private static void resolveBiomeBlacklist() {
        Set<Biome> biomes = Collections.newSetFromMap(new IdentityHashMap<>());
        for (String name : biomeBlacklistNames) {
            Biome biome = ForgeRegistries.BIOMES.getValue(new ResourceLocation(name));
            if (biome != null)
                biomes.add(biome);
        }
        biomeBlacklist = biomes;
    }

    public static int getGrassColor(Biome biome, int color) {
        return biomeBlacklist.contains(biome) ? color : shift(color);
    }

    public static int getFoliageColor(Biome biome, int color) {
        return !affectFoliage || biomeBlacklist.contains(biome) ? color : shift(color);
    }

    private static int shift(int color) {
        if (absoluteValues)
            return clamp(redShift) << 16 | clamp(greenShift) << 8 | clamp(blueShift);

        int r = clamp((color >> 16 & 0xFF) + (alphaGrass ? 30 : redShift));
        int g = clamp((color >> 8 & 0xFF) + (alphaGrass ? 120 : greenShift));
        int b = clamp((color & 0xFF) + (alphaGrass ? 30 : blueShift));
        return r << 16 | g << 8 | b;
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(0xFF, value));
    }

    @Override
    public String[] getIncompatibleMods() {
        return new String[] { "sereneseasons" };
    }

}
