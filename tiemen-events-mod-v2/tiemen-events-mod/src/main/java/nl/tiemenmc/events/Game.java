package nl.tiemenmc.events;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum Game {
    SCHAKEN("Chess 1v1", Type.DUEL, "Play your match. Winner advances.", Items.BOOK),
    SUMO("Sumo 1v1", Type.DUEL, "Knock your opponent off the platform.", Items.STICK),
    PVP("PvP Duel 1v1", Type.DUEL, "Fight with equal kits.", Items.DIAMOND_SWORD),
    PARKOUR("Parkour Race 1v1", Type.DUEL, "First to the finish wins.", Items.FEATHER),
    BOUWEN("Build Battle 1v1", Type.DUEL, "The host picks the best build.", Items.BRICK),
    RPS("Rock Paper Scissors", Type.RPS, "Type !rock, !paper or !scissors", Items.SHEARS),
    DOBBEL("Dice Duel", Type.DICE, "Type !roll. Highest of each pair wins.", Items.BONE),
    REKENEN("Math Race", Type.ANSWER, "Type !a <answer>", Items.GOLD_INGOT),
    TYPEN("Type Race", Type.ANSWER, "Type !a <word>", Items.PAPER),
    REACTIE("Reaction Test", Type.REACTION, "Type !now when the screen says NOW!", Items.CLOCK),
    GETAL("Guess the Number (1-100)", Type.GUESS, "Type !guess <number>. Closest advance.", Items.COMPASS),
    MUNT("Heads or Tails", Type.COIN, "Type !heads or !tails", Items.EMERALD),
    MINDERHEID("Minority Wins", Type.MINORITY, "Type !red or !blue. Smallest group wins.", Items.REDSTONE),
    RAD("Wheel of Luck", Type.RANDOM, "Pure luck: 50% are out.", Items.NETHER_STAR);

    public enum Type { DUEL, RPS, DICE, ANSWER, REACTION, GUESS, COIN, MINORITY, RANDOM }

    public final String title;
    public final Type type;
    public final String rules;
    public final Item icon;

    Game(String title, Type type, String rules, Item icon) {
        this.icon = icon;
        this.title = title;
        this.type = type;
        this.rules = rules;
    }
}
