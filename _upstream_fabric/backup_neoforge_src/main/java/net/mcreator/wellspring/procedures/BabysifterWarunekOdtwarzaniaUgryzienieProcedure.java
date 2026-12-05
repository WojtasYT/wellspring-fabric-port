package net.mcreator.wellspring.procedures;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class BabysifterWarunekOdtwarzaniaUgryzienieProcedure {
    public static boolean execute() {
        Entity entity = Minecraft.getInstance().crosshairPickEntity;
        if (entity == null) {
            entity = Minecraft.getInstance().level.getEntitiesOfClass(LivingEntity.class, 
                Minecraft.getInstance().player.getBoundingBox().inflate(32))
                .stream().filter(e -> e.getType().toString().contains("babysifter")).findFirst().orElse(null);
        }
        if (entity instanceof LivingEntity _livingEntity) {
            return _livingEntity.swingTime > 0;
        }
        return false;
    }
}
