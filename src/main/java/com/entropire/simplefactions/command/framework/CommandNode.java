package com.entropire.simplefactions.command.framework;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.entropire.simplefactions.chat.ChatMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public abstract class CommandNode implements CommandExecutor, TabCompleter {
    private final Map<String, CommandNode> children = new HashMap<>();
    private final String commandName;
    private final String commandDescription;
    private final @Nullable String permission;

    public List<CommandNode> getChildren(){
        return children.values().stream().toList();
    }

    public List<CommandNode> getChildren(CommandSender sender){
        return children.values().stream().filter(child -> child.canUse(sender)).toList();
    }

    public String getCommandName(){
        return commandName;
    }

    public String getCommandDescription(){
        return commandDescription;
    }

    public @Nullable String getPermission(){
        return permission;
    }

    public CommandNode(String commandName, String commandDescription, @Nullable String permission) {
        this.commandName = commandName;
        this.commandDescription = commandDescription;
        this.permission = permission;
    }

    public void register(CommandNode command){
        children.put(command.commandName, command);
    }

    public boolean canUse(CommandSender sender){
        return permission == null || sender.hasPermission(permission);
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String alias, String[] args){
        if (!canUse(sender)) {
            sender.sendMessage("You don't have permission to use this command.");
            return true;
        }

        if (args.length > 0) {
            if(args[0].equalsIgnoreCase("help")){
                onHelp(sender, Arrays.copyOfRange(args, 1, args.length));
                return true;
            }

            CommandNode child = children.get(args[0].toLowerCase());

            if (child != null) {
                return child.onCommand(sender, command, alias, Arrays.copyOfRange(args, 1, args.length));
            }
        }

        return execute(sender, args);
    }

    @Override
    public List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String alias, String[] args){
        if (!canUse(sender)) return List.of();

        if (args.length == 1 && !children.isEmpty()) {
            return getChildren(sender).stream()
                    .map(CommandNode::getCommandName)
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .toList();
        }

        CommandNode child = args.length > 0 ? children.get(args[0].toLowerCase()) : null;

        if (child != null) {
            return child.onTabComplete(sender, command, alias, Arrays.copyOfRange(args, 1, args.length));
        }

        return tabComplete(sender, args);
    }

    private void onHelp(CommandSender sender, String[] args){
        ChatMessage message = new ChatMessage()
                .title(commandName + " - help")
                .textIf(!commandDescription.isEmpty(), commandDescription)
                .message(help(sender, args))
                .title(null);

        message.sendTo(sender);
    }

    public abstract boolean execute(CommandSender sender, String[] args);

    public abstract List<String> tabComplete(CommandSender sender, String[] args);

    public abstract ChatMessage help(CommandSender sender, String[] args);
}
