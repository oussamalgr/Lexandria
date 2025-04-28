package be.esi.lexandria.model.scanner;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Classe spécialisée dans l'extraction et la validation d'ISBN à partir de texte
 */
public class ISBNExtractor {
    /**
     * Extrait un ISBN valide du texte OCR
     *
     * @param text Texte à analyser
     * @return ISBN extrait ou chaîne vide si aucun ISBN valide n'est trouvé
     */
    public String extractISBN(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }

        // Journaliser le résultat OCR brut pour le débogage
        System.out.println("Résultat OCR brut:\n" + text);

        // Pré-traiter le texte pour corriger les erreurs OCR courantes
        text = handleCommonOcrErrors(text);

        // Approche prioritaire: chercher directement après le mot "ISBN"
        String directIsbn = extractDirectISBN(text);
        if (!directIsbn.isEmpty()) {
            return directIsbn;
        }

        // Si l'approche prioritaire a échoué, utiliser les méthodes habituelles

        // Approche 1: Essayer de trouver les motifs ISBN avec préfixes courants
        String patternIsbn = extractViaPatterns(text);
        if (!patternIsbn.isEmpty()) {
            return patternIsbn;
        }

        // Approche 2: Rechercher tout nombre qui pourrait être un ISBN
        String digitIsbn = extractFromDigitSequences(text);
        if (!digitIsbn.isEmpty()) {
            return digitIsbn;
        }

        // Approche 3: Essayer de trouver des motifs de type ISBN avec erreurs OCR
        String correctedIsbn = extractWithOCRCorrection(text);
        if (!correctedIsbn.isEmpty()) {
            return correctedIsbn;
        }

        // Approche 4: Dernier recours - essayer de corriger les ISBN potentiels avec erreurs de somme de contrôle
        return tryFixChecksumErrors(text);
    }

    /**
     * Cherche un ISBN directement après le mot "ISBN"
     * Approche prioritaire pour l'extraction
     */
    private String extractDirectISBN(String text) {
        // Approche prioritaire: chercher directement après le mot "ISBN"
        Pattern directIsbnPattern = Pattern.compile("ISBN\\s*:?\\s*([0-9\\-xX]+)", Pattern.CASE_INSENSITIVE);
        Matcher directMatcher = directIsbnPattern.matcher(text);

        if (directMatcher.find()) {
            String candidate = directMatcher.group(1);
            // Nettoyer la chaîne pour ne garder que les chiffres et X (pour ISBN-10)
            String cleanCandidate = candidate.replaceAll("[^0-9Xx]", "");

            // Si nous avons un ISBN-13 valide, le retourner immédiatement
            if (cleanCandidate.length() == 13 && isValidISBN(cleanCandidate)) {
                System.out.println("ISBN trouvé directement après le mot-clé: " + cleanCandidate);
                return cleanCandidate;
            }

            // Si nous avons un ISBN-10 valide, le retourner immédiatement
            if (cleanCandidate.length() == 10 && isValidISBN(cleanCandidate)) {
                System.out.println("ISBN-10 trouvé directement après le mot-clé: " + cleanCandidate);
                return cleanCandidate;
            }

            return tryCleanAndExtractISBN(candidate, cleanCandidate);
        }

        return "";
    }

    /**
     * Essaie de nettoyer et d'extraire un ISBN valide à partir d'un candidat trouvé
     * Utile quand on a trouvé une chaîne après "ISBN" mais qu'elle n'est pas valide
     */
    private String tryCleanAndExtractISBN(String candidate, String cleanCandidate) {
        // Si la chaîne contient des tirets, essayons de la nettoyer et de vérifier à nouveau
        if (candidate.contains("-")) {
            String withoutDashes = candidate.replaceAll("-", "");
            if (isValidISBN(withoutDashes)) {
                System.out.println("ISBN avec tirets trouvé: " + withoutDashes);
                return withoutDashes;
            }
        }

        // Si nous avons trouvé une chaîne après "ISBN" mais qu'elle n'est pas valide,
        // tentons de la réparer ou d'en extraire un ISBN valide
        if (cleanCandidate.length() >= 13) {
            String isbn13Result = tryExtractISBN13(cleanCandidate);
            if (!isbn13Result.isEmpty()) {
                return isbn13Result;
            }
        }

        // Pour les ISBN-10
        if (cleanCandidate.length() >= 10) {
            String isbn10Part = cleanCandidate.substring(0, 10);
            if (isValidISBN(isbn10Part)) {
                System.out.println("ISBN-10 extrait de la chaîne après ISBN: " + isbn10Part);
                return isbn10Part;
            }
        }

        return "";
    }

    /**
     * Essaie d'extraire un ISBN-13 valide
     */
    private String tryExtractISBN13(String cleanCandidate) {
        // Pour les ISBN-13
        String isbn13Part = cleanCandidate.substring(0, 13);
        if (isValidISBN(isbn13Part)) {
            System.out.println("ISBN-13 extrait de la chaîne après ISBN: " + isbn13Part);
            return isbn13Part;
        }

        // Tenter de réparer un ISBN-13 potentiel
        if (cleanCandidate.startsWith("978") || cleanCandidate.startsWith("979")) {
            String potentialIsbn = fixIsbnChecksum(cleanCandidate.substring(0, 13));
            if (potentialIsbn != null && isValidISBN(potentialIsbn)) {
                System.out.println("ISBN-13 réparé: " + potentialIsbn);
                return potentialIsbn;
            }
        }

        return "";
    }

    /**
     * Cherche des ISBN en utilisant différents modèles regex
     * Approche 1: Essayer de trouver les motifs ISBN avec préfixes courants
     */
    private String extractViaPatterns(String text) {
        // Normaliser le texte: supprimer les espaces supplémentaires, les sauts de ligne, etc.
        String normalizedText = text.replaceAll("\\s+", " ").trim();

        // Motifs ISBN avec préfixes courants
        String[] isbnPatterns = {
                // Motifs ISBN-13 avec flexibilité pour les erreurs OCR
                "ISBN[\\s-]*13[\\s:]*([0-9OoIlZzSsBb\\-\\s]{13,19})", "ISBN[\\s-:]*([0-9OoIlZzSsBb\\-\\s]{13,19})",
                // Motifs ISBN-10 avec flexibilité pour les erreurs OCR
                "ISBN[\\s-]*10[\\s:]*([0-9OoIlZzSsBbXx\\-\\s]{10,15})", "ISBN[\\s-:]*([0-9OoIlZzSsBbXx\\-\\s]{10,15})",
                // Motifs EAN-13 (puisque EAN-13 est utilisé pour ISBN-13)
                "EAN[\\s-]*13[\\s:]*([0-9OoIlZzSsBb\\-\\s]{13,19})", "EAN[\\s-:]*([0-9OoIlZzSsBb\\-\\s]{13,19})",
                // Motifs génériques lorsque "ISBN" n'est pas clairement détecté
                "([0-9]{3}[\\s-][0-9]{1,5}[\\s-][0-9]{1,7}[\\s-][0-9]{1,7}[\\s-][0-9Xx]{1})", "([0-9]{13})", "([0-9]{10})"};

        // Essayer chaque motif dans l'ordre
        for (String pattern : isbnPatterns) {
            String result = findIsbnWithPattern(normalizedText, pattern);
            if (!result.isEmpty()) {
                return result;
            }
        }

        return "";
    }

    /**
     * Recherche un ISBN avec un motif spécifique
     */
    private String findIsbnWithPattern(String text, String patternStr) {
        Pattern pattern = Pattern.compile(patternStr, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(text);

        while (matcher.find()) {
            String candidate = matcher.group(1);
            // Corriger les erreurs OCR courantes dans le candidat
            candidate = correctOcrErrors(candidate);

            // Supprimer les caractères non-chiffres (et X pour ISBN-10)
            String cleanCandidate = candidate.replaceAll("[^0-9Xx]", "");

            if (isValidISBN(cleanCandidate)) {
                return cleanCandidate;
            }
        }

        return "";
    }

    /**
     * Extrait des ISBN à partir de séquences de chiffres
     * Approche 2: Rechercher tout nombre qui pourrait être un ISBN
     */
    private String extractFromDigitSequences(String text) {
        String normalizedText = text.replaceAll("\\s+", " ").trim();

        // Extraire toutes les séquences de chiffres qui pourraient être des ISBN
        List<String> potentialIsbns = findPotentialIsbnSequences(normalizedText);

        // Vérifier chaque ISBN potentiel
        for (String candidate : potentialIsbns) {
            // Pour les candidats trop longs, essayer d'extraire ISBN-13 ou ISBN-10
            if (candidate.length() > 13) {
                String result = extractIsbnFromLongSequence(candidate);
                if (!result.isEmpty()) {
                    return result;
                }
            }
            // Pour les candidats de longueur exacte, vérifier s'ils sont valides
            else if (candidate.length() == 13 || candidate.length() == 10) {
                if (isValidISBN(candidate)) {
                    return candidate;
                }
            }
        }

        return "";
    }

    /**
     * Trouve des séquences de chiffres qui pourraient être des ISBN
     */
    private List<String> findPotentialIsbnSequences(String text) {
        List<String> potentialIsbns = new ArrayList<>();

        // Extraire toutes les séquences de chiffres qui pourraient être des ISBN
        Pattern digitSequence = Pattern.compile("\\d{9,14}");
        Matcher digitMatcher = digitSequence.matcher(text);
        while (digitMatcher.find()) {
            potentialIsbns.add(digitMatcher.group());
        }

        // Essayer aussi de trouver des séquences de chiffres avec tirets ou espaces (courant pour les ISBN)
        Pattern separatedDigits = Pattern.compile("\\d+[\\s-]\\d+[\\s-]\\d+[\\s-]\\d+([\\s-]\\d+)?");
        Matcher sepMatcher = separatedDigits.matcher(text);
        while (sepMatcher.find()) {
            String sequence = sepMatcher.group().replaceAll("[^0-9]", "");
            potentialIsbns.add(sequence);
        }

        return potentialIsbns;
    }

    /**
     * Extrait un ISBN d'une longue séquence de chiffres
     */
    private String extractIsbnFromLongSequence(String sequence) {
        // Essayer de trouver un ISBN-13 valide dans la séquence
        for (int i = 0; i <= sequence.length() - 13; i++) {
            String subCandidate = sequence.substring(i, i + 13);
            if (isValidISBN(subCandidate)) {
                return subCandidate;
            }
        }

        // Essayer de trouver un ISBN-10 valide dans la séquence
        for (int i = 0; i <= sequence.length() - 10; i++) {
            String subCandidate = sequence.substring(i, i + 10);
            if (isValidISBN(subCandidate)) {
                return subCandidate;
            }
        }

        return "";
    }

    /**
     * Essaie d'extraire un ISBN en corrigeant les erreurs OCR
     * Approche 3: Essayer de trouver des motifs de type ISBN avec erreurs OCR
     */
    private String extractWithOCRCorrection(String text) {
        String normalizedText = text.replaceAll("\\s+", " ").trim();

        // Approche 3: Essayer de trouver des motifs de type ISBN avec erreurs OCR
        String digitsOnly = normalizedText.replaceAll("[^0-9OoIlZzSsBb]", "");
        digitsOnly = correctOcrErrors(digitsOnly);

        // Extraire les ISBN potentiels de longueur appropriée et les valider
        // Vérifier ISBN-13
        if (digitsOnly.length() >= 13) {
            for (int i = 0; i <= digitsOnly.length() - 13; i++) {
                String candidate = digitsOnly.substring(i, i + 13);
                if (isValidISBN(candidate)) {
                    return candidate;
                }
            }
        }

        // Vérifier ISBN-10
        if (digitsOnly.length() >= 10) {
            for (int i = 0; i <= digitsOnly.length() - 10; i++) {
                String candidate = digitsOnly.substring(i, i + 10);
                if (isValidISBN(candidate)) {
                    return candidate;
                }
            }
        }

        return "";
    }

    /**
     * Essaie de réparer les ISBN avec des erreurs de somme de contrôle
     * Approche 4: Dernier recours - essayer de corriger les ISBN potentiels avec erreurs de somme de contrôle
     */
    private String tryFixChecksumErrors(String text) {
        String normalizedText = text.replaceAll("\\s+", " ").trim();
        List<String> almostValidIsbns = new ArrayList<>();

        // Rechercher les nombres à 13 chiffres commençant par 978 ou 979 (probablement des ISBN avec erreurs de somme de contrôle)
        Pattern isbnPrefix = Pattern.compile("(978|979)\\d{10}");
        Matcher prefixMatcher = isbnPrefix.matcher(normalizedText);

        while (prefixMatcher.find()) {
            String candidate = prefixMatcher.group();
            almostValidIsbns.add(candidate);
        }

        // Essayer de corriger chaque ISBN presque valide en ajustant le chiffre de contrôle
        for (String candidate : almostValidIsbns) {
            String fixed = fixIsbnChecksum(candidate);
            if (fixed != null && isValidISBN(fixed)) {
                return fixed;
            }
        }

        // Si nous avons au moins un nombre à 13 chiffres, le retourner même si la validation échoue
        // C'est un dernier recours
        String digitsOnly = normalizedText.replaceAll("[^0-9]", "");
        if (digitsOnly.length() >= 13) {
            return digitsOnly.substring(0, 13);
        }

        // Impossible de trouver un ISBN valide
        return "";
    }

    /**
     * Prétraite le texte pour corriger les erreurs OCR courantes dans l'ensemble du texte
     */
    private String handleCommonOcrErrors(String text) {
        // Remplacer les erreurs OCR courantes dans le texte
        text = text.replaceAll("lSBN", "ISBN");  // L minuscule au lieu de I
        text = text.replaceAll("1SBN", "ISBN");  // 1 au lieu de I
        text = text.replaceAll("I5BN", "ISBN");  // 5 au lieu de S
        text = text.replaceAll("IS8N", "ISBN");  // 8 au lieu de B
        text = text.replaceAll("ISB1V", "ISBN"); // 1V au lieu de N

        // Nettoyer le texte - supprimer certains caractères spéciaux souvent inclus par erreur
        text = text.replaceAll("['\"`´''\\[\\]{}()<>]", "");

        return text;
    }

    /**
     * Corrige les erreurs OCR courantes dans les caractères ressemblant à des chiffres
     */
    private String correctOcrErrors(String text) {
        // Remplacer les lettres qui ressemblent à des chiffres
        text = text.replaceAll("O|o", "0");  // lettre O en chiffre 0
        text = text.replaceAll("I|l", "1");  // lettre I ou l en chiffre 1
        text = text.replaceAll("Z|z", "2");  // lettre Z en chiffre 2
        text = text.replaceAll("S|s", "5");  // lettre S en chiffre 5
        text = text.replaceAll("B|b", "8");  // lettre B en chiffre 8
        return text;
    }

    /**
     * Tente de corriger un ISBN avec une somme de contrôle incorrecte.
     */
    private String fixIsbnChecksum(String isbn) {
        if (isIsbnEmptyOrNull(isbn)) {
            return null;
        }
        // Nettoyer l'ISBN pour conserver uniquement les caractères valides
        isbn = cleanISBN(isbn);
        // Ne tenter de corriger que les ISBN-13
        if (isbn.length() == 13 && (isbn.startsWith("978") || isbn.startsWith("979"))) {
            try {
                int sum = calculateISBN13Checksum(isbn);
                int correctCheckDigit = calculateISBN13CheckDigit(sum);

                // Construire et retourner l'ISBN corrigé
                return isbn.substring(0, 12) + correctCheckDigit;

            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null; // Ne corrige pas d'autres formats
    }

    /**
     * Valide si une chaîne est un ISBN-10 ou ISBN-13 valide
     */
    private boolean isValidISBN(String isbn) {
        if (isIsbnEmptyOrNull(isbn)) {
            return false;
        }
        isbn = cleanISBN(isbn);
        if (isbn.length() == 13) {
            return isValidISBN13(isbn);
        } else if (isbn.length() == 10) {
            return isValidISBN10(isbn);
        }
        return false;
    }

    private boolean isIsbnEmptyOrNull(String isbn) {
        return isbn == null || isbn.isEmpty();
    }

    private String cleanISBN(String isbn) {
        return isbn.replaceAll("[^0-9Xx]", "");
    }

    /**
     * L'isbn13 est valide si sa somme de contrôle est divisible par 10
     */
    private boolean isValidISBN13(String isbn) {
        if (!isbn.startsWith("978") && !isbn.startsWith("979")) {
            return false;
        }

        try {
            int sum = calculateISBN13Checksum(isbn);
            int checkDigit = calculateISBN13CheckDigit(sum);
            return checkDigit == Integer.parseInt(isbn.substring(12, 13));
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Calculer la somme de contrôle basée sur les 12 premiers chiffres d'un ISBN
     * Chaque chiffre est multiplié par 1 s'il est pair, 3 s'il est impair
     * On somme chaque valeur
     */
    private int calculateISBN13Checksum(String isbn) {
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            int digit = Integer.parseInt(isbn.substring(i, i + 1));
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        return sum;
    }

    /**
     * Générer le 13e et dernier chiffre de l'isbn en fonction de la somme de contrôle
     * Il doit être égal au 13e chiffre de l'isbn pour qu'il soit valide
     */
    private int calculateISBN13CheckDigit(int sum) {
        return (10 - (sum % 10)) % 10;
    }

    /**
     * L'isbn10 est valide si sa somme de contrôle associée au dernier chiffre est divisible par 11
     */
    private boolean isValidISBN10(String isbn) {
        try {
            int sum = calculateISBN10Checksum(isbn);
            int checkDigit = calculateISBN10CheckDigit(isbn);
            return (sum + checkDigit) % 11 == 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Calculer la somme de contrôle basée sur les 9 premiers chiffres de l'isbn
     * On multiplie chaque chiffre dans un ordre décroissant commençant par 10
     */
    private int calculateISBN10Checksum(String isbn) {
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            int digit = Integer.parseInt(isbn.substring(i, i + 1));
            sum += (digit * (10 - i));
        }
        return sum;
    }

    /**
     * Vérifier ou calculer le 10e chiffre de l'isbn, peut être un chiffre ou "X"
     */
    private int calculateISBN10CheckDigit(String isbn) {
        char lastChar = isbn.charAt(9);
        if (lastChar == 'X' || lastChar == 'x') {
            return 10;
        } else {
            return Integer.parseInt(Character.toString(lastChar));
        }
    }
}