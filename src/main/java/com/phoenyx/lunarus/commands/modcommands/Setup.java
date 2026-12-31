package com.phoenyx.lunarus.commands.modcommands;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;
import com.phoenyx.lunarus.utils.SQLConnector;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;

public class Setup extends SlashCommand{
	public Setup() {
		this.name = "setup";
		this.help = "Setup Lunarus with the essential text channels";
		this.contexts = new InteractionContextType[] {InteractionContextType.GUILD};
		ArrayList<OptionData> options = new ArrayList<OptionData>();
		options.add(new OptionData(OptionType.CHANNEL, "welcome", "select the channel you wish to welcome new members in").setRequired(true));
		options.add(new OptionData(OptionType.CHANNEL, "rules", "select the channel you wish to direct new members to for the server rules").setRequired(true));
		options.add(new OptionData(OptionType.CHANNEL, "roles", "select the channel you wish to direct new members to for self assigned roles").setRequired(true));
		options.add(new OptionData(OptionType.CHANNEL, "logs", "select the channel you wish to direct moderation log messages to").setRequired(true));
		this.options = options;
	}
	
	private SQLConnector main = new SQLConnector();
	
	protected void execute(SlashCommandEvent e) {
		Guild guild = e.getGuild();
		MessageChannel welcomeChannel = e.optMessageChannel("welcome"), rulesChannel = e.optMessageChannel("rules"), rolesChannel = e.optMessageChannel("roles"), logsChannel = e.optMessageChannel("logs");
		
		try{
			Connection con = main.getConnection();
			PreparedStatement sql = con.prepareStatement("SELECT * FROM channels WHERE guildid = ?");
			sql.setString(1, guild.getId());
			ResultSet r = sql.executeQuery();
			
			if(!r.next()) {
				sql = con.prepareStatement("INSERT INTO channels (channel_config, guild, guildid, channel, channelid) VALUES (?, ?, ?, ?, ?), (?, ?, ?, ?, ?), (?, ?, ?, ?, ?), (?, ?, ?, ?, ?)");
				//row 1
				sql.setString(1, "welcome channel");
				sql.setString(2, guild.getName());
				sql.setString(3, guild.getId());
				sql.setString(4, welcomeChannel.getName());
				sql.setString(5, welcomeChannel.getId());
				
				//row 2
				sql.setString(6, "rules channel");
				sql.setString(7, guild.getName());
				sql.setString(8, guild.getId());
				sql.setString(9, rulesChannel.getName());
				sql.setString(10, rulesChannel.getId());
				
				//row 3
				sql.setString(11, "roles channel");
				sql.setString(12, guild.getName());
				sql.setString(13, guild.getId());
				sql.setString(14, rolesChannel.getName());
				sql.setString(15, rolesChannel.getId());
				
				//row 4
				sql.setString(16, "logs channel");
				sql.setString(17, guild.getName());
				sql.setString(18, guild.getId());
				sql.setString(19, logsChannel.getName());
				sql.setString(20, logsChannel.getId());
				
				sql.executeUpdate();
				
				r.close();
				con.close();
			}else {
				return;
			}
		}catch(Exception err) {
			err.printStackTrace();
			e.reply("Server setup could not be completed due to a SQL error.").queue();
			return;
		}
		
		e.reply("Channels have been successfully configured").queue();
	}
}
