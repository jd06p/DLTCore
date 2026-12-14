package com.jonathan.chatoverhaul.mixin.rus;

import net.mcreator.interpritation.init.ThebrokenscriptModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = {
        "net.mcreator.interpritation.procedures.EventEngineProcedure",
        "net.mcreator.interpritation.procedures.ForcerandomeventProcedure",
        "net.mcreator.interpritation.procedures.CircuitOnEntityTickUpdateProcedure",
        "net.mcreator.interpritation.procedures.TheBrokenEndOnEntityTickUpdateProcedure",
        "net.mcreator.interpritation.procedures.NothingiswatchingchasePriObnovlieniiTikaSushchnostiProcedure",
        "net.mcreator.interpritation.procedures.SiluetChasePriObnovlieniiTikaSushchnostiProcedure",
        "net.mcreator.interpritation.procedures.NulllPriObnovlieniiTikaSushchnostiProcedure",
        "net.mcreator.interpritation.procedures.NullEndgameOnEntityTickUpdateProcedure",
        "net.mcreator.interpritation.procedures.CurvedOnEntityTickUpdateProcedure",
        "net.mcreator.interpritation.procedures.CurvedOnInitialEntitySpawnProcedure",
        "net.mcreator.interpritation.procedures.NullMiningOnEntityTickUpdateProcedure",
        "net.mcreator.interpritation.procedures.NullBaseInvadeOnEntityTickUpdateProcedure",
        "net.mcreator.interpritation.procedures.SubAnomaly1OnEntityTickUpdateProcedure",
        "net.mcreator.interpritation.procedures.FollowOnEntityTickUpdateProcedure",
        "net.mcreator.interpritation.procedures.TheBrokenEndOverhaulStalkOnEntityTickUpdateProcedure",
        "net.mcreator.interpritation.procedures.TicktestOnEntityTickUpdateProcedure",
        "net.mcreator.interpritation.procedures.PhysicalStacktraceOnTickUpdateProcedure"
}, remap = false)
abstract class RusPropertyBlockMixin {
    @Unique
    private static final String dltcore$EVENT_ENGINE =
            "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V";

    @Redirect(method = "execute", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/LevelAccessor;m_46961_(Lnet/minecraft/core/BlockPos;Z)Z"),
            require = 0)
    private static boolean dltcore$preserveBlocks(LevelAccessor level, BlockPos pos, boolean drops) {
        return false;
    }

    @Redirect(method = {"execute", dltcore$EVENT_ENGINE}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/LevelAccessor;m_7731_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"),
            require = 0)
    private static boolean dltcore$preserveOccupiedPositions(LevelAccessor level, BlockPos pos,
                                                           BlockState next, int flags) {
        var current = level.getBlockState(pos);
        boolean transientCleanup = next.isAir() && current.is(ThebrokenscriptModBlocks.PHYSICAL_STACKTRACE.get());
        return (current.isAir() || current == next || transientCleanup) && level.setBlock(pos, next, flags);
    }
}
