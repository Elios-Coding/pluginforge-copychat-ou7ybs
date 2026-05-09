package com.pluginforge.copychat;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.server.BroadcastMessageEvent;

public class ChatListener implements Listener {

    /**
     * Handles standard player chat messages.
     * We use HIGHEST priority to ensure we wrap the final formatted message.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerChat(AsyncChatEvent event) {
        // We modify the renderer to wrap the message in a click/hover event
        event.renderer((source, sourceDisplayName, message, viewer) -> {
            // Construct the full message component as it would appear (Name: Message)
            Component fullMessage = Component.text()
                    .append(sourceDisplayName)
                    .append(Component.text(": "))
                    .append(message)
                    .build();

            return applyCopyLogic(fullMessage);
        });
    }

    /**
     * Handles system broadcasts and /say commands.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBroadcast(BroadcastMessageEvent event) {
        event.setMessage(applyCopyLogic(event.message()));
    }

    /**
     * Utility method to apply the Copy to Clipboard logic to any component.
     * It preserves existing formatting by nesting the original component.
     * 
     * @param component The original message component
     * @return A new component with click and hover events applied
     */
    private Component applyCopyLogic(Component component) {
        if (component == null) return null;

        // Extract plain text for the clipboard
        String plainText = PlainTextComponentSerializer.plainText().serialize(component);

        // Create the hover tooltip
        HoverEvent<Component> hover = HoverEvent.showText(Component.text("§eClick to copy to clipboard"));
        
        // Create the click action
        ClickEvent click = ClickEvent.copyToClipboard(plainText);

        // Wrap the original component to preserve its colors/styles while adding our events
        return Component.text()
                .append(component)
                .clickEvent(click)
                .hoverEvent(hover)
                .build();
    }
}
