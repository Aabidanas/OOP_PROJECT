package matchback.repository;

import java.io.IOException;
import java.util.List;
import matchback.model.ItemReport;

public interface ReportRepository {
    List<ItemReport> findAll();
    List<ItemReport> search(String query);
    void save(ItemReport report) throws IOException;
    void update(ItemReport report) throws IOException;
    void closeLostReport(String lostId) throws IOException;
    void closeMatchedPair(String lostId, String foundId) throws IOException;
}
