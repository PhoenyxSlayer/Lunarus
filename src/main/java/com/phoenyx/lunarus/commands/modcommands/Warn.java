package com.phoenyx.lunarus.commands.modcommands;

import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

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

public class Warn extends SlashCommand{
	public Warn() {
		this.name = "warn";
		this.help = "Warn a user that has committed a rule violation.";
		this.contexts = new InteractionContextType[] {InteractionContextType.GUILD};
		ArrayList<OptionData> options = new ArrayList<OptionData>();
		options.add(new OptionData(OptionType.USER, "user", "The user you want to give a warning").setRequired(true));
		options.add(new OptionData(OptionType.STRING, "reason", "The reason for the warning").setRequired(true));
		this.options = options;
	}
	
	private static SQLConnector main = new SQLConnector();
	JSONObject config = Lunarus.config;
	private int warns = 0;
	
	public void execute(SlashCommandEvent e) {
		Member member = e.optMember("user");
		MessageChannel channel = e.getChannel();
		String reason = e.optString("reason");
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
		
		if(member.hasPermission(Permission.MANAGE_ROLES)) {
			channel.sendMessage("You do not have the permissions to warn this user!").queue();
			return;
		}
		
		addWarns(member, guild);
		warnEmbed(user, member, reason, channel, guild, e);
	}
	
	private void addWarns(Member member, Guild guild) {
		PreparedStatement sql;
		Role warning1 = guild.getRoleById("852365834731126814"), warning2 = guild.getRoleById("852366113576583208"), warning3 = guild.getRoleById("852366186162159616");
		
		try {
			Connection con = main.getConnection();
			PreparedStatement s = con.prepareStatement("SELECT * FROM punishments Where user_id = '"+member.getId()+"' AND guild_id = '"+guild.getId()+"'");
			ResultSet r = s.executeQuery();
			
			if(!r.next()) {
				warns = 0;
				guild.addRoleToMember(member, warning1).queue();
				sql = con.prepareStatement("INSERT INTO punishments (user, user_id, guild, guild_id, warnings, kicks) VALUES ('"+member.getEffectiveName()+"', '"+member.getId()+"', '"+guild.getName()+"', '"+guild.getId()+"', "+1+", "+0+")");
				sql.executeUpdate();
			}else {
				warns = r.getInt("warnings");
				if(warns == 1) {
					guild.addRoleToMember(member, warning2).queue();
				}else {
					guild.addRoleToMember(member, warning3).queue();
				}
				sql = con.prepareStatement("UPDATE punishments SET warnings = "+(warns+1)+" where user_id = '"+member.getId()+"' AND guild_id = '"+guild.getId()+"'");
				sql.executeUpdate();
			}
			r.close();
			con.close();
		}catch(Exception err) {
			err.printStackTrace();
		}
	}
	
	private void warnEmbed(Member user, Member member, String reason, MessageChannel channel, Guild guild, SlashCommandEvent e) {
		EmbedBuilder b = new EmbedBuilder();
		String imageUrl = member.getUser().getAvatarUrl();
		warns++;
		
		b.setTitle("Warnings");
		b.setAuthor(member.getEffectiveName(), imageUrl, imageUrl);
		b.setColor(Color.decode("#FFFF00"));
		b.setDescription(""+member.getEffectiveName()+" ("+member.getAsMention()+") has been warned");
		b.addField("Warned by", user.getEffectiveName(), true);
		b.addField("Reason", reason, true);
		b.addField("Warning #", ""+warns+"", false);
		e.reply("User " +member+ " has been warned").setEphemeral(true).queue();
		guild.getTextChannelById(config.getJSONObject("channels").getString("logs")).sendMessageEmbeds(b.build()).queue();
		channel.sendMessageEmbeds(b.build()).queue();
		
	}
	
	private void commandError(Member author, MessageChannel channel) {
		EmbedBuilder b = new EmbedBuilder();
		
		b.setTitle("Command Execution Error");
		b.setAuthor(author.getEffectiveName(), author.getUser().getAvatarUrl(), author.getUser().getAvatarUrl());
		b.setColor(Color.RED);
		b.setDescription("There was an error when running this command");
		b.addField("Possible Reasons", "•\t***The user you were trying to warn does not exist in this server***\n •\t***There was no user mentioned***\n •\t***A reason for this warning was not specified***", false);
		b.addField("Proper Usage", "`/warn [user] [reason]`", false);
		channel.sendMessageEmbeds(b.build()).queue();
	}
}
