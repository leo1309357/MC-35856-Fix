package com.causefficts.mc35856fix.core;

import java.util.Map;
import net.minecraftforge.fml.relauncher.FMLLaunchHandler;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

@IFMLLoadingPlugin.Name("MC-35856-Fix")
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.SortingIndex(1001) // Run after Forge's runtime deobfuscation.
@IFMLLoadingPlugin.TransformerExclusions("com.causefficts.mc35856fix.core")
public final class MusicFixLoadingPlugin implements IFMLLoadingPlugin
{
    @Override
    public String[] getASMTransformerClass()
    {
        return FMLLaunchHandler.side().isClient()
                ? new String[] {"com.causefficts.mc35856fix.core.MusicTickerTransformer"}
                : new String[0];
    }

    @Override
    public String getModContainerClass()
    {
        return null;
    }

    @Override
    public String getSetupClass()
    {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data)
    {
    }

    @Override
    public String getAccessTransformerClass()
    {
        return null;
    }
}
