package com.entropire.simplefactions.command;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Path;
import java.util.List;

import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.entropire.simplefactions.faction.Faction;
import com.entropire.simplefactions.testsupport.PluginLog;
import com.entropire.simplefactions.testsupport.TestCommands;
import com.entropire.simplefactions.testsupport.TestDatabase;
import com.entropire.simplefactions.testsupport.TestPlayer;

class FactionCommandsTest {

    @TempDir
    Path tempDir;

    private TestDatabase test;
    private TestCommands commands;

    @BeforeEach
    void setUp() {
        test = TestDatabase.create(tempDir);
        commands = new TestCommands(test);
    }

    @ParameterizedTest
    @ValueSource(strings = {"create red", "delete", "list", "members", "owner", "leave", "kick Bob", "modify name blue", "modify color #ff0000", "modify owner Bob"})
    void theConsoleCannotUsePlayerCommands(String arguments) {
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);
        when(console.spigot()).thenReturn(mock(CommandSender.Spigot.class));
        when(console.hasPermission(anyString())).thenReturn(true);

        commands.run(console, arguments);

        verify(console).sendMessage("Only players can use this command.");
        assertEquals(0, test.count("factions"));
    }

    @Nested
    class DatabaseErrors {

        private PluginLog log;
        private TestPlayer alice;

        @BeforeEach
        void breakTheDatabase() throws Exception {
            log = PluginLog.capture();
            alice = commands.online("Alice");
            test.corruptFile();
        }

        @ParameterizedTest
        @ValueSource(strings = {"create red", "delete", "list", "members", "members red", "owner", "owner red", "leave", "kick Bob", "modify name blue", "modify color #ff0000", "modify owner Bob"})
        void aDatabaseErrorIsNotThrownOrReportedAsSuccess(String arguments) {
            assertDoesNotThrow(() -> commands.run(alice, arguments));

            assertEquals(1, alice.messages().size(), alice.allText());
            assertTrue(alice.allText().startsWith("Something went wrong"), alice.allText());
            assertTrue(log.hasSevere());
        }

        @ParameterizedTest
        @ValueSource(strings = {"kick B", "owner r", "members r", "modify owner B"})
        void aDatabaseErrorDuringTabCompletionSuggestsNothing(String arguments) {
            assertEquals(List.of(), assertDoesNotThrow(() -> commands.tabComplete(alice, arguments)));
            assertTrue(log.hasSevere());
        }
    }

    @Nested
    class Create {

        @Test
        void withoutANameDoesNotCreateAFaction() {
            TestPlayer alice = commands.online("Alice");

            commands.run(alice, "create");

            assertEquals(0, test.count("factions"));
            assertTrue(alice.allText().contains("/f create <faction name>"), alice.allText());
        }

        @Test
        void aRefusedCreateDoesNotFailSilently() {
            TestPlayer alice = commands.online("Alice");

            commands.run(alice, "create Red");

            assertEquals(List.of("A faction name must be 3-16 characters: lowercase letters, numbers or _."), alice.messages());
        }
    }

    @Nested
    class Delete {

        @Test
        void doesNotTellTheOwnerOrOtherFactionsThatTheFactionWasDeleted() {
            TestPlayer alice = commands.online("Alice");
            Faction red = commands.faction("red", alice);
            TestPlayer bob = commands.online("Bob");
            commands.member(red, bob);
            TestPlayer carol = commands.online("Carol");
            commands.faction("blue", carol);

            commands.run(alice, "delete");

            assertEquals(List.of("Your faction has been deleted."), bob.messages());
            assertFalse(alice.allText().contains("Your faction has been deleted."), alice.allText());
            assertTrue(carol.messages().isEmpty(), carol.allText());
        }

        @Test
        void deletingAFactionWithAnOfflineMemberDoesNotFail() {
            TestPlayer alice = commands.online("Alice");
            Faction red = commands.faction("red", alice);
            commands.member(red, commands.offline("Bob"));

            commands.run(alice, "delete");

            assertEquals(List.of("You have deleted your faction."), alice.messages());
            assertEquals(0, test.count("factions"));
        }
    }

    @Nested
    class Kick {

        @Test
        void withoutANameDoesNotKickAnybody() {
            TestPlayer alice = commands.online("Alice");
            Faction red = commands.faction("red", alice);
            commands.member(red, commands.online("Bob"));

            commands.run(alice, "kick");

            assertEquals(2, test.count("faction_memberships"));
            assertTrue(alice.allText().contains("/f kick <member name>"), alice.allText());
        }

        @Test
        void onlyTheKickedMemberIsTold() {
            TestPlayer alice = commands.online("Alice");
            Faction red = commands.faction("red", alice);
            TestPlayer bob = commands.online("Bob");
            TestPlayer carol = commands.online("Carol");
            commands.member(red, bob);
            commands.member(red, carol);

            commands.run(alice, "kick Bob");

            assertEquals(List.of("You have been kicked from your faction."), bob.messages());
            assertTrue(carol.messages().isEmpty(), carol.allText());
        }

        @Test
        void kickingAnOfflineMemberDoesNotFail() {
            TestPlayer alice = commands.online("Alice");
            Faction red = commands.faction("red", alice);
            commands.member(red, commands.offline("Bob"));

            commands.run(alice, "kick Bob");

            assertEquals(List.of("You have kicked Bob from your faction."), alice.messages());
        }

        @Test
        void tabCompletionDoesNotSuggestYourself() {
            TestPlayer alice = commands.online("Alice");
            Faction red = commands.faction("red", alice);
            commands.member(red, commands.online("Bob"));

            assertEquals(List.of("Bob"), commands.tabComplete(alice, "kick "));
        }

        @Test
        void tabCompletionDoesNotSuggestAnythingAfterTheName() {
            TestPlayer alice = commands.online("Alice");
            Faction red = commands.faction("red", alice);
            commands.member(red, commands.online("Bob"));

            assertEquals(List.of(), commands.tabComplete(alice, "kick Bob "));
        }
    }

    @Nested
    class Modify {

        @ParameterizedTest
        @ValueSource(strings = {"name", "color", "owner"})
        void withoutAValueChangesNothing(String subcommand) {
            TestPlayer alice = commands.online("Alice");
            Faction red = commands.faction("red", alice);
            commands.member(red, commands.online("Bob"));

            commands.run(alice, "modify " + subcommand);

            assertTrue(alice.allText().contains("/f modify " + subcommand + " <"), alice.allText());
            assertEquals("red", test.query("SELECT name FROM factions"));
            assertEquals("#ffffff", test.query("SELECT color FROM factions"));
            assertEquals("OWNER", test.query("SELECT role FROM faction_memberships WHERE player_uuid = ?", alice.uuid.toString()));
        }

        @Test
        void onlyTheNewOwnerIsTold() {
            TestPlayer alice = commands.online("Alice");
            Faction red = commands.faction("red", alice);
            TestPlayer bob = commands.online("Bob");
            TestPlayer carol = commands.online("Carol");
            commands.member(red, bob);
            commands.member(red, carol);

            commands.run(alice, "modify owner Bob");

            assertEquals(List.of("You are now the owner of your faction."), bob.messages());
            assertTrue(carol.messages().isEmpty(), carol.allText());
        }

        @Test
        void transferringToAnOfflineMemberDoesNotFail() {
            TestPlayer alice = commands.online("Alice");
            Faction red = commands.faction("red", alice);
            commands.member(red, commands.offline("Bob"));

            commands.run(alice, "modify owner Bob");

            assertEquals(List.of("You have transferred the faction ownership to Bob."), alice.messages());
        }

        @Test
        void ownerTabCompletionDoesNotSuggestYourself() {
            TestPlayer alice = commands.online("Alice");
            Faction red = commands.faction("red", alice);
            commands.member(red, commands.online("Bob"));

            assertEquals(List.of("Bob"), commands.tabComplete(alice, "modify owner "));
            assertEquals(List.of(), commands.tabComplete(alice, "modify owner Bob "));
        }
    }

    @Nested
    class Lists {

        @ParameterizedTest
        @ValueSource(strings = {"list abc", "list 0", "list 99999999999"})
        void anInvalidPageDoesNotBreakTheList(String arguments) {
            TestPlayer alice = commands.online("Alice");
            commands.faction("red", alice);

            commands.run(alice, arguments);

            assertTrue(alice.allText().contains("red"), alice.allText());
        }

        @ParameterizedTest
        @ValueSource(strings = {"members 0", "members 999", "members 99999999999", "members red abc"})
        void anInvalidPageDoesNotBreakTheMembersList(String arguments) {
            TestPlayer alice = commands.online("Alice");
            commands.faction("red", alice);

            commands.run(alice, arguments);

            assertTrue(alice.allText().contains("Alice"), alice.allText());
        }

        @Test
        void tabCompletionDoesNotSuggestEveryFactionForAnEmptyInput() {
            TestPlayer alice = commands.online("Alice");
            commands.faction("red", alice);

            assertEquals(List.of(), commands.tabComplete(alice, "owner "));
            assertEquals(List.of(), commands.tabComplete(alice, "members "));
        }
    }
}
