package db.migration;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V2__ensure_candidate_version extends BaseJavaMigration {
    @Override
    public void migrate(Context context) throws Exception {
        DatabaseMetaData metadata = context.getConnection().getMetaData();
        boolean found = false;
        try (ResultSet columns = metadata.getColumns(context.getConnection().getCatalog(),
                context.getConnection().getSchema(), null, null)) {
            while (columns.next()) {
                if ("candidates".equalsIgnoreCase(columns.getString("TABLE_NAME"))
                        && "version".equalsIgnoreCase(columns.getString("COLUMN_NAME"))) {
                    found = true;
                    break;
                }
            }
        }
        if (!found) {
            try (Statement statement = context.getConnection().createStatement()) {
                statement.execute("ALTER TABLE candidates ADD COLUMN version BIGINT NOT NULL DEFAULT 0");
            }
        }
    }
}
