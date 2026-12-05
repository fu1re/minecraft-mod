package com.settings1.mixin;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyBinding.class)
public interface KeyBindingAccessor {
    @Accessor("timesPressed") int settings1$getTimesPressed();
    @Accessor("timesPressed") void settings1$setTimesPressed(int value);
    @Accessor("boundKey") InputUtil.Key settings1$getBoundKey();
}
