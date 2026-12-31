package com.zombie.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

public final class PlayerIds {
    // Permanent 5-digit ID made from the player's UUID: same after rejoin and on every client
    public static int of(UUID uuid) {
        return 10000 + Math.floorMod(uuid.hashCode(), 90000);
    }

    public static Component label(UUID uuid) {
        return Component.literal("ID " + of(uuid));
    }

    // Replaces player names with IDs in chat, death and leave messages
    public static Component hideNames(Component message) {
        if (message.getContents() instanceof TranslatableContents t
                && t.getKey().startsWith("multiplayer.player.joined")) {
            // arrives before the client knows the new player's UUID
            return Component.literal("A player joined").withStyle(message.getStyle());
        }
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) return message;

        MutableComponent result = Component.empty();
        boolean[] changed = {false};
        message.visit((style, text) -> {
            String replaced = text;
            for (PlayerInfo info : connection.getOnlinePlayers()) {
                String name = info.getProfile().name();
                if (name.isEmpty()) continue;
                replaced = replaced.replaceAll(
                        "(?<![A-Za-z0-9_])" + Pattern.quote(name) + "(?![A-Za-z0-9_])",
                        "ID " + of(info.getProfile().id()));
            }
            Style out = style;
            if (!replaced.equals(text)) {
                changed[0] = true;
                // hover / click on a name would still reveal it
                out = style.withHoverEvent(null).withClickEvent(null).withInsertion(null);
            }
            result.append(Component.literal(replaced).withStyle(out));
            return Optional.empty();
        }, Style.EMPTY);
        return changed[0] ? result : message;
    }
}
