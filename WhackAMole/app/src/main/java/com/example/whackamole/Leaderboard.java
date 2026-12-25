package com.example.whackamole;

import java.util.ArrayList;
import java.util.Collections;

public class Leaderboard {

    private static Leaderboard leaderboardInstance;

    private final ArrayList<Player> leaderboard;
    private static final int MAX_LEADERBOARD_SIZE = 5;

    private Leaderboard() {
        leaderboard = new ArrayList<>();
    }

    public static Leaderboard getInstance() {
        if (leaderboardInstance == null) {
            leaderboardInstance = new Leaderboard();
        }
        return leaderboardInstance;
    }

    public void updateLeaderboard(Player newPlayer) {
        leaderboard.add(newPlayer);

        // Sort from the highest score to the lowest score.
        Collections.sort(
                leaderboard,
                (firstPlayer, secondPlayer) ->
                        Integer.compare(
                                secondPlayer.getPlayerScore(),
                                firstPlayer.getPlayerScore()
                        )
        );

        // Only retain the top five players.
        while (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.remove(leaderboard.size() - 1);
        }
    }

    public ArrayList<Player> getLeaderboard() {
        return new ArrayList<>(leaderboard);
    }
}