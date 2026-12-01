package com.entropire.simplefactions.testharness.suites;

import static com.entropire.simplefactions.testharness.framework.Suite.test;

import java.util.List;

import org.bukkit.command.PluginCommand;

import com.entropire.simplefactions.testharness.framework.Check;
import com.entropire.simplefactions.testharness.framework.SimpleFactionsPlugin;
import com.entropire.simplefactions.testharness.framework.Suite;
import com.entropire.simplefactions.testharness.framework.TestCase;

public final class CommandRegistrationSuite implements Suite {

    @Override
    public String name() {
        return "Commands";
    }

    @Override
    public List<TestCase> tests() {
        return List.of(test("/faction is registered with alias /f", this::factionCommandIsRegistered));
    }

    private void factionCommandIsRegistered() {
        PluginCommand command = SimpleFactionsPlugin.factionCommand();
        Check.that(command.getPlugin() == SimpleFactionsPlugin.plugin(), "/faction belongs to " + command.getPlugin().getName());
        Check.containsItem(command.getAliases(), "f", "aliases of /faction");
        Check.that(command.getExecutor() != SimpleFactionsPlugin.plugin(), "/faction has no executor, so startPlugin() didn't finish");
    }
}
