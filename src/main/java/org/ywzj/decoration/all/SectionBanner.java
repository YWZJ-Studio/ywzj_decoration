package org.ywzj.decoration.all;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.ywzj.decoration.YwzjDecoration;
import org.ywzj.decoration.resource.PackMeta;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/*  *
 * by sf ovo
 *   https://github.com/CTNStudio/ChineseWeapons ChineseWeapons BSD-3
 *  */
public final class SectionBanner extends CreativeModeTab {

    public static final int COLUMNS = 9;
    public static final int VISIBLE_ROWS = 5;
    private static final int BANNER_TEXT = 0xFFFFD75E;
    private static final String DEFAULT_SECTION = "tab.ywzj_decoration.section.touhou";

    private final Consumer<SectionOutput> populator;
    private List<Layout> layouts = List.of();

    private SectionBanner(Builder builder, Consumer<SectionOutput> populator) {
        super(builder);
        this.populator = populator;
    }

    public static Builder create(Builder builder, Consumer<SectionOutput> populator) {
        return builder.withTabFactory(b -> new SectionBanner(b, populator));
    }

    @Override
    public void buildContents(ItemDisplayParameters parameters) {
        SectionOutput out = new SectionOutput();
        populator.accept(out);
        this.layouts = List.copyOf(out.layouts);
        try {
            Field f = ObfuscationReflectionHelper.findField(CreativeModeTab.class, "f_243839_");
            f.setAccessible(true);
            f.set(this, List.copyOf(out.items));
        } catch (Exception e) {
            YwzjDecoration.LOGGER.error("无法写入创造模式页签「{}」的物品列表（反射字段 CreativeModeTab#f_243839_ 失败），该页签会显示为空：{}",
                    getDisplayName().getString(), e.toString());
        }
    }

    public List<Layout> layouts() {
        return layouts;
    }
    
    public static void populateBySections(SectionOutput output, PackMeta meta, List<ResourceLocation> decorations) {
        String namespace = meta.getNamespace();
        List<PackMeta.Section> sections = meta.getSections();
        if (sections.isEmpty()) {
            YwzjDecoration.LOGGER.warn("装饰包 {} 没有配置 sections，页签「{}」不会显示分组横幅，{} 个装饰将直接平铺",
                    namespace, meta.getTitle(), decorations.size());
            decorations.forEach(decoration -> output.accept(AllItems.createDecorationItemStack(decoration)));
            return;
        }

        Set<ResourceLocation> known = new LinkedHashSet<>(decorations);
        Map<PackMeta.Section, List<ResourceLocation>> grouped = new LinkedHashMap<>();
        Map<ResourceLocation, String> sectionOf = new LinkedHashMap<>();
        for (PackMeta.Section section : sections) {
            grouped.put(section, new ArrayList<>());
            String title = sectionName(section.getTitle());
            for (String configured : section.getDecorations()) {
                ResourceLocation decoration = ResourceLocation.tryParse(configured);
                if (decoration == null) {
                    YwzjDecoration.LOGGER.warn("装饰包 {} 的分组 {} 配置了不合法的装饰 id「{}」，已忽略", namespace, title, configured);
                    continue;
                }
                if (!known.contains(decoration)) {
                    YwzjDecoration.LOGGER.warn("装饰包 {} 的分组 {} 配置了不存在的装饰 {}，已忽略（请检查 display/decoration 下是否有同名文件）",
                            namespace, title, decoration);
                    continue;
                }
                String previous = sectionOf.putIfAbsent(decoration, title);
                if (previous != null) {
                    YwzjDecoration.LOGGER.warn("装饰 {} 同时出现在分组 {} 与 {}，已保留前者并从后者移除", decoration, previous, title);
                    continue;
                }
                grouped.get(section).add(decoration);
            }
        }

        PackMeta.Section fallback = sections.stream()
                .filter(section -> DEFAULT_SECTION.equals(section.getTitle()))
                .findFirst()
                .orElse(sections.get(0));
        String fallbackTitle = sectionName(fallback.getTitle());
        for (ResourceLocation decoration : decorations) {
            if (sectionOf.containsKey(decoration)) {
                continue;
            }
            YwzjDecoration.LOGGER.warn("装饰 {} 缺少分组，已自动设置到 {} 分组", decoration, fallbackTitle);
            grouped.get(fallback).add(decoration);
        }

        for (PackMeta.Section section : sections) {
            List<ResourceLocation> items = grouped.get(section);
            String title = section.getTitle();
            if (items.isEmpty()) {
                YwzjDecoration.LOGGER.warn("装饰包 {} 的分组 {} 没有可显示的装饰，已跳过该分组横幅", namespace, sectionName(title));
                continue;
            }
            if (title == null || title.isBlank()) {
                YwzjDecoration.LOGGER.warn("装饰包 {} 有一个分组缺少 title 语言键，已跳过横幅并直接列出 {} 个装饰", namespace, items.size());
            } else {
                String name = sectionName(title);
                String background = section.getBackground();
                output.section(Component.translatable(title),
                        parseBackgroundColor(background, name),
                        parseBackgroundTexture(background, name),
                        parseOptionalColor(section.getBorder(), name, "border"),
                        parseColor(section.getTextColor(), BANNER_TEXT, name, "text_color"),
                        parseIcon(section.getIcon(), name),
                        parseIconScale(section.getIconScale(), name),
                        parseAlign(section.getAlign(), name));
            }
            items.forEach(decoration -> output.accept(AllItems.createDecorationItemStack(decoration)));
        }
    }

    /**
     * 解析颜色：支持 "#RRGGBB" "#AARRGGBB" "0xAARRGGBB" 和十进制整数，宽容 "#0xAARRGGBB"
     */
    @Nullable
    private static Integer parseOptionalColor(@Nullable String raw, String section, String field) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String value = raw.trim();
        try {
            boolean hexNotation = value.startsWith("#") || value.startsWith("0x") || value.startsWith("0X");
            if (!hexNotation) {
                return Integer.decode(value);
            }
            String hex = value.startsWith("#") ? value.substring(1) : value;
            if (hex.startsWith("0x") || hex.startsWith("0X")) {
                hex = hex.substring(2);
            }
            hex = hex.trim();
            if (hex.length() == 6) {
                return (int) (0xFF000000L | Long.parseLong(hex, 16));
            }
            if (hex.length() == 8) {
                return (int) Long.parseLong(hex, 16);
            }
            throw new NumberFormatException("需要 6 或 8 位十六进制");
        } catch (NumberFormatException exception) {
            YwzjDecoration.LOGGER.warn("分组 {} 的 {}「{}」无法解析（支持 #RRGGBB、#AARRGGBB、#0xAARRGGBB、0xAARRGGBB、十进制），已忽略该项",
                    section, field, raw);
            return null;
        }
    }

    private static int parseColor(@Nullable String raw, int fallback, String section, String field) {
        Integer color = parseOptionalColor(raw, section, field);
        return color == null ? fallback : color;
    }

    @Nullable
    private static Integer parseBackgroundColor(@Nullable String raw, String section) {
        if (raw == null || raw.isBlank() || looksLikeTexture(raw.trim())) {
            return null;
        }
        return parseOptionalColor(raw, section, "background");
    }

    @Nullable
    private static ResourceLocation parseBackgroundTexture(@Nullable String raw, String section) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String value = raw.trim();
        if (!looksLikeTexture(value)) {
            return null;
        }
        ResourceLocation texture = ResourceLocation.tryParse(value);
        if (texture == null) {
            YwzjDecoration.LOGGER.warn("分组 {} 的 background「{}」不是合法的贴图路径，已忽略背景", section, raw);
        }
        return texture;
    }

    private static boolean looksLikeTexture(String value) {
        return value.endsWith(".png") && value.contains(":");
    }

    private static String parseAlign(@Nullable String raw, String section) {
        if (raw == null || raw.isBlank()) {
            return "left";
        }
        switch (raw.trim().toLowerCase(Locale.ROOT)) {
            case "left":
                return "left";
            case "middle", "center":
                return "middle";
            case "right":
                return "right";
            default:
                YwzjDecoration.LOGGER.warn("分组 {} 的 align「{}」不支持（只能是 left / middle / right），已回退为 left", section, raw);
                return "left";
        }
    }

    @Nullable
    private static ResourceLocation parseIcon(@Nullable String raw, String section) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        ResourceLocation icon = ResourceLocation.tryParse(raw.trim());
        if (icon == null) {
            YwzjDecoration.LOGGER.warn("分组 {} 的 icon「{}」不是合法的资源位置，已忽略图标", section, raw);
        }
        return icon;
    }

    private static float parseIconScale(@Nullable Float raw, String section) {
        if (raw == null) {
            return 1.0F;
        }
        float scale = Math.max(0.01F, Math.min(2.0F, raw));
        if (Float.compare(scale, raw) != 0) {
            YwzjDecoration.LOGGER.warn("分组 {} 的 icon_scale {} 超出 0.01~2.0，已按 {} 处理", section, raw, scale);
        }
        return scale;
    }

    private static String sectionName(@Nullable String title) {
        return title == null || title.isBlank() ? "<未命名的分组>" : title;
    }

    public static final class SectionOutput {
        private final List<ItemStack> items = new ArrayList<>();
        private final List<Layout> layouts = new ArrayList<>();

        public void accept(ItemStack stack) {
            if (!stack.isEmpty()) items.add(stack);
        }

        public void accept(Item item) {
            accept(new ItemStack(item));
        }

        public void section(Component text,
                            @Nullable Integer bg,
                            @Nullable Integer border,
                            @Nullable Integer textColor,
                            @Nullable ResourceLocation wpicon,
                            float iconScale,
                            String align) {
            section(text, bg, null, border, textColor, wpicon, iconScale, align);
        }

        public void section(Component text,
                            @Nullable Integer bg,
                            @Nullable ResourceLocation bgTexture,
                            @Nullable Integer border,
                            @Nullable Integer textColor,
                            @Nullable ResourceLocation wpicon,
                            float iconScale,
                            String align) {
            int remainder = items.size() % COLUMNS;
            if (remainder != 0) {
                for (int i = remainder; i < COLUMNS; i++) items.add(ItemStack.EMPTY);
            }
            int row = items.size() / COLUMNS;
            layouts.add(new Layout(row, text, bg, bgTexture, border,
                    textColor == null ? 0xFFFFFFFF : textColor, wpicon, iconScale, align));
            for (int i = 0; i < COLUMNS; i++) items.add(ItemStack.EMPTY);
        }
    }

    public record Layout(int row, Component text,
                         @Nullable Integer bg,
                         @Nullable ResourceLocation bgTexture,
                         @Nullable Integer border,
                         int textColor,
                         @Nullable ResourceLocation iconId,
                         float iconScale,
                         String align) {}

    @Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Renderer {

        private static final AtomicBoolean LOGGED_TAB_FAILURE = new AtomicBoolean();
        private static final AtomicBoolean LOGGED_SCROLL_FAILURE = new AtomicBoolean();

        @SubscribeEvent
        public static void onContainerForeground(ContainerScreenEvent.Render.Foreground event) {
            if (!(event.getContainerScreen() instanceof CreativeModeInventoryScreen creative)) return;

            CreativeModeTab tab = getSelectedTab();
            if (!(tab instanceof SectionBanner sectioned)) return;
            List<Layout> layouts = sectioned.layouts();
            if (layouts.isEmpty()) return;

            float scrollOffs = getScrollOffs(creative);
            int totalRows = (creative.getMenu().items.size() + COLUMNS - 1) / COLUMNS;
            int hiddenRows = Math.max(totalRows - VISIBLE_ROWS, 0);
            int visibleStart = Math.max((int) (scrollOffs * hiddenRows + 0.5f), 0);

            GuiGraphics g = event.getGuiGraphics();
            Font font = creative.getMinecraft().font;

            for (Layout l : layouts) {
                int screenRow = l.row() - visibleStart;
                if (screenRow < 0 || screenRow >= VISIBLE_ROWS) continue;
                int x = 9;
                int y = 18 + screenRow * 18;
                cwtab_render(g, font, x, y, l);
            }
        }

        private static void cwtab_render(GuiGraphics g, Font font, int x, int y, Layout l) {
            int width = COLUMNS * 18;
            int height = 18;
            x -= 1;
            y -= 1;
            if (l.bg() != null) g.fill(x, y, x + width, y + height, l.bg());
            if (l.bgTexture() != null) {
                g.blit(l.bgTexture(), x, y, 0, 0, width, height, width, height);
            }
            if (l.border() != null) {
                g.fill(x, y, x + width, y + 1, l.border());
                g.fill(x, y + height - 1, x + width, y + height, l.border());
                g.fill(x, y, x + 1, y + height, l.border());
                g.fill(x + width - 1, y, x + width, y + height, l.border());
            }

            float scale = Math.max(0.01f, Math.min(2.0f, l.iconScale()));
            int iconSize = 16;
            Component text = l.text();
            int textWidth = text != null ? font.width(text) : 0;
            int contentWidth = (l.iconId() != null ? iconSize + 2 : 0) + textWidth;
            int startX;
            switch (l.align()) {
                case "middle" -> startX = x + Math.max(2, (width - contentWidth) / 2);
                case "right"  -> startX = x + Math.max(2, width - contentWidth - 2);
                default       -> startX = x + 2;
            }
            int cur = startX;
            if (l.iconId() != null) {
                Item icon = BuiltInRegistries.ITEM.get(l.iconId());
                if (icon != Items.AIR) {
                    var pose = g.pose();
                    pose.pushPose();
                    pose.translate(cur + 8, y + 1 + 8, 0);
                    pose.scale(scale, scale, 1);
                    pose.translate(-8, -8, 0);
                    g.renderItem(new ItemStack(icon), 0, 0);
                    pose.popPose();
                } else {
                    ResourceLocation tex = ResourceLocation.fromNamespaceAndPath(
                            l.iconId().getNamespace(),
                            l.iconId().getPath());
                    g.blit(tex, cur, y + 1, 0, 0, iconSize, iconSize, 16, 16);
                }
                cur += iconSize + 2;
            }
            if (text != null) {
                g.drawString(font, text, cur, y + (height - 8) / 2, l.textColor(), false);
            }
        }

        private static CreativeModeTab getSelectedTab() {
            try {
                Field f = ObfuscationReflectionHelper.findField(CreativeModeInventoryScreen.class, "f_98507_");
                f.setAccessible(true);
                return (CreativeModeTab) f.get(null);
            } catch (Exception e) {
                if (LOGGED_TAB_FAILURE.compareAndSet(false, true)) {
                    YwzjDecoration.LOGGER.error("无法获取当前选中的创造模式页签，装饰分组横幅不会显示：{}",
                            e.toString());
                }
                return null;
            }
        }

        private static float getScrollOffs(CreativeModeInventoryScreen screen) {
            try {
                Field f = ObfuscationReflectionHelper.findField(CreativeModeInventoryScreen.class, "f_98508_");
                f.setAccessible(true);
                return f.getFloat(screen);
            } catch (Exception e) {
                if (LOGGED_SCROLL_FAILURE.compareAndSet(false, true)) {
                    YwzjDecoration.LOGGER.error("无法读取创造模式页签的滚动偏移，分组横幅会与物品错位：{}",
                            e.toString());
                }
                return 0f;
            }
        }
    }
}