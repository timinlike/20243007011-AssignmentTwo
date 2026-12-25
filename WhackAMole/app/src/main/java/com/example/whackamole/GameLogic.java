package com.example.whackamole;

import android.content.Context;
import android.content.Intent;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

public class GameLogic {

    private static final long MOLE_DISPLAY_TIME = 1000L;
    private static final long GAME_DURATION = 30000L;

    private int currentScore;
    private int timeRemaining;
    private int currentMoleIndex;

    private final Handler moleHandler;
    private Runnable moleRunnable;
    private CountDownTimer gameTimer;
    private final Random random;

    private final ArrayList<Mole> moles;
    private final TextView scoreTextView;
    private final TextView timerTextView;

    private boolean isGameRunning;
    private final Context context;

    public GameLogic(Context context,
                     ArrayList<ImageView> moleViews,
                     TextView scoreText,
                     TextView timerText) {

        this.context = context;
        this.scoreTextView = scoreText;
        this.timerTextView = timerText;

        moleHandler = new Handler(Looper.getMainLooper());
        random = new Random();
        moles = new ArrayList<>();

        currentMoleIndex = -1;
        isGameRunning = false;

        // Convert the nine ImageViews into nine Mole objects.
        for (int i = 0; i < moleViews.size(); i++) {
            Mole mole = new Mole(i, moleViews.get(i));
            moles.add(mole);

            final int moleIndex = i;
            mole.getImageView().setOnClickListener(
                    view -> handleMoleClick(moleIndex)
            );
        }
    }

    public void startGame() {
        if (isGameRunning) {
            return;
        }

        currentScore = 0;
        timeRemaining = (int) (GAME_DURATION / 1000);
        currentMoleIndex = -1;
        isGameRunning = true;

        for (Mole mole : moles) {
            mole.setVisible(false);
        }

        updateScoreText();
        timerTextView.setText("Time: " + timeRemaining);

        startTimer();
        startMoleLoop();
    }

    public void startTimer() {
        gameTimer = new CountDownTimer(GAME_DURATION, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {
                timeRemaining = (int) Math.ceil(millisUntilFinished / 1000.0);
                timerTextView.setText("Time: " + timeRemaining);
            }

            @Override
            public void onFinish() {
                timeRemaining = 0;
                timerTextView.setText("Time: 0");

                isGameRunning = false;
                stopMoleLoop();
                hideMole();

                // Send the final score to PlayerActivity.
                Intent intent = new Intent(context, PlayerActivity.class);
                intent.putExtra("finalScore", currentScore);
                context.startActivity(intent);
            }
        };

        gameTimer.start();
    }

    private void startMoleLoop() {
        moleRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isGameRunning) {
                    return;
                }

                int randomIndex = random.nextInt(moles.size());
                showMole(randomIndex);

                // Schedule the next mole without blocking the UI.
                moleHandler.postDelayed(this, MOLE_DISPLAY_TIME);
            }
        };

        moleHandler.post(moleRunnable);
    }

    private void stopMoleLoop() {
        if (moleRunnable != null) {
            moleHandler.removeCallbacks(moleRunnable);
        }
    }

    private void showMole(int index) {
        // Only one mole should be visible at a time.
        hideMole();

        Mole selectedMole = moles.get(index);
        selectedMole.setVisible(true);
        currentMoleIndex = index;
    }

    private void hideMole() {
        if (currentMoleIndex >= 0) {
            moles.get(currentMoleIndex).setVisible(false);
            currentMoleIndex = -1;
        }
    }

    private void handleMoleClick(int index) {
        if (!isGameRunning) {
            return;
        }

        Mole clickedMole = moles.get(index);

        // Empty holes and already-hit moles cannot increase the score.
        if (clickedMole.isVisible()) {
            currentScore++;
            clickedMole.setVisible(false);

            if (currentMoleIndex == index) {
                currentMoleIndex = -1;
            }

            updateScoreText();
        }
    }

    private void updateScoreText() {
        scoreTextView.setText("Score: " + currentScore);
    }

    // Called by GameActivity to prevent timers running after it is destroyed.
    public void stopGame() {
        isGameRunning = false;
        stopMoleLoop();
        hideMole();

        if (gameTimer != null) {
            gameTimer.cancel();
        }
    }
}