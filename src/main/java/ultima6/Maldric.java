package ultima6;

import ultima6.NpcLoader.Npc;

final class Maldric extends Usecode.Session {
    Maldric(GameData game, Npc npc, int minute) {
        super(game, npc, minute);
        if (npc.met) {
            say("Hey, my old buddy Avatar! Good to see you again.");
        } else {
            say("A bare chested, muscular man, his body gleaming with sweat.");
            say("He pulls a napkin from his belt and mops at his brow. Now, what were you saying?");
            say("Wait a minute, he interrupts, I recognize you...You're the Avatar! I've always wanted to meet you.");
            say("You're the greatest hero in all the land.");
            add("Avatar");
        }
        add("name", "job", "bye");
    }

    @Override void respond(String option) {
        switch (option) {
            case "name" -> {
                say("Maldric, I am. Once Maldric the boar hunter, now Maldric the cook.");
                add("boar");
            }
            case "boar" -> {
                say("Aye, I used to live in the forest and hunt wild boars.");
                say("But one day I presented a roast boar as a gift to his majesty, and he liked it so much he hired me as his cook.");
                add("forest", "majesty", "cook", "roast");
            }
            case "forest" -> {
                say("Those were good times. But I'm happy here.");
            }
            case "job" -> {
                say("I cook for all those who live in the castle, and for any guests who dine with Lord British as well.");
                say("'Tis sastisfying work, yet at times I wish I could travel with one such as you...");
                add("cook", "castle", "guests", "travel");
            }
            case "majesty" -> {
                say("Yes, Lord British himself.");
                add("Lord British");
            }
            case "roast" -> {
                say("The secret is in the spices. It's an old family recipe.");
                add("recipe");
            }

            case "cook" -> {
                say("I like having a job where I can make people happy.");
            }

            case "guests" -> {
                say("Lord British has many friends.");
            }
            case "travel" -> {
                say("I shouldn't even speak of such things.");
                say("After all, you are the Avatar, and I but a lowly cook. Please forgive me.");
            }
            case "fireplace" -> {
                say("There's fire enough in my kitchen, but 'tis no place for romance. I shouldn't even speak of such things.");
                say("After all, you are the Avatar, and I but a lowly cook. Please forgive me.");
            }
            case "Lord British" -> {
                say("He's a good man. Likes plenty of pepper in his stew.");
                add("pepper");
            }
            case "pepper" -> {
                say("Spice puts some variety in life, is what I always say.");
                add("spice");
            }

            case "Avatar" -> {
                say("I've heard about all of your adventures. I wish I were a warrior too, and not just a cook!");
            }

            case "recipe" -> {
                say("I'll never tell.");
            }
            case "castle" -> {
                say("A fancier home than any of my family ever lived in. Yet I still miss my simple hut in the forest.");
            }
            case "spice" -> {
                say("Yes indeed.");
            }
        }
    }
}
