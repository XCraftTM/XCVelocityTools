package dev.xcrafttm.xcvelocitytools.config;

import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public enum TextFormat {
    MINIMESSAGE {
        @Override
        public Component parse(String input) {
            if (input == null || input.isEmpty()) {
                return Component.empty();
            }
            return MiniMessage.miniMessage().deserialize(input);
        }
    },
    LEGACY_AMPERSAND {
        private final LegacyComponentSerializer serializer = LegacyComponentSerializer.builder()
            .character(LegacyComponentSerializer.AMPERSAND_CHAR)
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

        @Override
        public Component parse(String input) {
            if (input == null || input.isEmpty()) {
                return Component.empty();
            }
            return this.serializer.deserialize(input);
        }
    },
    LEGACY_SECTION {
        private final LegacyComponentSerializer serializer = LegacyComponentSerializer.builder()
            .character(LegacyComponentSerializer.SECTION_CHAR)
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

        @Override
        public Component parse(String input) {
            if (input == null || input.isEmpty()) {
                return Component.empty();
            }
            return this.serializer.deserialize(input);
        }
    },
    GSON {
        @Override
        public Component parse(String input) {
            if (input == null || input.isEmpty()) {
                return Component.empty();
            }
            return GsonComponentSerializer.gson().deserialize(input);
        }
    };

    public abstract Component parse(String input);

    public Component format(String template, Map<String, Component> placeholders) {
        Component rendered = this.parse(template);
        for (Map.Entry<String, Component> entry : placeholders.entrySet()) {
            rendered = rendered.replaceText(
                TextReplacementConfig.builder()
                    .matchLiteral("{" + entry.getKey() + "}")
                    .replacement(entry.getValue())
                    .build()
            );
        }
        return rendered;
    }

    public Component formatStrings(String template, Map<String, String> placeholders) {
        Component rendered = this.parse(template);
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            rendered = rendered.replaceText(
                TextReplacementConfig.builder()
                    .matchLiteral("{" + entry.getKey() + "}")
                    .replacement(Component.text(entry.getValue()))
                    .build()
            );
        }
        return rendered;
    }
}
