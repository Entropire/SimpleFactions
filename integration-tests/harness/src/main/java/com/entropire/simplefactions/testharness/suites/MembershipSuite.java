package com.entropire.simplefactions.testharness.suites;

import static com.entropire.simplefactions.testharness.framework.SimpleFactionsPlugin.addMember;
import static com.entropire.simplefactions.testharness.framework.SimpleFactionsPlugin.checkShownAs;
import static com.entropire.simplefactions.testharness.framework.SimpleFactionsPlugin.factionOf;
import static com.entropire.simplefactions.testharness.framework.SimpleFactionsPlugin.joinedPlayer;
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

public final class MembershipSuite implements Suite {

    @Override
    public String name() {
        return "Membership";
    }

    @Override
    public List<TestCase> tests() {
        return List.of(
                test("the owner kicks a member", this::kickMember),
                test("kick tab completion suggests members", this::kickCompletion),
                test("a member leaves and can create their own faction", this::leaveFaction),
                test("members are listed with the owner first", this::membersList),
                test("a member sees their faction's owner with /f owner", this::ownFactionOwner),
                test("/f members is split into pages of 10, for your own faction and for another", this::membersPages),
                test("the owner transfers ownership to a member and can then leave", this::transferOwnership),
                test("modify owner tab completion suggests members", this::transferCompletion),
                test("a member who joins is shown with the faction prefix", this::joinShowsPrefix));
    }

    private void joinShowsPrefix() throws Exception {
        FakePlayer alice = joinedPlayer("Alice");
        FakePlayer bob = joinedPlayer("Bob");
        String faction = uniqueFactionName("red");
        run(alice, "create " + faction + " #00ff00");
        addMember(faction, bob);

        Events.join(bob);

        checkShownAs(bob, withPrefix(bob, faction, "#00ff00"), "of a member after joining");
    }

    private void ownFactionOwner() throws Exception {
        FakePlayer zoe = joinedPlayer("Zoe");
        FakePlayer bob = joinedPlayer("Bob");
        String faction = uniqueFactionName("red");
        run(zoe, "create " + faction);
        addMember(faction, bob);

        run(bob, "owner");

        Check.equal(List.of("The owner of your faction is " + zoe.name() + "."), bob.messages(), "/f owner");
    }

    private void transferOwnership() throws Exception {
        FakePlayer alice = joinedPlayer("Alice");
        FakePlayer bob = joinedPlayer("Bob");
        String faction = uniqueFactionName("red");
        run(alice, "create " + faction);
        addMember(faction, bob);
        alice.clearMessages();

        run(alice, "modify owner " + bob.name());

        Check.equal(List.of("You have transferred the faction ownership to " + bob.name() + "."), alice.messages(), "/f modify owner");
        run(bob, "owner");
        Check.equal(List.of("The owner of your faction is " + bob.name() + "."), bob.messages(), "/f owner after the transfer");
        alice.clearMessages();
        run(alice, "leave");
        Check.contains(alice.allText(), "You have left your faction.");
        Check.equal(faction, factionOf(bob), "faction of the new owner after the old owner left");
        checkShownAs(alice, alice.name(), "of the old owner after leaving");
    }

    private void transferCompletion() throws Exception {
        FakePlayer alice = joinedPlayer("Alice");
        FakePlayer bob = joinedPlayer("Bob");
        String faction = uniqueFactionName("red");
        run(alice, "create " + faction);
        addMember(faction, bob);

        Check.containsItem(tabComplete(alice, "modify owner " + bob.name().substring(0, 2)), bob.name(), "completions for /f modify owner");
    }

    private void membersPages() throws Exception {
        FakePlayer owner = joinedPlayer("Owner");
        String faction = uniqueFactionName("big");
        run(owner, "create " + faction);
        for (int i = 0; i < 10; i++) addMember(faction, joinedPlayer("Member"));
        FakePlayer outsider = joinedPlayer("Outsider");

        run(owner, "members");
        String firstPage = owner.allText();
        owner.clearMessages();
        run(owner, "members 2");
        String ownSecondPage = owner.allText();
        run(outsider, "members " + faction + " 2");
        String otherSecondPage = outsider.allText();

        Check.contains(firstPage, "Members of " + faction + " (1/2)");
        Check.equal(10, ListedNames.of(firstPage).size(), "members on the first page");
        Check.contains(ownSecondPage, "Members of " + faction + " (2/2)");
        Check.contains(ownSecondPage, "Use /f members [n] to see page n.");
        Check.contains(otherSecondPage, "Members of " + faction + " (2/2)");
        Check.contains(otherSecondPage, "Use /f members " + faction + " [n] to see page n.");
        List<String> lastMember = ListedNames.of(ownSecondPage);
        Check.equal(1, lastMember.size(), "members on the second page");
        Check.that(!ListedNames.of(firstPage).contains(lastMember.get(0)), lastMember.get(0) + " is on both pages");
        Check.equal(lastMember, ListedNames.of(otherSecondPage), "second page seen from another faction");
    }

    private void kickMember() throws Exception {
        FakePlayer alice = joinedPlayer("Alice");
        FakePlayer bob = joinedPlayer("Bob");
        String faction = uniqueFactionName("red");
        run(alice, "create " + faction);
        addMember(faction, bob);
        Events.join(bob);

        run(alice, "kick " + bob.name());

        Check.contains(alice.allText(), "You have kicked " + bob.name() + " from your faction.");
        Check.equal(null, factionOf(bob), "faction of the kicked member");
        checkShownAs(bob, bob.name(), "of the kicked member");
        run(bob, "members");
        Check.contains(bob.allText(), "You are not in a faction.");
    }

    private void kickCompletion() throws Exception {
        FakePlayer alice = joinedPlayer("Alice");
        FakePlayer bob = joinedPlayer("Bob");
        String faction = uniqueFactionName("red");
        run(alice, "create " + faction);
        addMember(faction, bob);

        Check.containsItem(tabComplete(alice, "kick " + bob.name().substring(0, 2)), bob.name(), "completions for /f kick");
    }

    private void leaveFaction() throws Exception {
        FakePlayer alice = joinedPlayer("Alice");
        FakePlayer bob = joinedPlayer("Bob");
        String faction = uniqueFactionName("red");
        run(alice, "create " + faction);
        addMember(faction, bob);

        run(bob, "leave");

        Check.contains(bob.allText(), "You have left your faction.");
        Check.equal(null, factionOf(bob), "faction after leaving");
        Check.equal(faction, factionOf(alice), "faction of the owner after a member left");
        String own = uniqueFactionName("own");
        run(bob, "create " + own);
        Check.equal(own, factionOf(bob), "faction after creating one");
    }

    private void membersList() throws Exception {
        FakePlayer zoe = joinedPlayer("Zoe");
        FakePlayer bob = joinedPlayer("Bob");
        FakePlayer carl = joinedPlayer("Carl");
        String faction = uniqueFactionName("red");
        run(zoe, "create " + faction);
        addMember(faction, carl);
        addMember(faction, bob);

        run(bob, "members " + faction);

        String text = bob.allText();
        int owner = text.indexOf(zoe.name());
        int first = text.indexOf(bob.name());
        int second = text.indexOf(carl.name());
        Check.that(owner >= 0 && owner < first && first < second,
                "Expected " + zoe.name() + ", then " + bob.name() + ", then " + carl.name() + " in:\n" + text);
    }
}
