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
	
	public void onGuildJoin(GuildJoinEvent e) {
		Guild guild = e.getGuild();
		List<TextChannel> welcomeChannel = guild.getTextChannelsByName("welcome", false);
		List<TextChannel> rulesChannel = guild.getTextChannelsByName("rules", false);
		List<TextChannel> rolesChannel = guild.getTextChannelsByName("roles", false);
		List<TextChannel> logsChannel = guild.getTextChannelsByName("logs", false);
		
		EnumSet<Permission> hidden = EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND);
		EnumSet<Permission> allowed = EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND, Permission.MESSAGE_HISTORY);
		
		String guildName = e.getGuild().getName();
		String guildID = e.getGuild().getId();
		
		guild.createTextChannel("lunarus-setup").addPermissionOverride(guild.getPublicRole(), null, hidden).addMemberPermissionOverride(guild.getSelfMember().getIdLong(), allowed, null).queue(channel -> channel.sendMessage("Hi, thank you for adding me to your server! please use the ``/setup`` command to setup the essential channels for logging events before using moderation commands or inviting new people. The essential channels include the:\n``welcome channel``\n``rules channel``\n``roles channel``\n``logs channel``").queue());
	}
}
