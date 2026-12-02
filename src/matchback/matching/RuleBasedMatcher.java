package matchback.matching;

import matchback.model.FoundItem;
import matchback.model.LostItem;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.StringTokenizer;

/** Explainable, heuristic similarity score; not an ownership probability. */
public class RuleBasedMatcher implements MatchingStrategy {
    @Override
    public MatchResult match(LostItem lost, FoundItem found) {
        if (lost == null || found == null) throw new IllegalArgumentException("Reports cannot be null");
        int score = 0;
        List<String> reasons = new ArrayList<>();
        if (same(lost.getCategory(), found.getCategory())) {
            score += 30;
            reasons.add("Same category (+30)");
        }
        if (same(lost.getColor(), found.getColor())) {
            score += 20;
            reasons.add("Matching colour (+20)");
        }
        if (same(lost.getLocation(), found.getLocation())) {
            score += 20;
            reasons.add("Same location (+20)");
        } else if (overlap(lost.getLocation(), found.getLocation()) > 0) {
            score += 10;
            reasons.add("Partially matching location (+10)");
        }
        long days = Math.abs(ChronoUnit.DAYS.between(lost.getDate(), found.getDate()));
        if (days <= 2) {
            score += 15;
            reasons.add("Dates within two days (+15)");
        } else if (days <= 7) {
            score += 8;
            reasons.add("Dates within seven days (+8)");
        }
        double similarity = overlap(lost.getDescription(), found.getDescription());
        int descriptionPoints = (int) Math.round(15 * similarity);
        if (descriptionPoints > 0) {
            score += descriptionPoints;
            reasons.add("Description keyword overlap (+" + descriptionPoints + ")");
        }
        if (reasons.isEmpty()) reasons.add("No matching criteria found");
        return new MatchResult(lost.getId(), found.getId(), score, reasons);
    }

    private static boolean same(String a, String b) {
        return a.trim().equalsIgnoreCase(b.trim());
    }

    private static double overlap(String a, String b) {
        List<String> left = words(a);
        List<String> right = words(b);
        if (left.isEmpty() || right.isEmpty()) return 0;
        int commonWords = 0;
        for (String word : left) {
            if (right.contains(word)) commonWords++;
        }
        int totalDifferentWords = left.size() + right.size() - commonWords;
        return (double) commonWords / totalDifferentWords;
    }

    private static List<String> words(String text) {
        // Keep each useful word once so repetition does not increase the score.
        StringBuilder cleaned = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char letter = text.charAt(i);
            if (Character.isLetterOrDigit(letter)) cleaned.append(letter);
            else cleaned.append(' ');
        }
        StringTokenizer tokens = new StringTokenizer(cleaned.toString().toLowerCase(Locale.ROOT));
        List<String> words = new ArrayList<>();
        while (tokens.hasMoreTokens()) {
            String word = tokens.nextToken();
            if (!isCommonWord(word) && !words.contains(word)) words.add(word);
        }
        return words;
    }

    private static boolean isCommonWord(String word) {
        String[] commonWords = {"a", "an", "the", "and", "in", "at", "of", "with"};
        for (String common : commonWords) {
            if (common.equals(word)) return true;
        }
        return false;
    }
}
