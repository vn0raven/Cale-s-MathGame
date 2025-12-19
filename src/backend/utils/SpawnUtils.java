package backend.utils;

import backend.entities.FlyingQuestion;

import java.util.Random;

public class SpawnUtils {

    private static final Random rand = new Random();

    public static int getSafeY(FlyingQuestion[] activeQuestions) {
        int safeY;
        boolean overlap;
        int attempts = 0;

        // Calculate the range once
        int range = GameConstants.SPAWN_Y_MAX - GameConstants.SPAWN_Y_MIN;

        do {
            overlap = false;
            safeY = rand.nextInt(range) + GameConstants.SPAWN_Y_MIN;

            for (FlyingQuestion q : activeQuestions) {
                if (q != null && q.isActive) {
                    // Check overlap (vertical distance < Question Height)
                    if (Math.abs(q.y - safeY) < GameConstants.QUESTION_HEIGHT) {
                        overlap = true;
                        break;
                    }
                }
            }
            attempts++;
        } while (overlap && attempts < 10);

        return safeY;
    }

    public static int findEmptySlot(FlyingQuestion[] questions) {
        for (int i = 0; i < questions.length; i++) {
            if (questions[i] == null || !questions[i].isActive) {
                return i;
            }
        }
        return -1;
    }
}