package com.phoenyx.lunarus.events;

import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.EnumSet;

import org.json.JSONObject;

import com.phoenyx.lunarus.Lunarus;
import com.phoenyx.lunarus.utils.SQLConnector;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public class JoinEvent extends ListenerAdapter{
	private JSONObject config = Lunarus.config;
	private SQLConnector main = new SQLConnector();
	private String welcomeChannel = "", rulesChannel = "", rolesChannel = "";
	
	@Override
	public void onGuildMemberJoin(GuildMemberJoinEvent e) {
		String member = e.getMember().getEffectiveName(), avatar = e.getUser().getAvatarUrl();
		String imageUrl = "https://cdn.discordapp.com/emojis/472492256973160463.png?v=1";
		String server = e.getGuild().getName();
		int memberCount = e.getGuild().getMemberCount();
		EmbedBuilder b = new EmbedBuilder();
		Member m = e.getMember();
		Role role = e.getGuild().getRoleById("848442271128092702");
		
		setChannels(e);
		
		b.setTitle("Welcome to "+server+"");
		b.setAuthor(member, imageUrl, imageUrl);
		b.setThumbnail(avatar);
		b.setColor(Color.decode(config.getString("embed")));
		b.setDescription("Make yourself at home! I hope you'll enjoy your stay and behave!");
		b.addField("Who Joined? ", e.getUser().getAsMention(), true);
		b.addField("Member #", ""+memberCount+"", true);
		b.addField("What to do now?", "**1.** Read the <#"+rulesChannel+">\n**2.** Pick your roles in the <#"+rolesChannel+"> (optional)\n**3.** Make friends, have fun, be nice!", false);
		e.getGuild().getTextChannelById(welcomeChannel).sendMessageEmbeds(b.build()).queue();
		
		if(role == null) return;
		e.getGuild().addRoleToMember(m, role).queue();
	}
	
	private void setChannels(GuildMemberJoinEvent e) {
		welcomeChannel = "";
		rulesChannel = "";
		rolesChannel = "";
		
		try {
			Connection con = main.getConnection();
			PreparedStatement s = con.prepareStatement("SELECT purpose, channel_id FROM channels WHERE guild_id = ? AND purpose IN ('welcome', 'rules', 'roles')");
			s.setString(1, e.getGuild().getId());
			ResultSet r = s.executeQuery();
			
			while(r.next()) {
				String configType = r.getString("purpose");
				String id = r.getString("channel_id");
				
				switch(configType) {
					case "welcome":
						welcomeChannel = id;
						break;
					case "rules":
						rulesChannel = id;
						break;
					case "roles":
						rolesChannel = id;
						break;
				}
			}
			
			if(welcomeChannel.isEmpty()) {
				if(e.getGuild().getTextChannelsByName("lunarus-setup", false).size() == 0) {
					
					EnumSet<Permission> hidden = EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND);
					EnumSet<Permission> allowed = EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND, Permission.MESSAGE_HISTORY);
					
					e.getGuild().createTextChannel("lunarus-setup").addPermissionOverride(e.getGuild().getPublicRole(), null, hidden).addMemberPermissionOverride(e.getGuild().getSelfMember().getIdLong(), allowed, null).complete();
				}
				e.getGuild().getTextChannelsByName("lunarus-setup", false).get(0).sendMessage("Unable to welcome new member due to setup not being completed");
			}
			r.close();
			con.close();
		}catch(Exception err) {
			err.printStackTrace();
		}
	}
}
