package com.phoenyx.lunarus.commands.modcommands;

import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import org.json.JSONObject;

import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;
import com.phoenyx.lunarus.Lunarus;
import com.phoenyx.lunarus.utils.SQLConnector;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;

public class Kick extends SlashCommand{
	public Kick() {
		this.name = "kick";
		this.help = "Kick a user from the server";
		this.contexts = new InteractionContextType[] {InteractionContextType.GUILD, InteractionContextType.BOT_DM, InteractionContextType.PRIVATE_CHANNEL};
		ArrayList<OptionData> options = new ArrayList<OptionData>();
		options.add(new OptionData(OptionType.USER, "user", "Select the user to kick").setRequired(true));
		options.add(new OptionData(OptionType.STRING, "reason", "provide the reason of temporary banishment").setRequired(true));
		this.options = options;
	}
	
	public static String reason = "";
	private static SQLConnector main = new SQLConnector();
	private JSONObject config = Lunarus.config;
	private String logsChannel = "", embedChannel = "";
	
	protected void execute(SlashCommandEvent e) {
		MessageChannel channel = e.getChannel();
		Member member = e.optMember("user");
		String avatar = e.getMember().getUser().getAvatarUrl();
		Member user = e.getMember(), errorAuthor = e.getGuild().getSelfMember();
		Guild guild = e.getGuild();
		
		reason = e.optString("reason");

		try {
			if(!guild.getMembers().contains(member)) {
				commandError(errorAuthor, e);
				return;
			}
		}catch(Exception er) {
			commandError(errorAuthor, e);
			return;
		}
		
		if(reason.equals(null)) {
			commandError(errorAuthor, e);
			return;
		}
		
		if(!e.getGuild().getSelfMember().canInteract(member)) {
			channel.sendMessage("I cannot kick members with a role higher than or equal to my own").queue();
		}else if(!user.hasPermission(Permission.KICK_MEMBERS)) {
			channel.sendMessage("You do not have the proper permissions to use this command!").queue();
		}else if(member.hasPermission(Permission.KICK_MEMBERS) || member.hasPermission(Permission.BAN_MEMBERS)){
			channel.sendMessage("I cannot kick this user!").queue();
		}else {
			setChannels(e);
			try {
				Connection con = main.getConnection();
				PreparedStatement s = con.prepareStatement("UPDATE punishments SET warnings = "+(0)+", kicks = "+(1)+" where userid = '"+member.getId()+"' AND guildid = '"+guild.getId()+"'");
				s.executeUpdate();
				con.close();
			}catch(Exception error) {
				error.printStackTrace();
				e.getGuild().getMemberById("720071761403838466").getUser().openPrivateChannel().flatMap(c -> c.sendMessage(error.toString())).queue();
			}
			embed(member, user, guild, avatar, reason, e);
			try {
				TimeUnit.MILLISECONDS.sleep(500);
			} catch (InterruptedException e1) {
				e1.printStackTrace();
			}
			member.kick().queue();
			reason = "";
		}
	}
	
	public static String getReason(String a) {
		a = reason;
		return a;
	}
	
	private void setChannels(SlashCommandEvent e) {
		logsChannel = "";
		embedChannel = "";
		
		try {
			Connection con = main.getConnection();
			PreparedStatement sql = con.prepareStatement("SELECT channel_config, channelid FROM channels WHERE guildid = ? AND channel_config IN ('logs channel','welcome channel')");
			sql.setString(1, e.getGuild().getId());
			
			ResultSet r = sql.executeQuery();
			
			while(r.next()) {
				String configType = r.getString("channel_config");
				String id = r.getString("channelid");
				
				if(configType.equals("logs channel")) {
					logsChannel = id;
				}else embedChannel = id;
			}
			
			if(logsChannel.isEmpty() && embedChannel.isEmpty()) e.reply("Member has been kicked, but I cannot send the embed to any channels because the server has not been configured. Please use /setup or use the dashboard (https://lunarus.phoenyx.top) to configure me to your server.").queue();
			r.close();
			con.close();
		}catch(Exception er) {
			er.printStackTrace();
			e.reply("Member has been kicked, but I cannot send embed to any channels due to an error with the Database server").queue();
		}
	}

	public void embed(Member member, Member user, Guild guild, String avatar, String reason, SlashCommandEvent e) {
		EmbedBuilder b = new EmbedBuilder();
		
		 b.setTitle("Follow the rules next time!");
		 b.setAuthor(member.getEffectiveName(), avatar, avatar);
		 b.setThumbnail(member.getUser().getAvatarUrl());
		 b.setColor(Color.decode(config.getString("embed")));
		 b.setDescription(""+member.getEffectiveName()+" has been kicked");
		 b.addField("Kicked By", user.getEffectiveName(), true);
		 b.addField("Reason", reason, true);
		 
		 if(embedChannel != null && !embedChannel.isBlank()) guild.getTextChannelById(embedChannel).sendMessageEmbeds(b.build()).queue();
		 
		 EmbedBuilder n = new EmbedBuilder();
		 n.setTitle("Kicked");
		 n.setAuthor(member.getEffectiveName(), avatar, avatar);
		 n.setColor(Color.decode(config.getString("embed")));
		 n.setDescription("You were kicked from "+guild.getName()+"");
		 n.addField("Kicked By", user.getEffectiveName(), true);
		 n.addField("Reason", reason, true);
		 guild.getMemberById(member.getId()).getUser().openPrivateChannel().flatMap(c -> c.sendMessageEmbeds(n.build())).queue();
		 if(!logsChannel.isEmpty() || !embedChannel.isEmpty()) e.reply("Member has been kicked.").queue();
		 if(logsChannel == null || logsChannel.isEmpty()) return;
		 guild.getTextChannelById(logsChannel).sendMessageEmbeds(b.build()).queue();
	}
	
	private void commandError(Member author, SlashCommandEvent e) {
		EmbedBuilder b = new EmbedBuilder();
		
		b.setTitle("Command Execution Error");
		b.setAuthor(author.getEffectiveName(), author.getUser().getAvatarUrl(), author.getUser().getAvatarUrl());
		b.setColor(Color.RED);
		b.setDescription("There was an error when running this command");
		b.addField("Possible Reasons", "•\t***The user you were trying to kick does not exist in this server***\n •\t***There was no user mentioned***\n •\t***A reason for kicking this user was not specified***", false);
		b.addField("Proper Usage", "`"+config.getString("prefix")+"kick [user] [reason]`", false);
		e.replyEmbeds(b.build()).queue();
	}
}
