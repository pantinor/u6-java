package ultima6;

import ultima6.NpcLoader.Npc;

final class Sherry extends Usecode.Session {
    Sherry(GameData game, Npc npc, int minute) {
        super(game, npc, minute);
        say("A cute little mouse. Squeak, squeak, squeak!");
        if (game.members.contains(npc)) {
            say("Travelling with you is fun! I hope we find some more cheese soon.");
            add("leave");
        } else if (nearby(4)) {
            say("Talking to a mouse? says Dupre. Methinks you're starting to imagine things...");
        } else {
            say("Squeak, squeak, squeak!");
        }
        add("name", "job", "bye", "squeak");
        if (!game.members.contains(npc)) add("help");
    }

    @Override void respond(String option) {
        switch (option) {
            case "name" -> {
                say("I am Lord British's friend, Sherry.");
                add("Lord British", "Sherry");
            }
            case "squeak" -> {
                say("Squeak squirk?");
                add("squirk");
            }
            case "squirk" -> {
                say("Squeeeeek!");
                add("meow");
            }


            case "stories" -> {
                say("He knows the one about Hubert the Lion by Heart!");
                add("Hubert the Lion");
            }
            case "Hubert the Lion" -> {
                say("That's my favorite story.");
            }
            case "Sherry" -> {
                say("Pleased to meet you!");
            }


            case "kerchew" -> {
                say("I wish people would clean up under their beds and cabinets...~");
                say("Dust mice are no friends of mine!");
            }
            case "meow" -> {
                say("Eeeeek!");
                finish();
            }
            case "Lord British" -> {
                if (game.members.contains(speaker)) {
                    say("He used to read me bedtime stories every night.");
                } else {
                    say("He reads me bedtime stories every night.");
                }
                add("stories");
            }
            case "job" -> {
                if (game.members.contains(speaker)) {
                    say("Kerchew!!");
                } else {
                    say("I can slip through openings that are too small for you to fit through!");
                }
                add("kerchew");
            }
            case "help" -> {
                say("Give me some cheese and ask me again.");
                add("cheese");
            }
            case "cheese" -> {
                say("Do you have any cheese?");
                ask(this::offerCheese);
            }
            case "join" -> {
                say("I can help you! Do you want me to come with you?");
                ask(yes -> {
                    if (!yes) {
                        say("Ok.");
                    } else if (game.members.size() >= 8) {
                        say("With that many people I'd get trampled!");
                        add("join");
                    } else {
                        say(game.simulation.recruit(speaker));
                        finish();
                    }
                });
            }
            case "leave" -> {
                say("Oh, does this mean you want me to go home now?");
                ask(yes -> {
                    if (yes) {
                        game.simulation.dismiss(speaker);
                        say("All right. Now I can hear my bedtime stories again! I'll leave my stuff with you in case you need it.");
                        finish();
                    } else {
                        say("Okay.");
                    }
                });
            }
        }
    }

    private void offerCheese(boolean yes) {
        if (!yes) {
            say("Oh, that's too bad.");
            return;
        }
        for (int frame : new int[]{27, 26, 28}) {
            var cheese = find(Shapes.FOOD, frame, -1);
            if (cheese == null) continue;
            say("Can I have some?");
            ask(give -> {
                if (give) {
                    game.inventory.consumeOne(cheese);
                    say("Thank you very much!");
                    add("join");
                } else {
                    say("Well, you're no fun.");
                }
            });
            return;
        }
        say("I don't smell any cheese!");
    }
}
