package org.ywzj.decoration.resource;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.annotations.SerializedName;

import java.util.HashMap;
import java.util.List;

public class PackMeta {

    @SerializedName("namespace")
    private String namespace;

    @SerializedName("title")
    private String title = "unknown";

    @SerializedName("description")
    private String description = "";

    @SerializedName("version")
    private String version = "1.0.0";

    @SerializedName("date")
    private String date = "2026-01-01";

    @SerializedName("license")
    private String license = "All Rights Reserved";

    @SerializedName("authors")
    private List<String> authors = Lists.newArrayList();

    @SerializedName("url")
    private String url;

    @SerializedName("dependencies")
    private HashMap<String, String> dependencies = Maps.newHashMap();

    @SerializedName("sections")
    private List<Section> sections = Lists.newArrayList();

    public String getNamespace() {
        return namespace;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getVersion() {
        return version;
    }

    public String getDate() {
        return date;
    }

    public String getLicense() {
        return license;
    }

    public List<String> getAuthors() {
        return authors;
    }

    public String getUrl() {
        return url;
    }

    public HashMap<String, String> getDependencies() {
        return dependencies;
    }

    public List<Section> getSections() {
        return sections;
    }

    /**
     * title 语言键，decorations 该组的装饰 id
     * 其余字段都是可选的横幅样式，缺省表示该项不绘制
     * background 支持颜色或贴图路径
     * border / text_color 支持颜色，border 可为 null
     * align 取 left / middle / right
     * icon 是物品或 16x16 贴图的资源位置，icon_scale 取 0.01~2.0
     */
    public static class Section {

        @SerializedName("title")
        private String title;

        @SerializedName("decorations")
        private List<String> decorations = Lists.newArrayList();

        @SerializedName("background")
        private String background;

        @SerializedName("border")
        private String border;

        @SerializedName("text_color")
        private String textColor;

        @SerializedName("align")
        private String align;

        @SerializedName("icon")
        private String icon;

        @SerializedName("icon_scale")
        private Float iconScale;

        public String getTitle() {
            return title;
        }

        public List<String> getDecorations() {
            return decorations;
        }

        public String getBackground() {
            return background;
        }

        public String getBorder() {
            return border;
        }

        public String getTextColor() {
            return textColor;
        }

        public String getAlign() {
            return align;
        }

        public String getIcon() {
            return icon;
        }

        public Float getIconScale() {
            return iconScale;
        }

    }

}
