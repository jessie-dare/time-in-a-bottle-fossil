package com.haoict.tiab.utils;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;

public final class SendMessage {

    public static void sendStatusMessage(EntityPlayer player, String message) {
        player.addChatComponentMessage(new ChatComponentText(message));
    }

    private SendMessage() {}
}
