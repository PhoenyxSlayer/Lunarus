package com.phoenyx.lunarus.events;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.EnumSet;
import java.util.List;

import com.phoenyx.lunarus.utils.SQLConnector;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.guild.GuildJoinEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public class GuildJoin extends ListenerAdapter{
	private SQLConnector main = new SQLConnector();
	
	public void onGuildJoin(GuildJoinEvent e) {
		Guild guild = e.getGuild();
		List<TextChannel> welcomeChannel = guild.getTextChannelsByName("welcome", false);
		List<TextChannel> rulesChannel = guild.getTextChannelsByName("rules", false);
		List<TextChannel> rolesChannel = guild.getTextChannelsByName("roles", false);
		List<TextChannel> logsChannel = guild.getTextChannelsByName("logs", false);
		
		EnumSet<Permission> permissions = EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND);
		
		String guildName = e.getGuild().getName();
		String guildID = e.getGuild().getId();
		
		guild.createTextChannel("lunarus-setup").addPermissionOverride(guild.getPublicRole(), null, permissions).complete();
		
		if(!welcomeChannel.isEmpty()) {
			String welcome = welcomeChannel.get(0).getName();
			String welcomeID = welcomeChannel.get(0).getId();
			
			try {
				Connection con = main.getConnection();
				PreparedStatement s = con.prepareStatement("INSERT INTO channels (guild, guildid, channel, channelid) VALUES ('"+guildName+"', '"+guildID+"', '"+welcome+"', '"+welcomeID+"')");
				s.executeUpdate();
			}catch(Exception err) {
				err.printStackTrace();
			}
		}else {
			guild.getTextChannelsByName("lunarus-setup", false).get(0).sendMessage("could not find a welcome channel, please set a welcome channel with the ``/setup command``").queue();
		}
		
		if(!rulesChannel.isEmpty()) {
			String rules = rulesChannel.get(0).getName();
			String rulesID = rulesChannel.get(0).getId();
			
			try {
				Connection con = main.getConnection();
				PreparedStatement s = con.prepareStatement("INSERT INTO channels (guild, guildid, channel, channelid) VALUES ('"+guildName+"', '"+guildID+"', '"+rules+"', '"+rulesID+"')");
				s.executeUpdate();
			}catch(Exception err) {
				err.printStackTrace();
			}
		}else {
			guild.getTextChannelsByName("lunarus-setup", false).get(0).sendMessage("could not find a rules channel, please set a rules channel with the ``/setup command``").queue();
		}
		
		if(!rolesChannel.isEmpty()) {
			String roles = rolesChannel.get(0).getName();
			String rolesID = rolesChannel.get(0).getId();
			
			try {
				Connection con = main.getConnection();
				PreparedStatement s = con.prepareStatement("INSERT INTO channels (guild, guildid, channel, channelid) VALUES ('"+guildName+"', '"+guildID+"', '"+roles+"', '"+rolesID+"')");
				s.executeUpdate();
			}catch(Exception err) {
				err.printStackTrace();
			}
		}else {
			guild.getTextChannelsByName("lunarus-setup", false).get(0).sendMessage("could not find a roles channel, please set a roles channel with the ``/setup command``").queue();
		}
		
		if(!logsChannel.isEmpty()) {
			String logs = logsChannel.get(0).getName();
			String logsID = logsChannel.get(0).getId();
			
			try {
				Connection con = main.getConnection();
				PreparedStatement s = con.prepareStatement("INSERT INTO channels (guild, guildid, channel, channelid) VALUES ('"+guildName+"', '"+guildID+"', '"+logs+"', '"+logsID+"')");
				s.executeUpdate();
			}catch(Exception err) {
				err.printStackTrace();
			}
		}else {
			guild.getTextChannelsByName("lunarus-setup", false).get(0).sendMessage("could not find a logs channel, please set a logs channel with the ``/setup command``").queue();
		}
		
		guild.getTextChannelsByName("lunarus-setup", false).get(0).sendMessage("Essential guild channels logged, if you would like to change them please use the ``/setup`` commsnd").queue();
	}
}
