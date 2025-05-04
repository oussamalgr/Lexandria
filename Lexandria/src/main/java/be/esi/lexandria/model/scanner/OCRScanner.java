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
 * Performs Optical Character Recognition (OCR) on book cover images.
 * <p>
 * This class uses Tesseract and OpenCV to scan book cover images and extract text.
 * It implements various image processing techniques to improve OCR accuracy, such as
 * grayscale conversion, adaptive thresholding, Otsu thresholding, image resizing,
 * and contrast enhancement.
 * </p>
 * <p>
 * Based on recommendations from the Tesseract GitHub documentation:
 * <a href="https://tesseract-ocr.github.io/tessdoc/ImproveQuality.html">...</a>
 * </p>
 */
public class OCRScanner {

    /**
     * Static initializer that loads the OpenCV library.
     * https://stackoverflow.com/questions/77045826/java-lang-unsatisfiedlinkerror-opencv-library-not-found-in-springboot-with-grad
     * https://stackoverflow.com/questions/18625948/opencv-java-unsatisfiedlinkerror
     */
    static {
        OpenCV.loadLocally();
    }

    // Thread pool for parallel processing
    /*
    - A thread pool where each thread has its own "task queue".
    - But if a thread finishes its tasks before the others, it will "steal" tasks from another busy thread.
    */
    private static final ExecutorService executor = Executors.newWorkStealingPool();

    // Define multiple PSM modes to try
    /*
    3 : Default mode, Tesseract automatically detects the layout of the text (columns, paragraphs, etc.)
    6 : Assumes a single uniform block of text (useful for clean lines of text)
    11 : Assumes many small disorganized text blocks with no structure
    --> Helps adapt Tesseract's behavior to different possible image structures
    */
    private static final int[] PSM_MODES = {6, 11, 3};

    // Limit the number of image variants to generate for OCR
    private static final int MAX_IMAGE_VARIANTS = 5;

    // Optimal DPI for OCR (300 dpi recommended by Tesseract)
    private static final int OPTIMAL_DPI = 300;

    // Maximum wait time for an OCR task
    private static final long OCR_TIMEOUT_SECONDS = 20;

    /**
     * Scans an image file and extracts text using OCR.
     * <p>
     * This method processes the image through multiple optimizations and
     * attempts to extract text using different Tesseract configurations.
     * It runs these operations in parallel for better performance.
     * </p>
     *
     * @param imageFile The image file to scan
     * @return The extracted text, or an empty string if extraction failed
     */
    public String scan(File imageFile) {
        String result = "";
        try {
            String imagePath = imageFile.getAbsolutePath();

            // Mat represents an image/matrix containing rows and cols of data
            Mat originalImage = Imgcodecs.imread(imagePath);
            if (originalImage.empty()) {
                System.err.println("ERREUR: Impossible de charger l'image avec OpenCV");
                return "";
            }

            System.out.println("\nInformations sur l'image:");
            System.out.println("Dimensions: " + originalImage.rows() + "x" + originalImage.cols());
            System.out.println("Type d'image: " + originalImage.type());

            // Optimizing the size of the image for the OCR
            Mat optimizedImage = optimizeImageSize(originalImage);

            // Creating a list of limited image variants for the OCR
            List<Mat> processedImages = createLimitedImageVariants(optimizedImage, MAX_IMAGE_VARIANTS);

            // Processing the OCR scanning treatment by multi-threading
            List<Future<String>> ocrResults = new ArrayList<>();

            for (Mat image : processedImages) {
                for (int psmMode : PSM_MODES) {
                    ocrResults.add(executor.submit(() -> performOCR(image, psmMode)));
                }
            }

            // Recover the results within a timeout limit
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

            // Combine and return the results
            result = combineResults(textResults);

        } catch (Exception e) {
            System.err.println("Erreur détaillée:");
            e.printStackTrace();
        }

        return result;
    }

    /**
     * Optimizes image size for optimal OCR performance.
     * <p>
     * Resizes the image to have an optimal DPI (dots per inch) of 300,
     * which is recommended by Tesseract for best OCR results.
     * </p>
     *
     * @param image The original image
     * @return The optimized image
     */
    private Mat optimizeImageSize(Mat image) {
        /*
        - Calculate the scaling ratio to reach the optimal DPI
        - We assume the image is roughly A4 size, about 210mm wide ≈ 8.5 inches for DPI (dots per inch)
        - According to the GitHub documentation, Tesseract performs significantly better at around 300 DPI
        - If an image is at 100 DPI, then scaleFactor = 300 / 100 = 3.0 → we resize it (too small otherwise)
        - If the image is already at 260 DPI, then scaleFactor = 300 / 260 ≈ 1.15 → no need to resize
        */
        double currentDPI = Math.max(image.rows(), image.cols()) / 8.5;
        double scaleFactor = OPTIMAL_DPI / currentDPI;

        // Only resize if necessary (avoid unnecessary scaling)
        if (scaleFactor < 0.8 || scaleFactor > 1.5) {
            Mat resized = new Mat();
            Size newSize = new Size(image.cols() * scaleFactor, image.rows() * scaleFactor);
            Imgproc.resize(image, resized, newSize, 0, 0, Imgproc.INTER_CUBIC);
            return resized;
        }

        // Clone the image to avoid modifying the original if another process is using it
        return image.clone();
    }

    /**
     * Creates a limited number of image variants optimized for OCR.
     * <p>
     * Generates different variants of the same image with different
     * processing techniques applied, such as grayscale conversion,
     * adaptive thresholding, Otsu thresholding, etc.
     * </p>
     *
     * @param originalImage The original image
     * @param maxVariants   Maximum number of variants to create
     * @return A list of image variants
     */
    private List<Mat> createLimitedImageVariants(Mat originalImage, int maxVariants) {
        List<Mat> variants = new ArrayList<>();

        // 1. Convert to grayscale (base for other transformations)
        Mat grayImage = new Mat();
        Imgproc.cvtColor(originalImage, grayImage, Imgproc.COLOR_BGR2GRAY); // converts blue/green/red to grayscale
        variants.add(grayImage);

        // 2. If lighting is uneven: convert to black and white
        Mat adaptiveThreshold = new Mat();

        // thresholding: transforms an image to black and white based on pixel intensity (0 to 255)
        // applies a local threshold in each small neighborhood of the image
        // useful for problematic lighting: e.g., one half is bright, the other is dark – a single threshold would fail
        Imgproc.adaptiveThreshold(
                grayImage,
                adaptiveThreshold,
                255, // max white value assigned to pixels above the threshold
                Imgproc.ADAPTIVE_THRESH_GAUSSIAN_C, // algorithm for calculating the threshold
                Imgproc.THRESH_BINARY, // thresholding method: if pixel > threshold → white, else black
                11, // size of the neighborhood around each pixel used to calculate the threshold
                2 // increase contrast to better separate darker from lighter pixels
        );
        variants.add(adaptiveThreshold);

        if (variants.size() >= maxVariants) return variants;

        // 3. Otsu threshold – good for images that are too bright or too dark: converts grayscale to "blackscale" and "whitescale"
        Mat otsuThreshold = new Mat();
        Imgproc.threshold(
                grayImage,
                otsuThreshold,
                0,    // no fixed threshold needed, Otsu computes it
                255,        // max white value assigned to pixels above the threshold
                Imgproc.THRESH_BINARY | Imgproc.THRESH_OTSU
                // white if pixel > threshold, else black | threshold is computed using Otsu's method
        );
        variants.add(otsuThreshold);

        if (variants.size() >= maxVariants) return variants;

        // 4. Resize by x1.5 (useful for small characters)
        Mat scaledImage = new Mat();
        Imgproc.resize(grayImage, scaledImage, new Size(), 1.5, 1.5, Imgproc.INTER_CUBIC);
        // Bicubic interpolation = image resizing algorithm that gives sharper results than INTER_LINEAR (bilinear)

        variants.add(scaledImage);

        if (variants.size() >= maxVariants) return variants;

        // 5. Enhance contrast to improve distinction between text and background
        Mat enhancedContrastImage = new Mat();
        Core.normalize(grayImage, enhancedContrastImage, 0, 255, Core.NORM_MINMAX);
        // increases the difference between darker and lighter pixels
        variants.add(enhancedContrastImage);

        return variants;
    }

    /**
     * Performs OCR on a single image with specified parameters.
     * <p>
     * Configures Tesseract with optimal parameters for the given image
     * and PSM mode, then runs the OCR process.
     * </p>
     *
     * @param image   The image to process
     * @param psmMode The Page Segmentation Mode to use
     * @return The extracted text
     * @throws Exception If OCR processing fails
     */
    private String performOCR(Mat image, int psmMode) throws Exception {
        // Configure Tesseract
        Tesseract tesseract = new Tesseract();

        // Set the data path
        String userDir = System.getProperty("user.dir");
        String tessdataPath = userDir + "\\src\\main\\resources\\data\\";
        System.setProperty("TESSDATA_PREFIX", tessdataPath);
        tesseract.setDatapath(tessdataPath);

        // Set languages
        tesseract.setLanguage("fra+eng");

        // Optimize Tesseract variables for speed
        tesseract.setVariable("tessedit_char_whitelist",
                "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-:. ");
        /*
            3 : Default mode, Tesseract automatically detects the layout of the text (columns, paragraphs, etc.)
            6 : Assumes a single uniform block of text (useful for clean text lines)
            11 : Assumes many small disorganized text blocks, no structure
            --> Used to adapt Tesseract’s behavior to various possible image layouts

            private static final int[] PSM_MODES = {6, 11, 3};
        */
        tesseract.setVariable("tessedit_pageseg_mode", String.valueOf(psmMode));

        // Convert Mat → byte[] → BufferedImage (format readable by Tesseract)
        MatOfByte matOfByte = new MatOfByte();
        Imgcodecs.imencode(".png", image, matOfByte);
        byte[] byteArray = matOfByte.toArray();

        // Convert to BufferedImage for Tesseract
        ByteArrayInputStream bis = new ByteArrayInputStream(byteArray);
        BufferedImage bufferedImage = ImageIO.read(bis);
        bis.close();

        // Execute OCR
        return tesseract.doOCR(bufferedImage);
    }

    /**
     * Combines multiple OCR results, prioritizing text that resembles ISBNs.
     * <p>
     * If any result contains the string "ISBN", it is returned immediately.
     * Otherwise, all results are combined.
     * </p>
     *
     * @param results List of OCR results
     * @return The combined text
     */
    private String combineResults(List<String> results) {
        if (results.isEmpty()) {
            return "";
        }

        // Check every single result individually serching for an ISBN
        for (String result : results) {
            // If a clear "ISBN" pattern was found, return it directly
            if (result.contains("ISBN")) {
                return result;
            }
        }

        // Si aucun résultat ne contient "ISBN", combiner tous les résultats
        // If no result containing "ISBN" was found, combine all results
        StringBuilder combinedResult = new StringBuilder();
        for (String result : results) {
            combinedResult.append(result).append("\n");
        }

        return combinedResult.toString();
    }
}