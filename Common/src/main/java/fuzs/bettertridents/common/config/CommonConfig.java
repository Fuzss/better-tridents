package fuzs.bettertridents.common.config;

import fuzs.puzzleslib.common.api.config.v3.Config;
import fuzs.puzzleslib.common.api.config.v3.ConfigCore;

public class CommonConfig implements ConfigCore {
    @Config(description = "Makes the impaling enchantment apply to any creature in contact with rain or water.",
            gameRestart = true)
    public boolean boostImpaling = true;
    @Config(description = "Tridents can be repaired in an anvil using prismarine shards and prismarine crystals.",
            gameRestart = true)
    public boolean repairTridents = true;
    @Config(description = "Gives the trident a spear-like jab attack animation and slightly extended reach.",
            gameRestart = true)
    public boolean meleeJab = true;
}
