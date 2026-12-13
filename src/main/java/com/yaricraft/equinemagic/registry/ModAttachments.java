package com.yaricraft.equinemagic.registry;

import com.yaricraft.equinemagic.EquineMagic;
import com.yaricraft.equinemagic.player.EquineMagicPlayer;
import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EquineMagic.MODID);

    public static final Supplier<AttachmentType<EquineMagicPlayer>> PLAYER = ATTACHMENTS.register("player",
            () -> AttachmentType.builder(() -> EquineMagicPlayer.DEFAULT)
                    .serialize(EquineMagicPlayer.CODEC)
                    .sync((holder, to) -> holder == to, EquineMagicPlayer.STREAM_CODEC)
                    .copyOnDeath()
                    .build());

    private ModAttachments() {}
}
