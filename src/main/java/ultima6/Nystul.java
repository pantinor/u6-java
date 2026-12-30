package ultima6;

import ultima6.NpcLoader.Npc;

final class Nystul extends Usecode.Session {
    Nystul(GameData game, Npc npc, int minute) {
        super(game, npc, minute);
        if (state.flag(UsecodeWorld.ASKED_NYSTUL_ABOUT_ORB)) {
            say("Hast thou gone to the Lycaeum and shown Mariah the book? 'Tis most important.");
            say("There is naught else I can help thee with at this time.");
            return;
        }
        say("You see a concerned looking mage.");
        say("Hail to thee Avatar, and well met. 'Twas I who learned of thy peril through my mystic arts, so that aid might be sent unto thee.");
        boolean iolo = nearby(1);
        if (iolo) {
            say("Iolo, I saw that thou didst find a book. Might I examine it?");
        } else {
            say("Avatar, I saw that Iolo didst find a book. Might I examine it?");
        }
        boolean book = find(Inventory.BOOK_OF_PROPHECIES, -1, -1) != null;
        if (book) {
            if (iolo) say("Certainly, milord. Perhaps thou canst make better sense of it than I. says Iolo.");
            say("Strange... This has a picture on its cover of a gargoyle standing with one foot on the chest of a slain human. This is interesting. It's written in a language I know not.");
            say("Take it to Mariah at the Lycaeum, the finest scribe on the great Council of Wizards.  She has studied many languages, and perhaps she can decipher this book for thee.");
        } else if (iolo) {
            say("I no longer have the book, milord. replies Iolo");
            say("That is too bad. I had hoped thou might take it to Mariah and have her translate it.");
        } else {
            say("I no longer have the book, milord.");
            say("That is too bad. I had hoped thou might take it to Mariah and have her translate it.");
        }
        say("One more thing, Avatar... I noticed that thou didst arrive through a red gateway. Dost thou have the stone that opened the gate?");
        ask(yes -> {
            if (yes) {
                say("From whence could it have come? The gargoyles, perhaps?");
                say("Best ask Lord British about it. I believe he has some knowledge of such items.");
            } else {
                say("Such items are quite rare. Indeed, the only one I have ever seen is that which Lord British himself possesses.");
            }
            if (book) state.setFlag(UsecodeWorld.ASKED_NYSTUL_ABOUT_BOOK);
            state.setFlag(UsecodeWorld.ASKED_NYSTUL_ABOUT_ORB);
        });
    }
}
