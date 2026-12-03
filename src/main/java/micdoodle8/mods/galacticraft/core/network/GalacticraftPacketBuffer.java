package micdoodle8.mods.galacticraft.core.network;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.Utf8String;

public final class GalacticraftPacketBuffer
{
    private GalacticraftPacketBuffer()
    {
    }

    public static String readString(ByteBuf buffer)
    {
        return Utf8String.read(buffer, Short.MAX_VALUE);
    }

    public static void writeString(ByteBuf buffer, String value)
    {
        Utf8String.write(buffer, value, Short.MAX_VALUE);
    }

    public static byte[] readBytes(ByteBuf buffer)
    {
        int length = buffer.readInt();
        if (length < 0 || length > buffer.readableBytes())
        {
            throw new DecoderException("Invalid Galacticraft packet byte array length: " + length);
        }

        byte[] bytes = new byte[length];
        buffer.readBytes(bytes);
        return bytes;
    }

    public static CompoundTag readCompound(ByteBuf buffer) throws IOException
    {
        byte[] compressed = readBytes(buffer);
        if (compressed.length == 0)
        {
            return null;
        }
        return NbtIo.readCompressed(new ByteArrayInputStream(compressed), NbtAccounter.defaultQuota());
    }

    public static void writeCompound(ByteBuf buffer, CompoundTag tag) throws IOException
    {
        if (tag == null)
        {
            buffer.writeInt(0);
            return;
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        NbtIo.writeCompressed(tag, output);
        byte[] bytes = output.toByteArray();
        buffer.writeInt(bytes.length);
        buffer.writeBytes(bytes);
    }
}
