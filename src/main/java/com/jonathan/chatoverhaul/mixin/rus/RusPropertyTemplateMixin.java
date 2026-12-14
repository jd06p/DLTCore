package com.jonathan.chatoverhaul.mixin.rus;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = {
        "net.mcreator.interpritation.procedures.EventEngineProcedure",
        "net.mcreator.interpritation.procedures.ForcerandomeventProcedure",
        "net.mcreator.interpritation.procedures.HelloBlockDestroyedByPlayerProcedure",
        "net.mcreator.interpritation.procedures.VoiddOnEntityTickUpdateProcedure"
}, remap = false)
abstract class RusPropertyTemplateMixin {
    @Redirect(method = {
            "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
            "execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
            "execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V"
    }, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;m_230328_(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings;Lnet/minecraft/util/RandomSource;I)Z"))
    private static boolean dltcore$placePropInFreeSpace(StructureTemplate template, ServerLevelAccessor level,
                                                       BlockPos origin, BlockPos pivot, StructurePlaceSettings settings,
                                                       RandomSource random, int flags) {
        var box = template.getBoundingBox(settings, origin);
        for (var pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
            if (!level.getBlockState(pos).isAir()) return false;
        }
        return template.placeInWorld(level, origin, pivot, settings, random, flags);
    }
}
