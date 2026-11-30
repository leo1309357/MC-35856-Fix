package com.causefficts.mc35856fix;

import java.lang.reflect.Field;
import java.util.Map;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SoundManager;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

public final class MusicPlayback
{
    private static final Field SOUND_MANAGER =
            ReflectionHelper.findField(SoundHandler.class, "sndManager", "field_147694_f");
    private static final Field TRACKED_SOUNDS =
            ReflectionHelper.findField(SoundManager.class, "invPlayingSounds", "field_148630_i");

    private MusicPlayback()
    {
    }

    public static boolean isTracked(SoundHandler handler, ISound music)
    {
        try
        {
            Object manager = SOUND_MANAGER.get(handler);
            Map<?, ?> trackedSounds = (Map<?, ?>) TRACKED_SOUNDS.get(manager);
            // Registration happens before asynchronous playback starts. SoundManager removes
            // finished sources, and requests rejected before registration can still be retried.
            return trackedSounds.containsKey(music);
        }
        catch (IllegalAccessException exception)
        {
            throw new IllegalStateException("Cannot read sound registrations", exception);
        }
    }
}
