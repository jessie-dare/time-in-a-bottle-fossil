package com.haoict.tiab.commands;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;

import com.haoict.tiab.config.Constants;
import com.haoict.tiab.config.TiabConfig;
import com.haoict.tiab.items.TimeInABottleItem;

/**
 * /tiabf addTime|removeTime <seconds>
 *
 * Grants or removes stored time on every Time In A Bottle in the player's
 * inventory. Requires permission level 2, like the original mod's commands.
 * Messages are sent as translatable chat components so each client sees them
 * in its own language.
 */
public class CommandTiab extends CommandBase {

    private static final String ADD_TIME = "addTime";
    private static final String REMOVE_TIME = "removeTime";
    private static final String PERMISSION_COMMAND = "tiabf";
    private static final String USAGE_KEY = "tiabf.command.usage";

    @Override
    public String getCommandName() {
        return "tiabf";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return StatCollector.translateToLocal(USAGE_KEY);
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length < 1 || args.length > 2) {
            send(sender, USAGE_KEY);
            return;
        }

        String subCommand = args[0];
        boolean isAdd = ADD_TIME.equalsIgnoreCase(subCommand);
        if (!isAdd && !REMOVE_TIME.equalsIgnoreCase(subCommand)) {
            send(sender, "tiabf.command.unknown_subcommand", subCommand);
            return;
        }

        if (args.length < 2) {
            send(sender, "tiabf.command.empty_time");
            return;
        }

        if (!(sender instanceof EntityPlayer)) {
            send(sender, "tiabf.command.player_only");
            return;
        }
        if (!sender.canCommandSenderUseCommand(2, PERMISSION_COMMAND)) {
            send(sender, "tiabf.command.no_permission");
            return;
        }

        EntityPlayer player = (EntityPlayer) sender;
        int seconds;
        try {
            seconds = Integer.parseInt(args[1]);
        } catch (NumberFormatException exception) {
            send(player, "tiabf.command.invalid_time");
            return;
        }
        if (seconds <= 0) {
            send(player, "tiabf.command.invalid_time");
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
            send(player, "tiabf.command.no_bottle");
        } else {
            send(player, isAdd ? "tiabf.command.added" : "tiabf.command.removed", Integer.valueOf(seconds));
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

    private static void send(ICommandSender sender, String translationKey, Object... args) {
        IChatComponent message = new ChatComponentTranslation(translationKey, args);
        sender.addChatMessage(message);
    }
}
