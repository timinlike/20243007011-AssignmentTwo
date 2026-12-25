package com.example.whackamole;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class LeaderboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        Leaderboard leaderboardInstance = Leaderboard.getInstance();
        ArrayList<Player> players = leaderboardInstance.getLeaderboard();

        int[] rowIds = {
                R.id.leaderboard_row1,
                R.id.leaderboard_row2,
                R.id.leaderboard_row3,
                R.id.leaderboard_row4,
                R.id.leaderboard_row5
        };

        int[] avatarIds = {
                R.id.iv_leaderboard_avatar1,
                R.id.iv_leaderboard_avatar2,
                R.id.iv_leaderboard_avatar3,
                R.id.iv_leaderboard_avatar4,
                R.id.iv_leaderboard_avatar5
        };

        int[] nameIds = {
                R.id.tv_leaderboard_name1,
                R.id.tv_leaderboard_name2,
                R.id.tv_leaderboard_name3,
                R.id.tv_leaderboard_name4,
                R.id.tv_leaderboard_name5
        };

        int[] scoreIds = {
                R.id.tv_leaderboard_score1,
                R.id.tv_leaderboard_score2,
                R.id.tv_leaderboard_score3,
                R.id.tv_leaderboard_score4,
                R.id.tv_leaderboard_score5
        };

        for (int i = 0; i < rowIds.length; i++) {
            LinearLayout row = findViewById(rowIds[i]);
            ImageView avatarView = findViewById(avatarIds[i]);
            TextView nameView = findViewById(nameIds[i]);
            TextView scoreView = findViewById(scoreIds[i]);

            if (i < players.size()) {
                Player player = players.get(i);

                row.setVisibility(View.VISIBLE);
                avatarView.setImageDrawable(player.getPlayerAvatar());
                nameView.setText(player.getPlayerName() + " scored:");
                scoreView.setText(String.valueOf(player.getPlayerScore()));
            } else {
                // Hide unused rows when there are fewer than five players.
                row.setVisibility(View.GONE);
            }
        }
    }
}