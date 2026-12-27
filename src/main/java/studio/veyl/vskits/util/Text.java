package studio.veyl.vskits.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class Text {
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder().character('&').hexColors().build();
    private Text() {}
    public static Component component(String text) { return text == null ? Component.empty() : LEGACY.deserialize(text); }
}