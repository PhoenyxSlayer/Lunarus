package com.phoenyx.lunarus.commands.modcommands;

import java.awt.Color;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageHistory;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;

public class Purge extends SlashCommand{
	public Purge() {
		this.name = "clear";
		this.help = "Clear last number of messages from chat.";
		this.contexts = new InteractionContextType[] {InteractionContextType.GUILD};
		this.aliases = new String[] {"clean", "purge", "c"};
		ArrayList<OptionData> options = new ArrayList<OptionData>();
		options.add(new OptionData(OptionType.INTEGER, "num", "Number of messages to delete").setRequired(true));
		this.options = options;
	}
	
	public void execute(SlashCommandEvent e) {
		int num = (int)e.optLong("num");
		Member member = e.getMember();
		MessageChannel channel = e.getChannel();
		
		if(e.getGuild().equals(null)) {
			clearMessages(num, channel, e);
		}
		if(!member.hasPermission(Permission.MESSAGE_MANAGE)) return;
		
		clearMessages(num, channel, e);
	}
	
	public void clearMessages(int num, MessageChannel channel, SlashCommandEvent ev) {
		MessageHistory history = new MessageHistory(channel);
		List<Message> msgs;
		OffsetDateTime time = OffsetDateTime.now();
		ArrayList<Message> toDelete = new ArrayList<>();

		if(num > 100 || num <= 0) {
			commandError(ev);
			return;
		}
		
		msgs = history.retrievePast(num).complete();
		
		for(int i = 0; i < msgs.size(); i++) {
			if(msgs.isEmpty()) {
				return;
			}else if(msgs.get(i).getTimeCreated().isBefore(time.minusWeeks(2))) {
				toDelete.add(msgs.get(i));
			}
		}
		
		for(int i = 0; i < toDelete.size(); i++) {
			msgs.remove(toDelete.get(i));
		}
		channel.purgeMessages(msgs);
		ev.reply("Cleared "+msgs.size()+" messages!").setEphemeral(true).queue(hook -> hook.deleteOriginal().queueAfter(5, TimeUnit.SECONDS));
	}
	
	private void commandError(SlashCommandEvent e) {
		EmbedBuilder b = new EmbedBuilder();
		String aliases = "";
		
		for(int i = 0; i < this.aliases.length; i++) aliases += ""+this.aliases[i]+", ";
		aliases = aliases.substring(0, aliases.length()-2);
		
		b.setTitle("Command Execution Error");
		b.setColor(Color.RED);
		b.setDescription("There was an error when running this command");
		b.addField("Possible Reasons", "•\t***Argument entered is not a number or no number was entered***\n •\t***The number entered is outside the range of deleteable messages***", false);
		b.addField("Example Usage", "/"+this.name+" [# of messages] (1-100)", true);
		e.replyEmbeds(b.build()).setEphemeral(true).queue();
	}
}
