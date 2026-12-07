package pluginsfix.icetpslist.text;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class ColorTranslator {

    private static final LegacyComponentSerializer AMPERSAND_SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexCharacter('#')
            .build();

    private static final LegacyComponentSerializer SECTION_SERIALIZER = LegacyComponentSerializer.legacySection();

    private ColorTranslator() {
    }

    public static Component toComponent(String text) {
        if (text == null || text.isEmpty()) {
            return Component.empty();
        }
        return AMPERSAND_SERIALIZER.deserialize(text).decoration(TextDecoration.ITALIC, false);
    }

    public static String toLegacySection(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return SECTION_SERIALIZER.serialize(toComponent(text));
    }
}
