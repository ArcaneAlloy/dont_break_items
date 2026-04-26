package fr.shoqapik.brokenitems;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

@Mod(BrokenItemsMod.MODID)
public class BrokenItemsMod {

    public static final String MODID = "brokenitems";

    public BrokenItemsMod() {
        MinecraftForge.EVENT_BUS.register(new BrokenItemsEvents());
    }
}
