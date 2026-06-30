package net.dewteereeum.aquaticaspirations.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record FishSize(String name, int size, int foodConsumption) {

    public static final Codec<FishSize> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.fieldOf("name").forGetter(FishSize::name),
                    Codec.INT.fieldOf("size").forGetter(FishSize::size),
                    Codec.INT.fieldOf("foodConsumption").forGetter(FishSize::foodConsumption)
            ).apply(instance, FishSize::new)
    );

    public static final StreamCodec<ByteBuf, FishSize> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, FishSize::name,
            ByteBufCodecs.INT, FishSize::size,
            ByteBufCodecs.INT, FishSize::foodConsumption,
            FishSize::new
    );

    public String getTooltip(){
        return "tooltip.aquaticaspirations.tooltip." + name().toLowerCase();
    }
}
