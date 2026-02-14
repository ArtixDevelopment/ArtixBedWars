package dev.artix.bedwars.team;

import org.bukkit.ChatColor;
import org.bukkit.DyeColor;
import org.bukkit.Material;

public enum TeamColor {
    RED(ChatColor.RED, DyeColor.RED, "Vermelho", (byte) 14),
    BLUE(ChatColor.BLUE, DyeColor.BLUE, "Azul", (byte) 11),
    GREEN(ChatColor.GREEN, DyeColor.GREEN, "Verde", (byte) 13),
    YELLOW(ChatColor.YELLOW, DyeColor.YELLOW, "Amarelo", (byte) 4),
    AQUA(ChatColor.AQUA, DyeColor.CYAN, "Ciano", (byte) 9),
    WHITE(ChatColor.WHITE, DyeColor.WHITE, "Branco", (byte) 0),
    PINK(ChatColor.LIGHT_PURPLE, DyeColor.PINK, "Rosa", (byte) 6),
    GRAY(ChatColor.GRAY, DyeColor.GRAY, "Cinza", (byte) 8);

    private final ChatColor chatColor;
    private final DyeColor dyeColor;
    private final String displayName;
    private final byte woolData;

    TeamColor(ChatColor chatColor, DyeColor dyeColor, String displayName, byte woolData) {
        this.chatColor = chatColor;
        this.dyeColor = dyeColor;
        this.displayName = displayName;
        this.woolData = woolData;
    }

    public ChatColor getChatColor() { return chatColor; }
    public DyeColor getDyeColor() { return dyeColor; }
    public String getDisplayName() { return displayName; }
    public Material getBedMaterial() { return Material.BED; }
    public byte getWoolData() { return woolData; }

    public String getColoredName() {
        return chatColor + displayName;
    }

    public static TeamColor fromString(String s) {
        for (TeamColor c : values()) {
            if (c.name().equalsIgnoreCase(s)) return c;
        }
        return null;
    }
}
