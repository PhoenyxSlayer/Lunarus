package com.phoenyx.lunarus.commands.modcommands;

import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Collections;

import org.json.JSONObject;

import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;
import com.phoenyx.lunarus.Lunarus;
import com.phoenyx.lunarus.utils.SQLConnector;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;

public class RemoveWarn extends SlashCommand{
	public RemoveWarn() {
		this.name = "removewarn";
		this.help = "Remove a warning from a user.";
		this.contexts = new InteractionContextType[] {InteractionContextType.GUILD};
		this.options = Collections.singletonList(new OptionData(OptionType.USER, "user", "The user you want to remove a warning from").setRequired(true));
	}
	
	private JSONObject config = Lunarus.config;
	private static SQLConnector main = new SQLConnector();
	private int warns = 0;
	
	public void execute(SlashCommandEvent e) {
		MessageChannel channel = e.getTextChannel();
		Member member = e.optMember("user");
		Guild guild = e.getGuild();
		Member user = e.getMember(), errorAuthor = e.getGuild().getSelfMember();
		
		try {
			if(!guild.getMembers().contains(member)) {
				commandError(errorAuthor, channel);
				return;
			}
		}catch(Exception er) {
			commandError(errorAuthor, channel);
			return;
		}
		
		if(!user.hasPermission(Permission.MANAGE_ROLES)) {
			channel.sendMessage("You do not have permission to use this command").queue();
			return; 
		}
		
		removeWarns(member, guild);
		embed(user, member, channel, guild);
	}
	
	public void removeWarns(Member member, Guild guild) {
		String sql;
		Role warning1 = guild.getRoleById("852365834731126814"), warning2 = guild.getRoleById("852366113576583208"), warning3 = guild.getRoleById("852366186162159616");
		
		try {
			Connection con = main.getConnection();
			PreparedStatement s = con.prepareStatement("SELECT * FROM punishments Where user_id = '"+member.getId()+"' AND guild_id = '"+guild.getId()+"'");
			ResultSet r = s.executeQuery();
			if(!r.next()) {
				return;
			}else {
				warns = r.getInt("warnings");
				if(warns == 3) {
					guild.removeRoleFromMember(member, warning3).queue();
				}else if(warns == 2) {
					guild.removeRoleFromMember(member, warning2).queue();
				}else {
					guild.removeRoleFromMember(member, warning1).queue();
				}
			}
				sql = "UPDATE punishments SET warnings = "+(warns-1)+" where user_id = '"+member.getId()+"' AND guild_id = '"+guild.getId()+"'";
				s.executeUpdate(sql);
		}catch(Exception err) {
			err.printStackTrace();
		}
	}
	
	private void embed(Member user, Member member, MessageChannel channel, Guild guild) {
		EmbedBuilder b = new EmbedBuilder();
		String imageUrl = member.getUser().getAvatarUrl();
		warns--;
		
		b.setTitle("Warnings");
		b.setAuthor(member.getEffectiveName(), imageUrl, imageUrl);
		b.setColor(Color.decode("#FFFF00"));
		b.setDescription(""+member.getEffectiveName()+" ("+member.getAsMention()+") has been warned");
		b.addField("Warning removed by", user.getEffectiveName(), true);
		b.addField("Current warnings", ""+warns+"", true);
		guild.getTextChannelById(config.getJSONObject("channels").getString("logs")).sendMessageEmbeds(b.build()).queue();
		channel.sendMessageEmbeds(b.build()).queue();
	}
	
	private void commandError(Member author, MessageChannel channel) {
		EmbedBuilder b = new EmbedBuilder();
		
		b.setTitle("Command Execution Error");
		b.setAuthor(author.getEffectiveName(), author.getUser().getAvatarUrl(), author.getUser().getAvatarUrl());
		b.setColor(Color.RED);
		b.setDescription("There was an error when running this command");
		b.addField("Possible Reasons", "�\t***The user you were trying to remove a warn does not exist in this server***\n �\t***There was no user mentioned***", false);
		b.addField("Proper Usage", "`"+config.getString("prefix")+"removewarn [user] [reason]`", false);
		channel.sendMessageEmbeds(b.build()).queue();
	}
}
