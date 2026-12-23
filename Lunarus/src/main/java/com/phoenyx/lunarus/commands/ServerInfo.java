package com.phoenyx.lunarus.commands;

import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import com.jagrosh.jdautilities.command.CommandEvent;
import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;

import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;

public class ServerInfo extends SlashCommand{
	public ServerInfo() {
		this.name = "say";
		this.help = "Make the bot send a message";
		this.aliases = new String[] {"s"};
		this.contexts = new InteractionContextType[] {InteractionContextType.GUILD, InteractionContextType.BOT_DM, InteractionContextType.PRIVATE_CHANNEL};
		this.options = Collections.singletonList(new OptionData(OptionType.STRING, "message", "enter a message for the bot to send").setRequired(true));
	}
	
	protected void execute(CommandEvent e) {
		String message = e.getArgs();
		e.getChannel().sendMessage(message).queue();
	}
	
	protected void execute(SlashCommandEvent e) {
		String message = e.optString("message");
		e.reply("Bot message sent").setEphemeral(true).queue(hook -> hook.deleteOriginal().queueAfter(5, TimeUnit.SECONDS));
		e.getChannel().asTextChannel().sendMessage(message).queue();
	}
}
