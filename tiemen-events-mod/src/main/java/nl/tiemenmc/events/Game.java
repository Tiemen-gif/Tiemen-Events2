package nl.tiemenmc.events;

public enum Game {
    SCHAKEN("Schaken 1v1", Type.DUEL, "Speel je potje. Winnaar gaat door."),
    SUMO("Sumo 1v1", Type.DUEL, "Sla je tegenstander van het platform."),
    PVP("PvP duel 1v1", Type.DUEL, "Gevecht met gelijke kits."),
    PARKOUR("Parkour race 1v1", Type.DUEL, "Eerst bij de finish wint."),
    BOUWEN("Bouw battle 1v1", Type.DUEL, "Jij kiest de mooiste build."),
    RPS("Steen papier schaar", Type.RPS, "Typ !steen, !papier of !schaar"),
    DOBBEL("Dobbelsteen duel", Type.DICE, "Typ !roll. Hoogste van je duo wint."),
    REKENEN("Rekenrace", Type.ANSWER, "Typ !a <antwoord>"),
    TYPEN("Typrace", Type.ANSWER, "Typ !a <woord>"),
    REACTIE("Reactietest", Type.REACTION, "Typ !nu zodra het scherm NU! zegt"),
    GETAL("Raad het getal (1-100)", Type.GUESS, "Typ !gok <getal>. Dichtstbij gaat door."),
    MUNT("Kop of munt", Type.COIN, "Typ !kop of !munt"),
    MINDERHEID("Minderheid wint", Type.MINORITY, "Typ !rood of !blauw. De kleinste groep gaat door."),
    RAD("Rad van geluk", Type.RANDOM, "Puur geluk: 50% valt af.");

    public enum Type { DUEL, RPS, DICE, ANSWER, REACTION, GUESS, COIN, MINORITY, RANDOM }

    public final String title;
    public final Type type;
    public final String rules;

    Game(String title, Type type, String rules) {
        this.title = title;
        this.type = type;
        this.rules = rules;
    }
}
