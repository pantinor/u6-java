package ultima6;

import java.util.ArrayList;
import ultima6.GameData.ObjectEntry;
import ultima6.Magic.Spell;
import ultima6.NpcLoader.Npc;

final class SpellMenu extends Usecode.Session {

    private final ObjectEntry book;
    private Spell selected;
    Magic.Cast prepared;

    SpellMenu(GameData game, ObjectEntry book) {
        super(game, (Npc) Inventory.root(book), game.simulation.gameMinutes());
        this.book = book;
        circles();
    }

    @Override
    String speakerName() {
        return speaker.name;
    }

    @Override
    void greet() {
    }

    private void circles() {
        finish();
        selected = null;
        for (var spell : Spell.values()) {
            if (!book.spellbook.knows(spell.id)) {
                continue;
            }
            add("Circle " + spell.circle);
            if (book.spellbook.bookmark == spell.id) {
                add(spell.label);
            }
        }
        say("Level " + speaker.level + "    Mana " + speaker.mana + " / " + speaker.magic
                + (choices().isEmpty() ? "\nNo usable spells recorded." : "\nChoose a circle or a bookmarked spell."));
        add("bye");
    }

    @Override
    void respond(String option) {
        finish();
        if (option.equals("Back")) {
            circles();
        } else if (option.startsWith("Circle ")) {
            say(option + "    Mana cost " + option.substring(7));
            for (var spell : Spell.values()) {
                if (book.spellbook.knows(spell.id) && option.equals("Circle " + spell.circle)) {
                    add(spell.label);
                }
            }
            add("Back", "bye");
        } else if (option.equals("Cast")) {
            prepared = new Magic.Cast(speaker, book, selected);
        } else {
            for (var spell : Spell.values()) {
                if (spell.label.equals(option)) {
                    selected = spell;
                }
            }
            var cast = new Magic.Cast(speaker, book, selected);
            String error = cast.check(game, new ArrayList<>());
            say(selected.label + "    " + selected.circle + " mana\n" + selected.description()
                    + "\n" + selected.ingredients()
                    + (error == null ? "" : "\n" + error));
            if (error == null) {
                add("Cast");
            }
            add("Back", "bye");
        }
    }
}
