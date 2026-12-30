package ultima6;

import java.util.List;

final class Intro {

    private int current;
    private static final List<Page> pages = List.of(
            new Page("Upon your world, five seasons have passed since your triumphant homecoming from Britannia.", 891, 153, false),
            new Page("You have traded the Avatar's life of peril and adventure for the lonely serenity of a world at peace.", 891, 153, false),
            new Page("But television supermen cannot take the place of friends who died at your side!", 891, 153, false),
            new Page("Outside, a chill wind rises...", 891, 153, false),
            new Page("...and within moments, the storm is upon you.", 891, 153, false),
            new Page("Lightning among the stones! Is this a sign from distant Britannia?", 898, 146, false),
            new Page("You bolt from your house, stumbling, running blind in the storm. Into the forest, down the path, through the rain... to the stones.", 898, 146, false),
            new Page("Near the stones, the smell of damp, blasted earth hangs in the air. In a frozen moment of lightning struck daylight, you glimpse a tiny obsidian stone in the midst of the circle!", 888, 90, false),
            new Page("Wondering, you pick it up...", 888, 90, false),
            new Page("Exultant memories wash over you as you clutch the stone. When you last saw an orb such as this, it was cast down by Lord British to banish the tyrant Blackthorn!", 889, 93, true),
            new Page("But your joy soon gives way to apprehension. The gate to Britannia has always been blue... as blue as the morning sky.", 889, 93, true),
            new Page("Abruptly, the portal quivers and begins to sink into the ground. Its crimson light wanes! Desperation makes the decision an easy one.", 889, 93, true),
            new Page("Dazed, you emerge from the portal to find yourself standing on a desolate plain. Nearby, rests a massive rune-struck altar, shrouded in moonlit fog.", 1040, 179, false),
            new Page("At first the plain is still.  Then a hundred voices raise a slow, deathlike song, drawing closer and closer with each passing moment. You are seized by an urge to run...", 1040, 179, false),
            new Page("...but you have no place to go.", 1040, 157, false),
            new Page("Before you can offer a protest to the creatures who surround you, scaly claws grasp your body.", 1040, 157, false),
            new Page("With unearthly strength, the monsters bind you to the altar stone!", 1040, 157, false),
            new Page("Kneeling, the hordes sway and chant as a stately winged nightmare steps forward.", 1040, 157, false),
            new Page("The leader unwraps a velvet covered, brass-bound book and recites from it in a formal, stilted tounge.", 1040, 157, false),
            new Page("Shouts and jeers explode from the masses as the priest slams shut the book. In his hand a malignant dagger drips with moonlight.", 1040, 157, false),
            new Page("You close your eyes. A dying scream, certainly your own, curdles the air.", 1040, 157, false),
            new Page("Catcalls, the dagger, a scream, Death....", 1040, 157, false),
            new Page("Pandemonium. Shrieks of rage, of terror.", 1040, 157, false),
            new Page("From the inevitable, an impossibility emerges.", 1040, 157, false),
            new Page("You are still alive.", 1040, 157, false),
            new Page("Silent red light fills the darkness. There is the wooden clack of a crossbow, and a violet fletched rose blooms in the priest's barren forehead.", 1040, 157, false),
            new Page("Friendly faces vault from a newborn moongate, while a rain of quarrels holds the furious mob at bay. The knight Dupre's sword flashes twice in the darkness, slicing away your bonds!", 1040, 157, false),
            new Page("Snatching the fallen priest's book, Iolo dives into the redness with Shamino at his heels.  The howling throng surges forward, all of one terrible mind.", 1040, 157, false),
            new Page("The gate wanes rapidly as you and Dupre charge through...", 1040, 157, false),
            new Page("...but not rapidly enough.", 1040, 157, false),
            new Page("From the mob's vanguard, three of the abominations scramble towards the gate.  Driven by fury, the creatures hurl their bodies into the portal's last handspan of light!", 1040, 157, false));

    Page page() {
        return pages.get(current);
    }

    boolean advance() {
        return ++current < pages.size();
    }

    static final class Page {

        final String text;
        final int x, y;
        final boolean gate;

        Page(String text, int x, int y, boolean gate) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.gate = gate;
        }
    }
}
