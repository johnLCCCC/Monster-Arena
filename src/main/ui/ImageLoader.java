package ui;

import java.awt.Image;
import javax.swing.*;
import javax.swing.SwingWorker;

/**
 * Utility class for loading images asynchronously using SwingWorker.
 * Keeps the EDT responsive while loading large image files.
 */
public class ImageLoader extends SwingWorker<Void, Void> {

    private final String[] imagePaths;
    private final ImageLoadCallback callback;
    private Image[] loadedImages;

    // Callback interface for when loading completes
    public interface ImageLoadCallback {
        void onImagesLoaded(Image[] images);
    }

    public ImageLoader(String[] imagePaths, ImageLoadCallback callback) {
        this.imagePaths = imagePaths;
        this.callback = callback;
        this.loadedImages = new Image[imagePaths.length];
    }

    @Override
    protected Void doInBackground() throws Exception {
        for (int i = 0; i < imagePaths.length; i++) {
            loadedImages[i] = loadImage(imagePaths[i]);
        }
        return null;
    }

    @Override
    protected void done() {
        if (callback != null) {
            callback.onImagesLoaded(loadedImages);
        }
    }

    // Helper to load an image from file path
    private Image loadImage(String path) {
        try {
            return new ImageIcon(path).getImage();
        } catch (Exception e) {
            return null; // Image not found
        }
    }

    // Convenience method to start loading
    public static void loadAsync(String[] paths, ImageLoadCallback callback) {
        ImageLoader loader = new ImageLoader(paths, callback);
        loader.execute();
    }
}