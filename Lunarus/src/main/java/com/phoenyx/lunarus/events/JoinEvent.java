package com.phoenyx.lunarus.events;

import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.json.JSONObject;

import com.phoenyx.lunarus.Lunarus;
import com.phoenyx.lunarus.utils.SQLConnector;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

public class JoinEvent extends ListenerAdapter{
	private JSONObject config = Lunarus.config;
	private SQLConnector main = new SQLConnector();
	
	@Override
	public void onGuildMemberJoin(GuildMemberJoinEvent e) {
		String member = e.getMember().getEffectiveName(), avatar = e.getUser().getAvatarUrl();
		String imageUrl = "https://cdn.discordapp.com/emojis/472492256973160463.png?v=1";
		String server = e.getGuild().getName();
		int memberCount = e.getGuild().getMemberCount();
		EmbedBuilder b = new EmbedBuilder();
		Member m = e.getMember();
		Role role = e.getGuild().getRoleById("848442271128092702");
		
		try {
			Connection con = main.getConnection();
			PreparedStatement s = con.prepareStatement("SELECT * FROM channels WHERE guildid = '"+e.getGuild().getId()+"'");
			ResultSet r = s.executeQuery();
			
			if(!r.next()) {
				
				b.setTitle("Welcome to "+server+"");
				b.setAuthor(member, imageUrl, imageUrl);
				b.setThumbnail(avatar);
				b.setColor(Color.decode(config.getString("embed")));
				b.setDescription("Make yourself at home! I hope you'll enjoy your stay and behave!");
				b.addField("Who Joined? ", e.getUser().getAsMention(), true);
				b.addField("Member #", ""+memberCount+"", true);
				b.addField("What to do now?", "**1.** Read the <#"+e.getGuild().getTextChannelsByName("rules", false).get(0).getId()+">\n**2.** Pick your roles in the <#"+e.getGuild().getTextChannelsByName("roles", false).get(0).getId()+"> (optional)\n**3.** Make friends, have fun, be nice!", false);
				e.getGuild().getTextChannelsByName("welcome", false).get(0).sendMessageEmbeds(b.build()).queue();
				
				if(role == null) return;
				e.getGuild().addRoleToMember(m, role).queue();
			}else {				
				b.setTitle("Welcome to "+server+"");
				b.setAuthor(member, imageUrl, imageUrl);
				b.setThumbnail(avatar);
				b.setColor(Color.decode(config.getString("embed")));
				b.setDescription("Make yourself at home! I hope you'll enjoy your stay and behave!");
				b.addField("Who Joined? ", e.getUser().getAsMention(), true);
				b.addField("Member #", ""+memberCount+"", true);
				b.addField("What to do now?", "**1.** Read the <#"+e.getGuild().getTextChannelsByName("rules", false).get(0).getId()+">\n**2.** Pick your roles in the <#"+e.getGuild().getTextChannelsByName("roles", false).get(0).getId()+"> (optional)\n**3.** Make friends, have fun, be nice!", false);
				e.getGuild().getTextChannelsByName("welcome", false).get(0).sendMessageEmbeds(b.build()).queue();
				
				if(role == null) return;
				e.getGuild().addRoleToMember(m, role).queue();
			}
		}catch(Exception err) {
			err.printStackTrace();
		}
	}
}
