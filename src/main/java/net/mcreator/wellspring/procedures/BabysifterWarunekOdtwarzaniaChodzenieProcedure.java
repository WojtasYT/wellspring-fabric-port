package net.mcreator.wellspring.procedures;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public class BabysifterWarunekOdtwarzaniaChodzenieProcedure {
    public static boolean execute() {
        Entity entity = Minecraft.getInstance().crosshairPickEntity;
        if (entity == null) {
            entity = Minecraft.getInstance().level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, 
                Minecraft.getInstance().player.getBoundingBox().inflate(32))
                .stream().filter(e -> e.getType().toString().contains("babysifter")).findFirst().orElse(null);
        }
        if (entity == null) return false;
        return Math.abs(entity.getDeltaMovement().x()) > 0.01 || Math.abs(entity.getDeltaMovement().z()) > 0.01;
    }
}
