package nl.tiemenmc.events;

import java.io.*;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.SSLSocketFactory;
import net.minecraft.client.Minecraft;

/** Leest de Twitch chat anoniem mee. Geen wachtwoord of token nodig. */
public class TwitchChat extends Thread {
    public static volatile boolean connected = false;
    private final String channel;

    public TwitchChat(String channel) {
        super("tiemen-twitch");
        this.channel = channel;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (true) {
            try (var socket = SSLSocketFactory.getDefault().createSocket("irc.chat.twitch.tv", 6697)) {
                socket.setSoTimeout(360_000);
                var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                var out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
                out.print("NICK justinfan48213\r\nJOIN #" + channel + "\r\n");
                out.flush();
                String line;
                while ((line = in.readLine()) != null) {
                    if (line.startsWith("PING")) {
                        out.print("PONG :tmi.twitch.tv\r\n");
                        out.flush();
                    } else if (line.contains(" 366 ")) {
                        connected = true;
                    } else if (line.contains(" PRIVMSG #")) {
                        int bang = line.indexOf('!');
                        int msg = line.indexOf(" :", line.indexOf(" PRIVMSG #"));
                        if (bang < 1 || msg < 0) continue;
                        String user = line.substring(1, bang);
                        String text = line.substring(msg + 2).replaceAll("[^\\x20-\\x7E]", "").trim();
                        Minecraft.getInstance().execute(() -> EventManager.onChat(user, text));
                    }
                }
            } catch (IOException e) {
                System.out.println("[TiemenEvents] Twitch verbinding weg: " + e.getMessage());
            }
            connected = false;
            try { Thread.sleep(5000); } catch (InterruptedException e) { return; }
        }
    }
}
