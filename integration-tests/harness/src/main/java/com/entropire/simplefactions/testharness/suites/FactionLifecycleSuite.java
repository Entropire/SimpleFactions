package com.entropire.simplefactions.testharness.suites;

import static com.entropire.simplefactions.testharness.framework.SimpleFactionsPlugin.addMember;
import static com.entropire.simplefactions.testharness.framework.SimpleFactionsPlugin.checkShownAs;
import static com.entropire.simplefactions.testharness.framework.SimpleFactionsPlugin.factionOf;
import static com.entropire.simplefactions.testharness.framework.SimpleFactionsPlugin.joinedPlayer;
import static com.entropire.simplefactions.testharness.framework.SimpleFactionsPlugin.query;
import static com.entropire.simplefactions.testharness.framework.SimpleFactionsPlugin.run;
import static com.entropire.simplefactions.testharness.framework.SimpleFactionsPlugin.tabComplete;
import static com.entropire.simplefactions.testharness.framework.SimpleFactionsPlugin.uniqueFactionName;
import static com.entropire.simplefactions.testharness.framework.SimpleFactionsPlugin.withPrefix;
import static com.entropire.simplefactions.testharness.framework.Suite.test;

import java.util.List;

import com.entropire.simplefactions.testharness.framework.Check;
import com.entropire.simplefactions.testharness.framework.Events;
import com.entropire.simplefactions.testharness.framework.FakePlayer;
import com.entropire.simplefactions.testharness.framework.ListedNames;
import com.entropire.simplefactions.testharness.framework.Suite;
import com.entropire.simplefactions.testharness.framework.TestCase;

public final class FactionLifecycleSuite implements Suite {

    @Override
    public String name() {
        return "Factions";
    }

    @Override
    public List<TestCase> tests() {
        return List.of(
                test("a player creates a faction and finds it in list, owner and members", this::createAndLookUp),
                test("owner and members tab completion suggest faction names", this::factionNameCompletion),
                test("the owner deletes the faction and every member ends up without one", this::deleteFaction),
                test("/f list is split into pages of 10", this::listPages),
                test("the owner renames the faction and changes its color", this::modifyNameAndColor));
    }

    private void createAndLookUp() throws Exception {
        FakePlayer alice = joinedPlayer("Alice");
        String faction = uniqueFactionName("red");

        run(alice, "create " + faction);
        Check.contains(alice.allText(), "You have created the faction " + faction + ".");
        Check.equal(faction, factionOf(alice), "faction of the creator");
        checkShownAs(alice, withPrefix(alice, faction, "#ffffff"), "of the creator");

        alice.clearMessages();
        run(alice, "list");
        Check.contains(alice.allText(), faction);

        alice.clearMessages();
        run(alice, "owner " + faction);
        Check.equal(List.of("The owner of " + faction + " is " + alice.name() + "."), alice.messages(), "/f owner " + faction);

        alice.clearMessages();
        run(alice, "members");
        Check.contains(alice.allText(), "Members of " + faction);
        Check.contains(alice.allText(), alice.name());
    }

    private void factionNameCompletion() throws Exception {
        FakePlayer alice = joinedPlayer("Alice");
        String faction = uniqueFactionName("tab");
        run(alice, "create " + faction);

        Check.containsItem(tabComplete(alice, "owner " + faction.substring(0, 3)), faction, "completions for /f owner");
        Check.containsItem(tabComplete(alice, "members " + faction.substring(0, 3)), faction, "completions for /f members");
    }

    private void deleteFaction() throws Exception {
        FakePlayer alice = joinedPlayer("Alice");
        FakePlayer bob = joinedPlayer("Bob");
        String faction = uniqueFactionName("red");
        run(alice, "create " + faction);
        addMember(faction, bob);
        Events.join(bob);

        run(alice, "delete");

        Check.contains(alice.allText(), "You have deleted your faction.");
        Check.equal(null, factionOf(alice), "faction of the owner after delete");
        Check.equal(null, factionOf(bob), "faction of the member after delete");
        checkShownAs(alice, alice.name(), "of the owner after delete");
        checkShownAs(bob, bob.name(), "of the member after delete");
        alice.clearMessages();
        run(alice, "owner " + faction);
        Check.contains(alice.allText(), "There is no faction named " + faction + ".");
    }

    private void modifyNameAndColor() throws Exception {
        FakePlayer alice = joinedPlayer("Alice");
        FakePlayer bob = joinedPlayer("Bob");
        String faction = uniqueFactionName("red");
        String renamed = uniqueFactionName("blue");
        run(alice, "create " + faction);
        addMember(faction, bob);
        Events.join(bob);
        alice.clearMessages();

        run(alice, "modify name " + renamed);
        Check.equal(List.of("Your faction has been renamed to " + renamed + "."), alice.messages(), "/f modify name");
        Check.equal(renamed, factionOf(alice), "faction of the owner after renaming");
        checkShownAs(alice, withPrefix(alice, renamed, "#ffffff"), "of the owner after renaming");
        checkShownAs(bob, withPrefix(bob, renamed, "#ffffff"), "of a member after renaming");
        alice.clearMessages();
        run(alice, "owner " + faction);
        Check.contains(alice.allText(), "There is no faction named " + faction + ".");

        alice.clearMessages();
        run(alice, "modify color #FF0000");
        Check.equal(List.of("Your faction color has been changed to #ff0000."), alice.messages(), "/f modify color");
        Check.equal("#ff0000", query("SELECT color FROM factions WHERE name = ?", renamed), "color of the faction");
        checkShownAs(alice, withPrefix(alice, renamed, "#ff0000"), "of the owner after changing the color");
        checkShownAs(bob, withPrefix(bob, renamed, "#ff0000"), "of a member after changing the color");
    }

    private void listPages() throws Exception {
        for (int i = 0; i < 11; i++) run(joinedPlayer("Owner"), "create " + uniqueFactionName("page"));
        FakePlayer alice = joinedPlayer("Alice");

        run(alice, "list");
        String firstPage = alice.allText();
        alice.clearMessages();
        run(alice, "list 2");
        String secondPage = alice.allText();

        Check.contains(firstPage, "Factions (1/");
        Check.contains(firstPage, "Use /f list [n] to see page n.");
        Check.contains(secondPage, "Factions (2/");
        Check.equal(10, ListedNames.of(firstPage).size(), "factions on the first page");
        Check.that(!ListedNames.of(secondPage).isEmpty(), "the second page is empty:\n" + secondPage);
        Check.that(ListedNames.of(secondPage).stream().noneMatch(ListedNames.of(firstPage)::contains),
                "the second page repeats factions from the first page:\n" + firstPage + "\n---\n" + secondPage);
    }
}
