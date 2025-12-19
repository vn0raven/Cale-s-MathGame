package backend.managers;

import java.awt.Image;
import java.util.Random;

public class QuestionImages {

    private static final Random rand = new Random();

    public static final Image[]
        // Build an array of available images from AssetLoader
        // We do this here to ensure we get the latest loaded references
        availableImages = {
                AssetLoader.pencil,
                AssetLoader.crayon,
                AssetLoader.bottle,
                AssetLoader.eraser
        };

    public static final Image[]

        foodImages = {
            AssetLoader.food1,
            AssetLoader.food2,
            AssetLoader.food3
    };

    // ---------- RANDOM PICKERS ----------

    public static Image getRandomNormal() {
        return pickRandom(availableImages);
    }

    public static Image getRandomFood() {
        return pickRandom(foodImages);
    }

    private static Image pickRandom(Image[] images) {
        if (images == null || images.length == 0) return null;

        Image img;
        do {
            img = images[rand.nextInt(images.length)];
        } while (img == null); // skip unloaded assets

        return img;
    }
}