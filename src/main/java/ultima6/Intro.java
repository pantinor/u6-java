package ultima6;

import java.util.List;

final class Intro {

    enum Part {
        OPENING, RESCUE
    }

    enum Shot {
        CLOCK, ROOM, TV, WIND, STORM, FLASH, FOREST, CIRCLE, ORB, GATE, SINK,
        PLAIN, FOG, CROWD, CLAWS, BONDS, ALTAR, BOOK, BLADE, DARK, GLOW, BOLT, RESCUE,
        BOOK_GATE, ESCAPE, EMBERS
    }

    record Page(Shot shot, String text) {

        float duration() {
            return 2.5f + text.length() / 15f;
        }
    }

    private static final List<Page> OPENING = List.of(
            new Page(Shot.CLOCK, "Upon your world, five seasons have passed since your triumphant homecoming from Britannia."),
            new Page(Shot.ROOM, "You have traded the Avatar's life of peril and adventure for the lonely serenity of a world at peace."),
            new Page(Shot.TV, "But television supermen cannot take the place of friends who died at your side!"),
            new Page(Shot.WIND, "Outside, a chill wind rises..."),
            new Page(Shot.STORM, "...and within moments, the storm is upon you."),
            new Page(Shot.FLASH, "Lightning among the stones! Is this a sign from distant Britannia?"),
            new Page(Shot.FOREST, "You bolt from your house, stumbling, running blind in the storm. Into the forest, down the path, through the rain... to the stones."),
            new Page(Shot.CIRCLE, "Near the stones, the smell of damp, blasted earth hangs in the air. In a frozen moment of lightning struck daylight, you glimpse a tiny obsidian stone in the midst of the circle!"),
            new Page(Shot.ORB, "Wondering, you pick it up..."),
            new Page(Shot.GATE, "Exultant memories wash over you as you clutch the stone. When you last saw an orb such as this, it was cast down by Lord British to banish the tyrant Blackthorn!"),
            new Page(Shot.GATE, "But your joy soon gives way to apprehension. The gate to Britannia has always been blue... as blue as the morning sky."),
            new Page(Shot.SINK, "Abruptly, the portal quivers and begins to sink into the ground. Its crimson light wanes! Desperation makes the decision an easy one."));

    private static final List<Page> RESCUE = List.of(
            new Page(Shot.PLAIN, "Dazed, you emerge from the portal to find yourself standing on a desolate plain. Nearby rests a massive rune-struck altar, shrouded in moonlit fog."),
            new Page(Shot.FOG, "At first the plain is still. Then a hundred voices raise a slow, deathlike song, drawing closer and closer with each passing moment. You are seized by an urge to run..."),
            new Page(Shot.CROWD, "...but you have no place to go."),
            new Page(Shot.CLAWS, "Before you can offer a protest to the creatures who surround you, scaly claws grasp your body."),
            new Page(Shot.BONDS, "With unearthly strength, the monsters bind you to the altar stone!"),
            new Page(Shot.ALTAR, "Kneeling, the hordes sway and chant as a stately winged nightmare steps forward."),
            new Page(Shot.BOOK, "The leader unwraps a velvet covered, brass-bound book and recites from it in a formal, stilted tongue."),
            new Page(Shot.BLADE, "Shouts and jeers explode from the masses as the priest slams shut the book. In his hand a malignant dagger drips with moonlight."),
            new Page(Shot.DARK, "You close your eyes. A dying scream, certainly your own, curdles the air."),
            new Page(Shot.DARK, "Catcalls, the dagger, a scream, Death...."),
            new Page(Shot.GLOW, "Pandemonium. Shrieks of rage, of terror."),
            new Page(Shot.GLOW, "From the inevitable, an impossibility emerges."),
            new Page(Shot.GLOW, "You are still alive."),
            new Page(Shot.BOLT, "Silent red light fills the darkness. There is the wooden clack of a crossbow, and a violet fletched rose blooms in the priest's barren forehead."),
            new Page(Shot.RESCUE, "Friendly faces vault from a newborn moongate, while a rain of quarrels holds the furious mob at bay. The knight Dupre's sword flashes twice in the darkness, slicing away your bonds!"),
            new Page(Shot.BOOK_GATE, "Snatching the fallen priest's book, Iolo dives into the redness with Shamino at his heels. The howling throng surges forward, all of one terrible mind."),
            new Page(Shot.ESCAPE, "The gate wanes rapidly as you and Dupre charge through..."),
            new Page(Shot.ESCAPE, "...but not rapidly enough."),
            new Page(Shot.EMBERS, "From the mob's vanguard, three of the abominations scramble towards the gate. Driven by fury, the creatures hurl their bodies into the portal's last handspan of light!"));

    private final List<Page> pages;
    private int current;

    Intro(Part part) {
        pages = part == Part.OPENING ? OPENING : RESCUE;
    }

    Page page() {
        return pages.get(current);
    }

    boolean advance() {
        if (current + 1 == pages.size()) {
            return false;
        }
        current++;
        return true;
    }
}
