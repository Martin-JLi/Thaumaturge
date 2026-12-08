package com.leclowndu93150.thaumaturge.platform.mixin.transfer;

import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.transaction.TransactionBridge;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs NeoForge root-commit callbacks right after Fabric pops a transaction off the stack ({@code currentDepth--}), so
 * they run outside any transaction (and may open new ones), as on NeoForge, whichever API opened the root.
 */
@Mixin(targets = "net.fabricmc.fabric.impl.transfer.transaction.TransactionManagerImpl$TransactionImpl", remap = false)
public abstract class FabricTransactionCloseMixin {
    @Inject(method = "close(Lnet/fabricmc/fabric/api/transfer/v1/transaction/TransactionContext$Result;)V", at = @At(value = "FIELD", target = "Lnet/fabricmc/fabric/impl/transfer/transaction/TransactionManagerImpl;currentDepth:I", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
    private void thaumaturge$afterPop(CallbackInfo ci) {
        TransactionBridge.afterFabricTransactionClosed();
    }
}
