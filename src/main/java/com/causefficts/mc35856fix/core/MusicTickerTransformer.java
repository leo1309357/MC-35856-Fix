package com.causefficts.mc35856fix.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public final class MusicTickerTransformer implements IClassTransformer
{
    private static final Logger LOGGER = LogManager.getLogger("MC-35856-Fix");
    private static final String SOUND_HANDLER = "net/minecraft/client/audio/SoundHandler";
    private static final String SOUND_ARGUMENT = "Lnet/minecraft/client/audio/ISound;";

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass)
    {
        if (basicClass == null || !"net.minecraft.client.audio.MusicTicker".equals(transformedName))
        {
            return basicClass;
        }

        ClassNode ticker = new ClassNode();
        new ClassReader(basicClass).accept(ticker, 0);
        for (MethodNode method : ticker.methods)
        {
            if (!"()V".equals(method.desc)
                    || !("update".equals(method.name) || "func_73660_a".equals(method.name)))
            {
                continue;
            }

            for (AbstractInsnNode instruction : method.instructions.toArray())
            {
                if (instruction.getOpcode() != Opcodes.INVOKEVIRTUAL)
                {
                    continue;
                }

                MethodInsnNode call = (MethodInsnNode) instruction;
                if (SOUND_HANDLER.equals(call.owner) && ("(" + SOUND_ARGUMENT + ")Z").equals(call.desc)
                        && ("isSoundPlaying".equals(call.name) || "func_147692_c".equals(call.name)))
                {
                    // The original receiver and sound are already on the operand stack.
                    method.instructions.set(call, new MethodInsnNode(Opcodes.INVOKESTATIC,
                            "com/causefficts/mc35856fix/MusicPlayback", "isTracked",
                            "(L" + SOUND_HANDLER + ";" + SOUND_ARGUMENT + ")Z", false));
                    ClassWriter writer = new ClassWriter(0);
                    ticker.accept(writer);
                    LOGGER.info("Patched MusicTicker background music tracking");
                    return writer.toByteArray();
                }
            }
        }

        LOGGER.warn("MusicTicker playback check was not found. The MC-35856 patch was skipped.");
        return basicClass;
    }
}
