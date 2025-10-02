package ie.dpd.repository;

import ie.dpd.model.TaskSummary;
import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

@ApplicationScoped
public class SummaryRepository {

    @Resource(name = "TaskDB")
    private DataSource dataSource;

    public TaskSummary generateAndSaveSummary() throws SQLException {
        int totalTasks = 0;
        int completedCount = 0;
        int pendingCount = 0;

        String countSql = "SELECT " +
                "COUNT(*) AS total, " +
                "SUM(CASE WHEN completed = TRUE THEN 1 ELSE 0 END) AS completed, " +
                "SUM(CASE WHEN completed = FALSE THEN 1 ELSE 0 END) AS pending " +
                "FROM tasks";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement countStmt = conn.prepareStatement(countSql);
             ResultSet rs = countStmt.executeQuery()) {
            if (rs.next()) {
                totalTasks = rs.getInt("total");
                completedCount = rs.getInt("completed");
                pendingCount = rs.getInt("pending");
            }
        }

        String insertSql = "INSERT INTO task_summaries (completed_count, pending_count, total_tasks, generated_at) " +
                "VALUES (?, ?, ?, ?)";

        TaskSummary summary = new TaskSummary();
        summary.setCompletedCount(completedCount);
        summary.setPendingCount(pendingCount);
        summary.setTotalTasks(totalTasks);
        summary.setGeneratedAt(LocalDateTime.now());

        try (Connection conn = dataSource.getConnection();
             PreparedStatement insertStmt = conn.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            insertStmt.setInt(1, completedCount);
            insertStmt.setInt(2, pendingCount);
            insertStmt.setInt(3, totalTasks);
            insertStmt.setTimestamp(4, Timestamp.valueOf(summary.getGeneratedAt()));
            insertStmt.executeUpdate();

            try (ResultSet keys = insertStmt.getGeneratedKeys()) {
                if (keys.next()) {
                    summary.setId(keys.getLong(1));
                }
            }
        }

        return summary;
    }
}


