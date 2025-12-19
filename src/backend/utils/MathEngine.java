package backend.utils;

import backend.entities.FlyingQuestion;

import java.util.Random;

public class MathEngine {
    private Random rand = new Random();

    public FlyingQuestion generate(int difficulty) {
        int ans = 0;
        String text = "";

        // =================================================
        // LEVEL 1: EASY (Simple Addition/Subtraction)
        // =================================================
        if (difficulty == 1) {
            int a = rand.nextInt(10) + 1;
            int b = rand.nextInt(10) + 1;

            // 50% chance for Plus, 50% for Minus
            boolean isPlus = rand.nextBoolean();

            if (isPlus) {
                text = a + " + " + b;
                ans = a + b;
            } else {
                // Ensure bigger number is first for positive subtraction
                if (a < b) { int temp = a; a = b; b = temp; }
                text = a + " - " + b;
                ans = a - b;
            }

            // =================================================
            // LEVEL 2: MEDIUM (Multiplication & Large Subtraction)
            // =================================================
        } else if (difficulty == 2) {
            int type = rand.nextInt(2); // Generates 0 or 1

            if (type == 0) {
                // Multiplication (Tables 2-10)
                int a = rand.nextInt(9) + 2;
                int b = rand.nextInt(9) + 2;
                text = a + " x " + b;
                ans = a * b;

            } else {
                // Double Digit Subtraction
                int a = rand.nextInt(40) + 20; // 20 to 59
                int b = rand.nextInt(19) + 1;  // 1 to 19

                // Ensure result is positive
                if (a < b) { int temp = a; a = b; b = temp; }

                text = a + " - " + b;
                ans = a - b;
            }

            // =================================================
            // LEVEL 3: HARD (Algebra, Division, Subtraction)
            // =================================================
        } else if (difficulty == 3) {
            int type = rand.nextInt(3); // Generates 0, 1, or 2

            if (type == 0) {
                // Harder Multiplication
                int a = rand.nextInt(12) + 3;
                int b = rand.nextInt(9) + 2;
                text = a + " x " + b;
                ans = (a * b);

            } else if (type == 1) {
                // Clean Division (No remainders)
                int divisor = rand.nextInt(9) + 2; // Ensures 2-10
                int quotient = rand.nextInt(12) + 2;
                int dividend = divisor * quotient;

                text = dividend + " / " + divisor;
                ans = quotient;

            } else {
                int start = rand.nextInt(30) + 20; // Range: 20 to 49
                int sub   = rand.nextInt(18) + 1;  // Range: 1 to 18

                // Ensure result is never negative
                if (start < sub) {
                    int temp = start;
                    start = sub;
                    sub = temp;
                }

                text = start + " - " + sub;
                ans = start - sub;
            }

            // =================================================
            // SAFETY FALLBACK
            // =================================================
        } else {
            int a = rand.nextInt(50) + 1;
            int b = rand.nextInt(50) + 1;
            text = a + " + " + b;
            ans = a + b;
        }

        // --- CREATE OBJECT ---
        return new FlyingQuestion(text, ans, difficulty, null);
    }
}