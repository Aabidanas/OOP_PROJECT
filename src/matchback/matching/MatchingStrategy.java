package matchback.matching;

import matchback.model.FoundItem;
import matchback.model.LostItem;

public interface MatchingStrategy {
    MatchResult match(LostItem lost, FoundItem found);
}
