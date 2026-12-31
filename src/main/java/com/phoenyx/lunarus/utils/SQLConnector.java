package com.phoenyx.lunarus.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Optional;
import java.util.Properties;

public class SQLConnector {
	private final String address = "localhost";
	private final String port = Optional.ofNullable(System.getenv("SQL_PORT")).orElse("5432");
	private final String database = System.getenv("SQL_DATABASE");
	private final String user = Optional.ofNullable(System.getenv("SQL_USER")).orElse("lunarus");
	private final String password = System.getenv("SQL_USER_PASSWORD");
	
	public Connection getConnection() throws Exception{
		try {			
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
