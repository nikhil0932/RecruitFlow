package db.migration;

import java.sql.Statement;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V8__add_candidate_fulltext_index extends BaseJavaMigration {
    @Override
    public void migrate(Context context) throws Exception {
        String database = context.getConnection().getMetaData().getDatabaseProductName();
        if ("H2".equalsIgnoreCase(database)) {
            return;
        }
        if (!"MySQL".equalsIgnoreCase(database)) {
            throw new IllegalStateException("Candidate full-text index is not supported on " + database);
        }
        try (Statement statement = context.getConnection().createStatement()) {
            statement.execute("CREATE FULLTEXT INDEX idx_candidates_fulltext ON candidates (full_name, email)");
        }
    }
}
