package be.esi.lexandria.presenter;

import javafx.scene.image.Image;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ImageUtils {
    private static Map<String, Image> imageCache = new ConcurrentHashMap<>();

    public static Image getImage(String url){
        if (imageCache.containsKey(url)) {
            return imageCache.get(url);
        }

        try {
            Image image = new Image(url);
            imageCache.put(url, image);
            return image;
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement de l'image: " + url);
            return null;
        }
    }

    public static void addToCache(String url, Image image){
        imageCache.put(url, image);

    }


    public static boolean contains(String url) {
        return imageCache.containsKey(url);
    }




}
