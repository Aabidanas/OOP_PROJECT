package matchback.matching;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MatchResult implements Comparable<MatchResult> {
    private final String lostId;
    private final String foundId;
    private final int score;
    private final List<String> reasons;

    public MatchResult(String lostId, String foundId, int score, List<String> reasons) {
        if (score < 0 || score > 100) throw new IllegalArgumentException("Score must be 0..100");
        this.lostId = lostId;
        this.foundId = foundId;
        this.score = score;
        this.reasons = Collections.unmodifiableList(new ArrayList<>(reasons));
    }

    public String getLostId() { return lostId; }
    public String getFoundId() { return foundId; }
    public int getScore() { return score; }
    public List<String> getReasons() { return reasons; }

    @Override
    public int compareTo(MatchResult other) {
        int byScore = Integer.compare(other.score, score);
        return byScore != 0 ? byScore : foundId.compareTo(other.foundId);
    }

    @Override
    public String toString() { return foundId + " — " + score + "/100"; }
}
