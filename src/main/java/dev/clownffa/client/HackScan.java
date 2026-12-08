package dev.clownffa.client;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Looks for known hack clients and cheat mods in this game and lists them for the server (ClownGuard).
 * Checks mod ids, mod names and the main classes of the big clients (catches renamed jars).
 */
public final class HackScan {

    /** Exact mod ids of hack clients / cheat mods. */
    private static final Set<String> IDS = Set.of(
            "meteor-client", "wurst", "aristois", "liquidbounce", "bleachhack", "thunderhack", "coffeeclient",
            "rusherhack", "boze", "inertia", "kami", "lambda", "trouser-streak", "meteor-rejects", "prestige",
            "sigma", "ares", "konas", "salhack", "phobos", "future", "impact", "nightware", "doomsday");

    /** Words that only show up in cheat mod names. */
    private static final String[] NAME_WORDS = {
            "meteor client", "wurst", "liquidbounce", "aristois", "bleachhack", "thunderhack", "rusherhack",
            "killaura", "kill aura", "autoclicker", "auto clicker", "triggerbot", "trigger bot", "aimassist",
            "aim assist", "aimbot", "crystal aura", "crystalaura", "anchor aura", "velocity cancel"};

    /** Main classes of hack clients, found even if the jar/mod id was renamed. */
    private static final String[][] CLASSES = {
            {"Meteor Client", "meteordevelopment.meteorclient.MeteorClient"},
            {"Wurst", "net.wurstclient.WurstClient"},
            {"LiquidBounce", "net.ccbluex.liquidbounce.LiquidBounce"},
            {"BleachHack", "org.bleachhack.BleachHack"},
            {"ThunderHack", "thunder.hack.ThunderHack"},
            {"RusherHack", "org.rusherhack.core.RusherHack"},
            {"Boze", "dev.boze.client.Boze"},
            {"Meteor Rejects", "anticope.rejects.MeteorRejectsAddon"},
            {"Aristois", "me.deftware.client.framework.main.Bootstrap"}};

    private HackScan() {
    }

    /** Newline-separated list of what was found, empty when clean. */
    public static String scan() {
        Set<String> found = new LinkedHashSet<>();
        for (ModContainer mod : FabricLoader.getInstance().getAllMods()) {
            String id = mod.getMetadata().getId().toLowerCase(Locale.ROOT);
            String name = mod.getMetadata().getName();
            String lname = name.toLowerCase(Locale.ROOT);
            if (IDS.contains(id)) {
                found.add(name + " (" + id + ")");
                continue;
            }
            for (String w : NAME_WORDS) {
                if (lname.contains(w) || id.contains(w.replace(" ", ""))) {
                    found.add(name + " (" + id + ")");
                    break;
                }
            }
        }
        ClassLoader loader = HackScan.class.getClassLoader();
        for (String[] c : CLASSES) {
            try {
                Class.forName(c[1], false, loader);
                found.add(c[0] + " (hidden)");
            } catch (ClassNotFoundException | LinkageError ignored) {
                // not installed
            }
        }
        return String.join("\n", found);
    }
}
