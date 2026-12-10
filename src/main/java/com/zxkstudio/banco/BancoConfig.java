package com.zxkstudio.banco;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Config del servidor: <mundo>/serverconfig/banco-server.toml
 * Se puede editar sin recompilar el mod.
 */
public final class BancoConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue ENTIDAD_PROBABILIDAD;
    public static final ForgeConfigSpec.IntValue ENTIDAD_MIN;
    public static final ForgeConfigSpec.IntValue ENTIDAD_MAX;

    public static final ForgeConfigSpec.DoubleValue MINERAL_PROBABILIDAD;
    public static final ForgeConfigSpec.IntValue MINERAL_MIN;
    public static final ForgeConfigSpec.IntValue MINERAL_MAX;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Monedas de cobre al matar cualquier entidad (no cuenta jugadores ni soportes de armadura)").push("entidades");
        ENTIDAD_PROBABILIDAD = b.comment("Probabilidad de soltar monedas (0.0 a 1.0). 0.6 = 60%")
                .defineInRange("probabilidad", 0.6, 0.0, 1.0);
        ENTIDAD_MIN = b.comment("Mínimo de monedas de cobre").defineInRange("minimo", 3, 0, 64);
        ENTIDAD_MAX = b.comment("Máximo de monedas de cobre").defineInRange("maximo", 5, 0, 64);
        b.pop();

        b.comment("Monedas de cobre al picar cualquier mineral (tag forge:ores, incluye minerales de otros mods)").push("minerales");
        MINERAL_PROBABILIDAD = b.comment("Probabilidad de soltar monedas (0.0 a 1.0). 0.4 = 40%")
                .defineInRange("probabilidad", 0.4, 0.0, 1.0);
        MINERAL_MIN = b.comment("Mínimo de monedas de cobre").defineInRange("minimo", 3, 0, 64);
        MINERAL_MAX = b.comment("Máximo de monedas de cobre").defineInRange("maximo", 10, 0, 64);
        b.pop();

        SPEC = b.build();
    }

    private BancoConfig() {}
}
