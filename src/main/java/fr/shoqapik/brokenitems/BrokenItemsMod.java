package fr.shoqapik.brokenitems;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(BrokenItemsMod.MODID)
public class BrokenItemsMod {

    public static final String MODID = "brokenitems";

    public BrokenItemsMod(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.register(new BrokenItemsEvents());
    }
}
