package com.daqem.uilib.client.sprite;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

/**
 * Backport of the {@code gui.scaling} section that newer Minecraft versions read from the {@code .mcmeta} file of a GUI
 * sprite. Minecraft 1.20.1 has no equivalent.
 */
public sealed interface GuiSpriteScaling {

    GuiSpriteScaling DEFAULT = new Stretch();
    Codec<GuiSpriteScaling> CODEC = Type.CODEC.dispatch(GuiSpriteScaling::type, Type::codec);
    MetadataSectionSerializer<GuiSpriteScaling> METADATA_SECTION = new MetadataSerializer();

    Type type();

    record Stretch() implements GuiSpriteScaling {

        static final Codec<Stretch> CODEC = Codec.unit(Stretch::new);

        @Override
        public Type type() {
            return Type.STRETCH;
        }
    }

    record Tile(int width, int height) implements GuiSpriteScaling {

        static final Codec<Tile> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ExtraCodecs.POSITIVE_INT.fieldOf("width").forGetter(Tile::width),
                ExtraCodecs.POSITIVE_INT.fieldOf("height").forGetter(Tile::height)
        ).apply(instance, Tile::new));

        @Override
        public Type type() {
            return Type.TILE;
        }
    }

    record NineSlice(int width, int height, Border border) implements GuiSpriteScaling {

        // Has to stay a map codec until the end, otherwise the dispatch codec looks for the fields inside "value".
        static final Codec<NineSlice> CODEC = RecordCodecBuilder.<NineSlice>mapCodec(instance -> instance.group(
                ExtraCodecs.POSITIVE_INT.fieldOf("width").forGetter(NineSlice::width),
                ExtraCodecs.POSITIVE_INT.fieldOf("height").forGetter(NineSlice::height),
                Border.CODEC.fieldOf("border").forGetter(NineSlice::border)
        ).apply(instance, NineSlice::new)).flatXmap(NineSlice::validate, NineSlice::validate).codec();

        private static DataResult<NineSlice> validate(NineSlice nineSlice) {
            Border border = nineSlice.border();
            if (border.left() + border.right() >= nineSlice.width()) {
                return DataResult.error(() -> "Nine-sliced texture has no horizontal center slice: "
                        + border.left() + " + " + border.right() + " >= " + nineSlice.width());
            }
            if (border.top() + border.bottom() >= nineSlice.height()) {
                return DataResult.error(() -> "Nine-sliced texture has no vertical center slice: "
                        + border.top() + " + " + border.bottom() + " >= " + nineSlice.height());
            }
            return DataResult.success(nineSlice);
        }

        @Override
        public Type type() {
            return Type.NINE_SLICE;
        }

        public record Border(int left, int top, int right, int bottom) {

            private static final Codec<Border> RECORD_CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("left").forGetter(Border::left),
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("top").forGetter(Border::top),
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("right").forGetter(Border::right),
                    ExtraCodecs.NON_NEGATIVE_INT.fieldOf("bottom").forGetter(Border::bottom)
            ).apply(instance, Border::new));
            static final Codec<Border> CODEC = Codec.either(ExtraCodecs.POSITIVE_INT, RECORD_CODEC).xmap(
                    either -> either.map(Border::new, border -> border),
                    border -> border.isUniform() ? Either.left(border.left()) : Either.right(border)
            );

            public Border(int size) {
                this(size, size, size, size);
            }

            private boolean isUniform() {
                return this.left > 0 && this.left == this.top && this.top == this.right && this.right == this.bottom;
            }
        }
    }

    final class MetadataSerializer implements MetadataSectionSerializer<GuiSpriteScaling> {

        private MetadataSerializer() {
        }

        @Override
        public @NotNull String getMetadataSectionName() {
            return "gui";
        }

        @Override
        public @NotNull GuiSpriteScaling fromJson(@NotNull JsonObject json) {
            if (!json.has("scaling")) {
                return DEFAULT;
            }
            return CODEC.parse(JsonOps.INSTANCE, json.get("scaling")).get().map(
                    scaling -> scaling,
                    error -> {
                        throw new JsonParseException("Invalid GUI sprite scaling: " + error.message());
                    }
            );
        }
    }

    enum Type implements StringRepresentable {
        STRETCH("stretch"),
        TILE("tile"),
        NINE_SLICE("nine_slice");

        static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);

        private final String key;

        Type(String key) {
            this.key = key;
        }

        Codec<? extends GuiSpriteScaling> codec() {
            return switch (this) {
                case STRETCH -> Stretch.CODEC;
                case TILE -> Tile.CODEC;
                case NINE_SLICE -> NineSlice.CODEC;
            };
        }

        @Override
        public @NotNull String getSerializedName() {
            return this.key;
        }
    }
}
