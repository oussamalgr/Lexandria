package be.esi.lexandria.model.scanner;

import net.sourceforge.tess4j.Tesseract;
import nu.pattern.OpenCV;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.core.Size;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * Afin d'améliorer la précisions de Tesseract, nous nous sommes baser sur les conseils donnés par la page github
 * officielle à l'adresse suivante : <a href="https://tesseract-ocr.github.io/tessdoc/ImproveQuality.html"/>
 */

public class OCRScanner {

    static {
        // charger la bibliothèque d'opencv
        OpenCV.loadLocally();
    }

    // Pool de threads pour le traitement parallèle
    /*
    - Pool de threads où chaque thread a sa propre "file de tâches".
    - Mais si un thread finit ses tâches avant les autres, il va "voler" des tâches à un autre thread encore occupé.
    */
    private static final ExecutorService executor = Executors.newWorkStealingPool();

    // Définir plusieurs modes PSM à essayer
    /*
    3 : traitement par défaut, tesseract détecte automatiquement l'organisation du texte (colonnes, paragraphes...)
    6 : Supposé être un seul bloc de texte uniforme (utile pour lignes de texte claires)
    11 : Supposé être beaucoup de petits blocs de texte désorganisés, sans structure
    --> sert à adapter le comportement de Tesseract à plusieurs cas de figures possibles quant à la structure de l'image
    */
    private static final int[] PSM_MODES = {6, 11, 3};

    // Limite le nombre de variantes d'images à générer pour l'OCR
    private static final int MAX_IMAGE_VARIANTS = 5;

    // DPI optimal pour l’OCR (300 dpi recommandé par Tesseract)
    private static final int OPTIMAL_DPI = 300;

    // Temps maximal d'attente pour une tâche OCR
    private static final long OCR_TIMEOUT_SECONDS = 20;

    public String scan(File imageFile) {
        String result = "";
        try {
            String imagePath = imageFile.getAbsolutePath();

            // Charger l'image avec opencv
            // Mat représente une image/matrice de données : rows, cols
            Mat originalImage = Imgcodecs.imread(imagePath);
            if (originalImage.empty()) {
                System.err.println("ERREUR: Impossible de charger l'image avec OpenCV");
                return "";
            }

            System.out.println("\nInformations sur l'image:");
            System.out.println("Dimensions: " + originalImage.rows() + "x" + originalImage.cols());
            System.out.println("Type d'image: " + originalImage.type());

            // Optimiser la taille de l'image pour l'OCR
            Mat optimizedImage = optimizeImageSize(originalImage);

            // Créer une liste limitée de variantes d'image pour l'OCR
            List<Mat> processedImages = createLimitedImageVariants(optimizedImage, MAX_IMAGE_VARIANTS);

            // Lancer le traitement OCR en parallèle
            List<Future<String>> ocrResults = new ArrayList<>();

            for (Mat image : processedImages) {
                for (int psmMode : PSM_MODES) {
                    ocrResults.add(executor.submit(() -> performOCR(image, psmMode)));
                }
            }

            // Récupérer les résultats avec timeout
            List<String> textResults = new ArrayList<>();

            for (Future<String> future : ocrResults) {
                try {
                    String ocrResult = future.get(OCR_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                    if (ocrResult != null && !ocrResult.trim().isEmpty()) {
                        textResults.add(ocrResult);
                    }
                } catch (TimeoutException e) {
                    System.out.println("Un scan OCR a dépassé le délai d'attente - ignoré");
                    future.cancel(true); // annule la tâche
                } catch (Exception e) {
                    System.err.println("Erreur lors d'un scan OCR: " + e.getMessage());
                }
            }

            // Combiner et retourner les résultats
            result = combineResults(textResults);

        } catch (Exception e) {
            System.err.println("Erreur détaillée:");
            e.printStackTrace();
        }

        return result;
    }

    /**
     * Optimise la taille de l'image pour l'OCR
     */
    private Mat optimizeImageSize(Mat image) {
        /*
        - Calculer le rapport de mise à l'échelle pour atteindre un DPI optimal
        - On imagine que l'image est au format A4, environ 210mm de largeur ~= 8.5 inchess pour le DPI (dots per inches)
        - À l'adresse du github, il est dit que Tesseract est bien plus performant avec un DPI proche de 300
        - Si une image fait 100 DPI, alors scaleFactor = 300 / 100 = 3.0 → on redimensionne (trop grande sinon)
        - Si l’image fait déjà 260 DPI, alors scaleFactor = 300 / 260 ≈ 1.15 → pas besoin de redimensionner
        */
        double currentDPI = Math.max(image.rows(), image.cols()) / 8.5;
        double scaleFactor = OPTIMAL_DPI / currentDPI;

        // Ne redimensionner que si nécessaire (éviter le redimensionnement inutile)
        if (scaleFactor < 0.8 || scaleFactor > 1.5) {
            Mat resized = new Mat();
            Size newSize = new Size(image.cols() * scaleFactor, image.rows() * scaleFactor);
            Imgproc.resize(image, resized, newSize, 0, 0, Imgproc.INTER_CUBIC);
            return resized;
        }

        // pour ne pas tranformer l'image originale si un autre process travaille sur celle retournée
        return image.clone();
    }

    /**
     * Crée un nombre limité de variantes d'image optimisées pour la vitesse
     */
    private List<Mat> createLimitedImageVariants(Mat originalImage, int maxVariants) {
        List<Mat> variants = new ArrayList<>();

        // 1. Convertit en niveaux de gris (base pour les autres transformations)
        Mat grayImage = new Mat();
        Imgproc.cvtColor(originalImage, grayImage, Imgproc.COLOR_BGR2GRAY); // blue/green/red convertit en gris
        variants.add(grayImage);

        // 2. Si l'éclairage est irrégulier : transformer en noir et blanc
        Mat adaptiveThreshold = new Mat();
        // seuil : transformer une image en noir et blanc en fonction de la valeur de la couleur du pixel entre 0 et 255
        // appliquer un seuil localement à chaque petit voisinage de l'image
        // utile pour les éclairages suspects : moitié éclairée et moitié sombre par exemple, un seuil unique échouerait
        Imgproc.adaptiveThreshold(
                grayImage,
                adaptiveThreshold,
                255, // valeur maximale du blanc donnée au pixel au-dessus du seuil
                Imgproc.ADAPTIVE_THRESH_GAUSSIAN_C, // algorithme de calcul du seuil
                Imgproc.THRESH_BINARY, // façon d'appliquer le seuil : si pixel > seuil → blanc, sinon noir
                11, // taille du voisinage autour de chaque pixel pour calculer le seuil
                2 // forcer le contraste pour mieux divisier les pixels moins clairs des moins sombres
        );
        variants.add(adaptiveThreshold);

        if (variants.size() >= maxVariants) return variants;

        // 3. Seuil d'Otsu - bon pour les images trop claires/sombres : transforme une image en niveaux de noir et blanc
        Mat otsuThreshold = new Mat();
        Imgproc.threshold(
                grayImage,
                otsuThreshold,
                0,    // pas préciser de seuil fixe car Otsu le calcule déjà
                255,        // valeur maximale du blanc donnée au pixel au-dessus du seuil
                Imgproc.THRESH_BINARY | Imgproc.THRESH_OTSU
                // blanc si pixel > seuil, sinon noir | le seuil est calculé par le traitement d'Otsu
        );
        variants.add(otsuThreshold);

        if (variants.size() >= maxVariants) return variants;

        // 4. Redimensionnement x1.5 (utile pour petits caractères)
        Mat scaledImage = new Mat();
        Imgproc.resize(grayImage, scaledImage, new Size(), 1.5, 1.5, Imgproc.INTER_CUBIC);
        // Interpolation bicubique = algorithme de redimensionnement d'image qui donne des résultats plus nets que
        // INTER_LINEAR (bilénéaire)
        variants.add(scaledImage);

        if (variants.size() >= maxVariants) return variants;

        // 5. Amélioration du contraste pour mieux voir la différence entre les lettres et le fond
        Mat enhancedContrastImage = new Mat();
        Core.normalize(grayImage, enhancedContrastImage, 0, 255, Core.NORM_MINMAX);
        // accentue la différence entre les pixels plus sombres et les plus clairs
        variants.add(enhancedContrastImage);

        return variants;
    }

    /**
     * Exécute l'OCR sur une image avec des paramètres optimisés
     */
    private String performOCR(Mat image, int psmMode) throws Exception {
        // Configurer Tesseract avec des paramètres optimaux pour la vitesse
        Tesseract tesseract = new Tesseract();

        // Définir le chemin des données
        String userDir = System.getProperty("user.dir");
        String tessdataPath = userDir + "\\src\\main\\resources\\data\\";
        System.setProperty("TESSDATA_PREFIX", tessdataPath);
        tesseract.setDatapath(tessdataPath);

        // Définir les langues
        tesseract.setLanguage("fra+eng");

        // Optimiser les variables Tesseract pour la vitesse
        tesseract.setVariable("tessedit_char_whitelist",
                "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-:. ");
        /*
            3 : traitement par défaut, tesseract détecte automatiquement l'organisation du texte (colonnes, paragraphes...)
            6 : Supposé être un seul bloc de texte uniforme (utile pour lignes de texte claires)
            11 : Supposé être beaucoup de petits blocs de texte désorganisés, sans structure
            --> sert à adapter le comportement de Tesseract à plusieurs cas de figures possibles quant à la structure de l'image

            private static final int[] PSM_MODES = {6, 11, 3};
        */
        tesseract.setVariable("tessedit_pageseg_mode", String.valueOf(psmMode));

        // Conversion Mat → byte[] → BufferedImage (format lisible par Tesseract)
        MatOfByte matOfByte = new MatOfByte();
        Imgcodecs.imencode(".png", image, matOfByte);
        byte[] byteArray = matOfByte.toArray();

        // Convertir en BufferedImage pour Tesseract
        ByteArrayInputStream bis = new ByteArrayInputStream(byteArray);
        BufferedImage bufferedImage = ImageIO.read(bis);
        bis.close();

        // Exécuter l'OCR avec un timeout interne
        return tesseract.doOCR(bufferedImage);
    }

    /**
     * Combine plusieurs résultats OCR, en donnant la priorité aux textes qui ressemblent à des ISBN
     */
    private String combineResults(List<String> results) {
        if (results.isEmpty()) {
            return "";
        }

        // Vérifier chaque résultat individuellement pour un ISBN
        for (String result : results) {
            // Si nous trouvons un motif ISBN clair, le retourner immédiatement
            if (result.contains("ISBN")) {
                return result;
            }
        }

        // Si aucun résultat ne contient "ISBN", combiner tous les résultats
        StringBuilder combinedResult = new StringBuilder();
        for (String result : results) {
            combinedResult.append(result).append("\n");
        }

        return combinedResult.toString();
    }
}