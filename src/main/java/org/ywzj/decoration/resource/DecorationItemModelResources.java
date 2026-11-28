package org.ywzj.decoration.resource;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.IoSupplier;
import org.ywzj.decoration.YwzjDecoration;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

@SuppressWarnings("removal")
final class DecorationItemModelResources {

    private static final ResourceLocation BLOCK_ATLAS = ResourceLocation.fromNamespaceAndPath("minecraft", "atlases/blocks.json");
    private static final byte[] BEDROCK_MODEL = "{\"parent\":\"ywzj_decoration:shared/sewn_decoration\"}".getBytes(StandardCharsets.UTF_8);

    static Map<ResourceLocation, byte[]> create(List<ResourceLocation> displays,
                                               Function<ResourceLocation, IoSupplier<InputStream>> resources) {
        Map<ResourceLocation, byte[]> generated = new LinkedHashMap<>();
        Set<ResourceLocation> sprites = new LinkedHashSet<>();
        for (ResourceLocation display : displays) {
            ResourceLocation model = ResourceLocation.fromNamespaceAndPath(display.getNamespace(), "models/item/" + display.getPath() + ".json");
            // An explicit item model supplied by the pack always takes precedence.
            if (resources.apply(model) != null) {
                continue;
            }
            byte[] modelJson = BEDROCK_MODEL;
            ResourceLocation displayFile = ResourceLocation.fromNamespaceAndPath(display.getNamespace(),
                    "display/decoration/" + display.getPath() + ".json");
            try {
                JsonObject definition = readJson(resources.apply(displayFile));
                if (definition.has("slot_texture") && !definition.get("slot_texture").isJsonNull()) {
                    ResourceLocation texture = ResourceLocation.parse(definition.get("slot_texture").getAsString());
                    String path = texture.getPath();
                    if (!path.startsWith("textures/") || !path.endsWith(".png") || path.length() <= 13) {
                        throw new IllegalArgumentException("slot_texture must point to textures/<path>.png: " + texture);
                    }
                    ResourceLocation sprite = ResourceLocation.fromNamespaceAndPath(texture.getNamespace(), path.substring(9, path.length() - 4));
                    JsonObject itemModel = new JsonObject();
                    itemModel.addProperty("parent", "ywzj_decoration:shared/generated_decoration");
                    JsonObject textures = new JsonObject();
                    textures.addProperty("layer0", sprite.toString());
                    itemModel.add("textures", textures);
                    modelJson = encode(itemModel);
                    sprites.add(sprite);
                }
            } catch (IOException | RuntimeException exception) {
                YwzjDecoration.LOGGER.warn("Failed to generate icon model for {}; using Bedrock renderer", display, exception);
            }
            generated.put(model, modelJson);
        }

        if (!sprites.isEmpty()) {
            // Model texture references alone do not stitch arbitrary texture directories.
            // Merge with this pack's atlas so its existing sources remain available.
            JsonObject atlas;
            try {
                atlas = readJson(resources.apply(BLOCK_ATLAS));
                if (!atlas.has("sources")) {
                    atlas.add("sources", new JsonArray());
                }
                JsonArray sources = atlas.getAsJsonArray("sources");
                for (ResourceLocation sprite : sprites) {
                    JsonObject source = new JsonObject();
                    source.addProperty("type", "minecraft:single");
                    source.addProperty("resource", sprite.toString());
                    sources.add(source);
                }
            } catch (IOException | RuntimeException exception) {
                throw new IllegalStateException("Failed to extend decoration pack item atlas", exception);
            }
            generated.put(BLOCK_ATLAS, encode(atlas));
        }
        return generated;
    }

    private static JsonObject readJson(IoSupplier<InputStream> resource) throws IOException {
        if (resource == null) {
            return new JsonObject();
        }
        try (InputStream stream = resource.get();
             InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    private static byte[] encode(JsonObject json) {
        return json.toString().getBytes(StandardCharsets.UTF_8);
    }

}
