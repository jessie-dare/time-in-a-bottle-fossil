package com.haoict.tiab.commands;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;

import com.haoict.tiab.config.Constants;
import com.haoict.tiab.config.TiabConfig;
import com.haoict.tiab.items.TimeInABottleItem;

/**
 * /tiab addTime|removeTime <seconds>
 *
 * Grants or removes stored time on every Time In A Bottle in the player's
 * inventory. Requires permission level 2, like the original mod's commands.
 */
public class CommandTiab extends CommandBase {

    private static final String ADD_TIME = "addTime";
    private static final String REMOVE_TIME = "removeTime";
    private static final String PERMISSION_COMMAND = "tiab";

    @Override
    public String getCommandName() {
        return "tiab";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/tiab <addTime|removeTime> <seconds>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length < 1) {
            send(sender, "Empty time parameter!");
            return;
        }

        String subCommand = args[0];
        boolean isAdd = ADD_TIME.equalsIgnoreCase(subCommand);
        if (!isAdd && !REMOVE_TIME.equalsIgnoreCase(subCommand)) {
            send(sender, "Unknown subcommand '" + subCommand + "'. Usage: /tiab <addTime|removeTime> <seconds>");
            return;
        }

        if (args.length < 2) {
            send(sender, "Empty time parameter!");
            return;
        }

        if (!(sender instanceof EntityPlayer)) {
            send(sender, "This command can only be used by players.");
            return;
        }
        if (!sender.canCommandSenderUseCommand(2, PERMISSION_COMMAND)) {
            send(sender, "You need permission level 2 to use this command.");
            return;
        }

        EntityPlayer player = (EntityPlayer) sender;
        int seconds;
        try {
            seconds = Integer.parseInt(args[1]);
        } catch (NumberFormatException exception) {
            send(player, "Invalid time parameter! (is the number too big?)");
            return;
        }
        if (seconds < 0) {
            send(player, "Invalid time parameter! (is the number too big?)");
            return;
        }

        int maxSeconds = TiabConfig.maxStoredTime / Constants.TICKS_PER_SECOND;
        if (seconds > maxSeconds) {
            seconds = maxSeconds;
        }

        int ticks = seconds * Constants.TICKS_PER_SECOND;
        int modifiedBottles = 0;
        for (ItemStack stack : player.inventory.mainInventory) {
            modifiedBottles += adjustStack(stack, isAdd, ticks);
        }
        for (ItemStack stack : player.inventory.armorInventory) {
            modifiedBottles += adjustStack(stack, isAdd, ticks);
        }

        if (modifiedBottles == 0) {
            send(player, "No Time in a bottle item in inventory");
        } else {
            send(player, (isAdd ? "Added " : "Removed ") + seconds + " seconds");
        }
    }

    private static int adjustStack(ItemStack stack, boolean isAdd, int ticks) {
        if (stack == null || !(stack.getItem() instanceof TimeInABottleItem)) {
            return 0;
        }
        TimeInABottleItem item = (TimeInABottleItem) stack.getItem();
        int currentStoredEnergy = item.getStoredEnergy(stack);
        int delta = isAdd ? ticks : -Math.min(ticks, currentStoredEnergy);
        item.setStoredEnergy(stack, currentStoredEnergy + delta);
        return 1;
    }

    private static void send(ICommandSender sender, String message) {
        sender.addChatMessage(new ChatComponentText(message));
    }
}
