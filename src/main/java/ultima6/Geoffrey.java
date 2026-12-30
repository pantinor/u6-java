package ultima6;

import ultima6.NpcLoader.Npc;

final class Geoffrey extends Usecode.Session {
    Geoffrey(GameData game, Npc npc, int minute) {
        super(game, npc, minute);
        if (!game.npcs.get(148).met) {
            say("You see a tall, handsome man.");
            say("Thou hadst best speak to Lord British before aught else.");
        } else if (!npc.met) {
            say("You see a tall, handsome man.");
            say("I'm glad to see thee, Avatar. Perhaps thou canst prevail where others could not. I sent a party of ten to recapture the Shrine of Compassion from the gargoyles. Alas, they failed dismally.");
            say("The survivors are recuperating in the town of Cove. Thou wouldst do well to speak with them first. Mayhap they learned something which might aid thee.");
            say("I must confess I fear the worst. The gargoyles are such powerful foes, and they are spreading so fast...");
            say("Perhaps the end of the realm is nigh. Good luck, and my prayers go with thee.");
        } else {
            say("Best not waste time talking...");
            say("Who knows what acts of villainy the gargoyles are comitting even as we speak? I hope you've had a chance to visit Cove and speak with Gertan.");
        }
    }

    @Override void greet() {
        if (game.npcs.get(148).met) super.greet();
    }
}
