package dev.lobster.mixin;

import dev.lobster.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ClientInformation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Segna il giocatore come utente Lobster usando il bit libero (0x80) delle
 * opzioni skin, che il server inoltra gia' agli altri giocatori.
 */
@Mixin(ClientInformation.class)
public class ClientInformationMixin {
    @Shadow @Final @Mutable
    private int modelCustomisation;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void lobster$mark(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        // solo le informazioni create da questo client, non quelle ricevute da un server LAN
        if (mc != null && mc.isSameThread() && Module.USERS.enabled) {
            modelCustomisation |= 0x80;
        }
    }
}
