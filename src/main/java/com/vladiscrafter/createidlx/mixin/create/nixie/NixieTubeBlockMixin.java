package com.vladiscrafter.createidlx.mixin.create.nixie;

import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlock;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlockEntity;
import com.vladiscrafter.createidlx.util.bridge.NixieTubeBlockEntityInternalCustomTextHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NixieTubeBlock.class)
public class NixieTubeBlockMixin {
    @Inject(method = "useItemOn", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/equipment/clipboard/ClipboardEntry;getLastViewedEntries(Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;", shift = At.Shift.AFTER))
    private void createidlx$clearInternalCustomTextOnClipboardUse(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                                                  InteractionHand hand, BlockHitResult hitResult,
                                                                  CallbackInfoReturnable<ItemInteractionResult> cir) {
        NixieTubeBlock.walkNixies(level, pos, false, (currentPos, rowPosition) -> {
            if (level.getBlockEntity(currentPos) instanceof NixieTubeBlockEntity nixie)
                ((NixieTubeBlockEntityInternalCustomTextHolder) nixie).createidlx$setInternalCustomText("");
        });
    }
}
