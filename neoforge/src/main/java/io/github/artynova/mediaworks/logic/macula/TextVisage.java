package io.github.artynova.mediaworks.logic.macula;

import at.petrak.hexcasting.api.casting.iota.Iota;
import io.github.artynova.mediaworks.api.logic.macula.Visage;
import io.github.artynova.mediaworks.api.logic.macula.VisageType;
import io.github.artynova.mediaworks.interop.moreiotas.MoreIotasInterop;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonParser;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class TextVisage extends Visage {
    public static final int UNLIMITED_SIZE = -1;
    public static final String TEXT_TAG = "text";
    public static final String WIDTH_TAG = "width";
    public static final String HEIGHT_TAG = "height";
    public static VisageType<TextVisage> TYPE = new VisageType<>() {
        @Override
        public TextVisage deserializeData(CompoundTag compound) {
            if (!compound.contains(TEXT_TAG, net.minecraft.nbt.Tag.TAG_STRING)
                    || !compound.contains(WIDTH_TAG, net.minecraft.nbt.Tag.TAG_INT)
                    || !compound.contains(HEIGHT_TAG, net.minecraft.nbt.Tag.TAG_INT)) return null;
            Component text;
            try {
                text = ComponentSerialization.CODEC.parse(JsonOps.INSTANCE,
                        JsonParser.parseString(compound.getString(TEXT_TAG))).result().orElse(null);
            } catch (com.google.gson.JsonParseException exception) {
                return null;
            }
            if (text == null) return null;
            int width = compound.getInt(WIDTH_TAG);
            int height = compound.getInt(HEIGHT_TAG);
            if (width == -1 && height == -1) return new TextVisage(text);
            if (width < 0 || height < 0) return null;
            return new TextVisage(text, width, height);
        }

        @Override
        public @NotNull CompoundTag serializeData(TextVisage visage) {
            CompoundTag compound = new CompoundTag();
            compound.putString(TEXT_TAG, ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, visage.getText()).getOrThrow().toString());
            compound.putInt(WIDTH_TAG, visage.getWidth());
            compound.putInt(HEIGHT_TAG, visage.getHeight());
            return compound;
        }
    };

    private final Component text;
    private final int width;
    private final int height;

    /**
     * Constructs a bounded text visage.
     * For an unbounded instance, use {@link #TextVisage(Component)}
     */
    public TextVisage(Component text, int width, int height) {
        super(TYPE);
        this.text = text;
        if (width < 0) {
            throw new IllegalArgumentException("Illegal TextVisage width: " + width);
        }
        this.width = width;
        if (height < 0) {
            throw new IllegalArgumentException("Illegal TextVisage height: " + height);
        }
        this.height = height;
    }

    public TextVisage(Component text) {
        super(TYPE);
        this.text = text;
        this.width = UNLIMITED_SIZE;
        this.height = UNLIMITED_SIZE;
    }

    public static Component captureText(Iota iota) {
        if (MoreIotasInterop.isPresent() && MoreIotasInterop.isStringIota(iota)) {
            return MoreIotasInterop.captureStringIota(iota);
        }
        return iota.display();
    }

    public Component getText() {
        return text;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    @Override
    public MutableComponent displayOnStack() {
        if (getWidth() == -1) return Component.translatable("mediaworks.visage.text.unbounded");
        else return Component.translatable("mediaworks.visage.text.bounded", getWidth(), getHeight());
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        TextVisage visage = (TextVisage) other;
        return getWidth() == visage.getWidth() && getHeight() == visage.getHeight() && Objects.equals(getText(), visage.getText());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getText(), getWidth(), getHeight());
    }
}
