package com.phoenyx.lunarus.commands.modcommands;

import java.util.ArrayList;

import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;
import com.phoenyx.lunarus.utils.SQLConnector;

import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;

public class Setup extends SlashCommand{
	public Setup() {
		this.name = "setup";
		this.help = "Setup Lunarus with the essential text channels";
		this.guildOnly = false;
		ArrayList<OptionData> options = new ArrayList<OptionData>();
		options.add(new OptionData(OptionType.CHANNEL, "welcome", "select the channel you wish to welcome new members in").setRequired(true));
		options.add(new OptionData(OptionType.CHANNEL, "rules", "select the channel you wish to direct new members to for the server rules").setRequired(true));
		options.add(new OptionData(OptionType.CHANNEL, "roles", "select the channel you wish to direct new members to for self assigned roles").setRequired(true));
	}
	
	private SQLConnector sql = new SQLConnector();
	
	protected void execute(SlashCommandEvent e) {
		
	}
}
