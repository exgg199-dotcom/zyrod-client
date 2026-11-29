package com.zyrod.client.mixin;

import com.zyrod.client.module.ModuleManager;
import com.zyrod.client.module.movement.NoSlow;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityMixin {
    /** tickMovement icindeki ilk isUsingItem() cagrisi, esya kullanirken hizi %20'ye dusuren kontroldur. */
    @Redirect(method = "tickMovement", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z", ordinal = 0))
    private boolean zyrod$noSlow(ClientPlayerEntity self) {
        NoSlow ns = ModuleManager.INSTANCE.get(NoSlow.class);
        if (ns != null && ns.isEnabled()) return false;
        return self.isUsingItem();
    }
}
