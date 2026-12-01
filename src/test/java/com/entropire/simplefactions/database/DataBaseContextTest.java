package com.entropire.simplefactions.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.entropire.simplefactions.objects.Result;
import com.entropire.simplefactions.player.ChatMode;
import com.entropire.simplefactions.player.FactionPlayer;
import com.entropire.simplefactions.testsupport.TestDatabase;

class DataBaseContextTest {

    @TempDir
    Path tempDir;

    private Path dbFile() {
        return tempDir.resolve("Simple-Faction.db");
    }

    private SchemaStatus init(DataBaseContext db, String pluginVersion) {
        Result<SchemaStatus> result = db.initSchema(pluginVersion);
        Result.Success<SchemaStatus> success = assertInstanceOf(Result.Success.class, result, () -> "initSchema failed: " + result);
        return success.value();
    }

    private void execute(String sql) throws Exception {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile());
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }

    @Test
    void databaseWithoutVersionInfoIsIncompatible() throws Exception {
        execute("CREATE TABLE factions (uuid TEXT PRIMARY KEY)");
        DataBaseContext db = new DataBaseContext(dbFile().toString());

        SchemaStatus.Incompatible status = assertInstanceOf(SchemaStatus.Incompatible.class, init(db, "3.0"));
        assertEquals(0, status.foundSchemaVersion());
        assertEquals(null, status.createdByPluginVersion());
    }

    @Test
    void databaseFromOtherSchemaVersionReportsItsPluginVersion() throws Exception {
        DataBaseContext db = new DataBaseContext(dbFile().toString());
        init(db, "3.0");
        execute("UPDATE plugin_meta SET value = '" + (DataBaseContext.SCHEMA_VERSION + 1) + "' WHERE key = 'schema_version'");
        execute("UPDATE plugin_meta SET value = '4.2' WHERE key = 'plugin_version'");

        SchemaStatus.Incompatible status = assertInstanceOf(SchemaStatus.Incompatible.class, init(db, "3.0"));
        assertEquals(DataBaseContext.SCHEMA_VERSION + 1, status.foundSchemaVersion());
        assertEquals("4.2", status.createdByPluginVersion());
    }

    @Test
    void aFailedTransactionDoesNotKeepItsChanges() {
        TestDatabase test = TestDatabase.create(tempDir);

        Result<Boolean> result = test.db.transaction(conn -> {
            test.playerRepository.saveIfNotExists(conn, new FactionPlayer(UUID.randomUUID(), "Alice", ChatMode.PUBLIC, Instant.now()));
            return new Result.Failure<>("refused");
        });

        assertInstanceOf(Result.Failure.class, result);
        assertEquals(0, test.count("players"));
    }

    @Test
    void aTransactionThatThrowsDoesNotKeepItsChanges() {
        TestDatabase test = TestDatabase.create(tempDir);

        Result<Boolean> result = test.db.transaction(conn -> {
            test.playerRepository.saveIfNotExists(conn, new FactionPlayer(UUID.randomUUID(), "Alice", ChatMode.PUBLIC, Instant.now()));
            throw new IllegalStateException("boom");
        });

        assertInstanceOf(Result.Error.class, result);
        assertEquals(0, test.count("players"));
    }

    @Test
    void anUnreadableDatabaseIsAnErrorNotAnException() throws Exception {
        TestDatabase test = TestDatabase.create(tempDir);
        test.corruptFile();

        assertInstanceOf(Result.Error.class, test.db.withConnection(conn -> new Result.Success<>(conn.createStatement().executeQuery("SELECT * FROM players").next())));
        assertInstanceOf(Result.Error.class, test.db.transaction(conn -> new Result.Success<>(conn.createStatement().executeQuery("SELECT * FROM players").next())));
        assertInstanceOf(Result.Error.class, test.db.initSchema("test"));
    }
}
