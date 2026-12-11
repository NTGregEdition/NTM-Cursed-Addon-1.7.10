package com.ntmcursed.llib.exceptions.messages;

import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;

public class TextWarningLeafia extends ChatComponentText {
	final String message;

	public TextWarningLeafia(String msg) {
		super("ERROR ");
		this.message = msg;
		this.appendSibling(new ChatComponentText(">").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)))
			.appendSibling(new ChatComponentText(">").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.DARK_RED)))
			.appendSibling(new ChatComponentText(" " + msg).setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
	}

	@Override
	public String toString() {
		return "ERROR " + EnumChatFormatting.RED + ">" + EnumChatFormatting.DARK_RED + ">" + EnumChatFormatting.RED + " " + message;
	}
}
