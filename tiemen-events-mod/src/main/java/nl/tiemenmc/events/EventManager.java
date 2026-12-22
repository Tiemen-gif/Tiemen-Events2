package nl.tiemenmc.events;

import java.util.*;

public class EventManager {
    public static final Map<String, String> entries = new LinkedHashMap<>(); // twitch -> ingame
    public static final List<String> alive = new ArrayList<>();             // twitch namen
    public static final List<String[]> pairs = new ArrayList<>();
    private static final Map<String, String> answers = new LinkedHashMap<>(); // volgorde = snelheid
    private static final Random random = new Random();

    public static boolean open = false;
    public static Game game = Game.SCHAKEN;
    public static int delayMinutes = 2;
    public static long startAt = 0, roundEnd = 0, signalAt = 0;
    public static int round = 0;
    public static boolean collecting = false;
    public static String question = "", status = "";
    private static String solution = "";

    public static boolean running() { return round > 0; }
    public static String ign(String user) { return entries.getOrDefault(user, user); }

    public static void onChat(String user, String text) {
        String[] parts = text.toLowerCase(Locale.ROOT).split("\\s+");
        if (parts[0].equals("!join")) {
            String[] original = text.split("\\s+");
            if (!open || running() || original.length < 2) return;
            String name = original[1];
            if (!name.matches("\\.?[A-Za-z0-9_]{1,16}")) return;
            boolean taken = entries.entrySet().stream()
                    .anyMatch(e -> !e.getKey().equals(user) && e.getValue().equalsIgnoreCase(name));
            if (!taken) entries.put(user, name);
            return;
        }
        if (!collecting || !alive.contains(user) || answers.containsKey(user)) return;
        String arg = parts.length > 1 ? parts[1] : "";
        String value = switch (game.type) {
            case RPS -> parts[0].matches("!(steen|papier|schaar)") ? parts[0].substring(1) : null;
            case DICE -> parts[0].equals("!roll") ? String.valueOf(1 + random.nextInt(100)) : null;
            case ANSWER -> parts[0].equals("!a") && arg.equals(solution) ? arg : null;
            case REACTION -> parts[0].equals("!nu") && System.currentTimeMillis() >= signalAt ? "ok" : null;
            case GUESS -> parts[0].equals("!gok") && arg.matches("\\d{1,3}") ? arg : null;
            case COIN -> parts[0].matches("!(kop|munt)") ? parts[0].substring(1) : null;
            case MINORITY -> parts[0].matches("!(rood|blauw)") ? parts[0].substring(1) : null;
            default -> null;
        };
        if (value != null) answers.put(user, value);
    }

    public static void start() {
        startAt = 0;
        if (entries.size() < 2) {
            TiemenEvents.say("Minimaal 2 spelers nodig.");
            return;
        }
        open = false;
        alive.clear();
        alive.addAll(entries.keySet());
        round = 1;
        status = "";
        newRound();
        TiemenEvents.openCurrent();
    }

    public static void newRound() {
        answers.clear();
        pairs.clear();
        question = "";
        collecting = false;
        Collections.shuffle(alive);
        if (game.type == Game.Type.DUEL || game.type == Game.Type.RPS || game.type == Game.Type.DICE) {
            for (int i = 0; i + 1 < alive.size(); i += 2) {
                pairs.add(new String[] {alive.get(i), alive.get(i + 1), null});
            }
        }
        if (game == Game.REKENEN) {
            int a = 6 + random.nextInt(20), b = 3 + random.nextInt(12), c = random.nextInt(50);
            question = a + " x " + b + " + " + c;
            solution = String.valueOf(a * b + c);
        } else if (game == Game.TYPEN) {
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < 8; i++) s.append("abcdefghkmnpqrstuvwxyz".charAt(random.nextInt(22)));
            solution = s.toString();
            question = solution;
        }
    }

    /** Start de chatronde. Bij duels met de hand gebeurt er niets. */
    public static void go() {
        if (game.type == Game.Type.RANDOM) {
            Collections.shuffle(alive);
            finish(new ArrayList<>(alive.subList(0, half())));
            return;
        }
        answers.clear();
        collecting = true;
        long now = System.currentTimeMillis();
        signalAt = now + 5000 + random.nextInt(8000);
        roundEnd = now + 45_000;
    }

    private static int half() { return (alive.size() + 1) / 2; }

    public static void tick() {
        long now = System.currentTimeMillis();
        if (startAt > 0 && now >= startAt) start();
        if (collecting && now >= roundEnd) resolve();
    }

    public static void resolve() {
        collecting = false;
        List<String> winners = new ArrayList<>();
        switch (game.type) {
            case ANSWER, REACTION -> answers.keySet().stream().limit(half()).forEach(winners::add);
            case GUESS -> {
                int target = 1 + random.nextInt(100);
                answers.keySet().stream()
                        .sorted(Comparator.comparingInt((String u) -> Math.abs(Integer.parseInt(answers.get(u)) - target)))
                        .limit(half()).forEach(winners::add);
                TiemenEvents.say("Het getal was " + target);
            }
            case COIN -> {
                String side = random.nextBoolean() ? "kop" : "munt";
                answers.forEach((u, v) -> { if (v.equals(side)) winners.add(u); });
                TiemenEvents.say("Het werd " + side);
            }
            case MINORITY -> {
                long red = answers.values().stream().filter("rood"::equals).count();
                long blue = answers.size() - red;
                if (red != blue) {
                    String side = red == 0 ? "blauw" : blue == 0 ? "rood" : red < blue ? "rood" : "blauw";
                    answers.forEach((u, v) -> { if (v.equals(side)) winners.add(u); });
                }
            }
            case RPS, DICE -> {
                for (String[] p : pairs) {
                    if (p[2] == null) p[2] = duel(p[0], p[1]);
                }
                if (pairs.stream().anyMatch(p -> p[2] == null)) {
                    status = "Gelijkspel of niets getypt: speel die duo's opnieuw.";
                    answers.clear();
                    return;
                }
                finishPairs();
                return;
            }
            default -> { return; }
        }
        if (winners.isEmpty()) {
            status = "Geen winnaars, ronde opnieuw.";
            newRound();
            return;
        }
        finish(winners);
    }

    private static String duel(String a, String b) {
        String x = answers.get(a), y = answers.get(b);
        if (x == null && y == null) return null;
        if (x == null) return b;
        if (y == null) return a;
        if (game.type == Game.Type.DICE) {
            int d = Integer.parseInt(x) - Integer.parseInt(y);
            return d == 0 ? null : d > 0 ? a : b;
        }
        if (x.equals(y)) return null;
        boolean aWins = (x.equals("steen") && y.equals("schaar"))
                || (x.equals("papier") && y.equals("steen"))
                || (x.equals("schaar") && y.equals("papier"));
        return aWins ? a : b;
    }

    public static void finishPairs() {
        if (pairs.stream().anyMatch(p -> p[2] == null)) {
            status = "Kies eerst alle winnaars.";
            return;
        }
        List<String> winners = new ArrayList<>();
        pairs.forEach(p -> winners.add(p[2]));
        if (alive.size() % 2 == 1) winners.add(alive.get(alive.size() - 1)); // vrije ronde
        finish(winners);
    }

    private static void finish(List<String> winners) {
        alive.clear();
        alive.addAll(winners);
        round++;
        status = "Door: " + alive.size() + " speler(s)";
        if (alive.size() > 1) newRound();
        else {
            pairs.clear();
            status = "WINNAAR: " + ign(alive.get(0));
        }
    }

    public static void stop() {
        round = 0;
        collecting = false;
        startAt = 0;
        alive.clear();
        pairs.clear();
        status = "";
    }
}
