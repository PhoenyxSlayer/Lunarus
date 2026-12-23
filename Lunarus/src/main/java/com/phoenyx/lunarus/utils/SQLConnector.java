package com.phoenyx.lunarus.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

import org.json.JSONObject;

import com.phoenyx.lunarus.Lunarus;

public class SQLConnector {
	private JSONObject config = Lunarus.config;
	
	public Connection getConnection() throws Exception{
		try {
			String address = config.getJSONObject("SQL").getString("address");
			String database = config.getJSONObject("SQL").getString("database");
			String port = config.getJSONObject("SQL").getString("port");
			String user = config.getJSONObject("SQL").getString("username");
			String password = config.getJSONObject("SQL").getString("password");
			
			String driver = "org.postgresql.Driver";
			String url = "jdbc:postgresql://" + address + ":" + port + "/" + database +"?user=" + user;
			Class.forName(driver);
			
			Properties props = new Properties();
			props.setProperty("password", password);
			
			Connection con = DriverManager.getConnection(url, props);
			//System.out.println("Connected to Database");
			return con;
		}catch(Exception e) {
			System.out.println(e);
			e.printStackTrace();
		}
		return null;
	}
}
