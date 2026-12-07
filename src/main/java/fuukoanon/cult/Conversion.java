package fuukoanon.cult;


import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;

public final class Conversion {
    public static final AttachmentType<Boolean> CONVERTED = AttachmentRegistry.<Boolean>builder()
            .persistent(com.mojang.serialization.Codec.BOOL)
            .initializer(() -> false)
            .buildAndRegister(Identifier.fromNamespaceAndPath("cult", "converted"));

    private Conversion() {
    }
}