package com.matin.api_spring_tomcat.config;

import java.io.File;
import java.math.BigDecimal;
import java.sql.Array;
import java.sql.Blob;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLWarning;
import java.sql.Statement;
import java.sql.Timestamp;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.microsoft.sqlserver.jdbc.SQLServerCallableStatement;
import com.microsoft.sqlserver.jdbc.SQLServerDataTable;
import com.microsoft.sqlserver.jdbc.SQLServerPreparedStatement;

public class Koneksi {
	Connection con = null;
	private ResultSet rs = null;

	CallableStatement callSt = null;
	PreparedStatement preSt = null;
	private QueryCode queryCode;
	private int totalUpdate = 0;
	private Context context;
	DataSource datasource = null;
	String dsName;

	public Koneksi(String dataSourceName) {
		try {
			dsName = dataSourceName;
//			Context env = (Context) new InitialContext().lookup("java:comp/env");
//			String serverEnvironment = "";
//			if (env != null) {
//				serverEnvironment = (String) env.lookup("serverEnvironment");
//			}
//
//			if (serverEnvironment != null && serverEnvironment.equals("SOA")) {
//				context = (Context) new InitialContext();
//			} else {
				context = (Context) new InitialContext().lookup("java:comp/env");
//			}
			datasource = (DataSource) context.lookup(dataSourceName);
		} catch (NamingException e) {
			e.printStackTrace();
		}
	}

	public Koneksi(String jdbcName, String path) {
		try {
			File fXmlFile = new File(path);
			DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
			Document doc = dBuilder.parse(fXmlFile);

			doc.getDocumentElement().normalize();

			// System.out.println("Root element :" +
			// doc.getDocumentElement().getNodeName());

			NodeList nList = doc.getElementsByTagName("Resource");

			// System.out.println("----------------------------");

			ContextElement conEl = null;

			for (int temp = 0; temp < nList.getLength(); temp++) {

				Node nNode = nList.item(temp);

				// System.out.println("\nCurrent Element :" + nNode.getNodeName());

				if (nNode.getNodeType() == Node.ELEMENT_NODE) {

					Element eElement = (Element) nNode;
					String name = eElement.getAttribute("name");
					if (name != null && name.equals(jdbcName)) {
						conEl = new ContextElement();
						conEl.setUsername(eElement.getAttribute("username"));
						conEl.setPassword(eElement.getAttribute("password"));
						conEl.setUrl(eElement.getAttribute("url"));
						conEl.setDriverClassName(eElement.getAttribute("driverClassName"));
						break;
					}
				}
			}
			if (conEl != null) {
				Class.forName(conEl.getDriverClassName());
				con = DriverManager.getConnection(conEl.getUrl(), conEl.getUsername(), conEl.getPassword());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void setAutoCommit(boolean auto) throws GlobalException {
		try {
			con.setAutoCommit(auto);
		} catch (SQLException e) {
			throw new GlobalException(500, e);
		}
	}

	public void commit() throws GlobalException {
		try {
			con.commit();
		} catch (SQLException e) {
			throw new GlobalException(500, e);
		}
	}

	public void rollback() throws GlobalException {
		try {
			con.rollback();
		} catch (Exception e) {
//			throw new YazidException(500, e);
		}
	}

	public void setConnection(Connection con) {
		this.con = con;
	}

	public void buatKoneksi() throws GlobalException {
		try {
			if (con == null)
				con = datasource.getConnection();
		} catch (SQLException e) {
			throw new GlobalException(500, "Transaksi belum dapat diproses, Silahkan coba beberapa saat lagi.", e);
		}
	}

	public boolean runQuery() throws GlobalException {
		try {
			// System.out.println("runQuery : " +
			// ((queryCode!=null)?queryCode:""));
			if (queryCode.equals(QueryCode.CALL_SELECT)) {
				try {
					rs = callSt.executeQuery();
				} catch (SQLException e) {
					SQLWarning warn = callSt.getWarnings();
					if (warn != null)
						throw new GlobalException(428, warn.getMessage());
					else if (e.getErrorCode() == 50000) {
						throw new GlobalException(428, e.getMessage());
					} else {
						String msg = e.getMessage();
						throw new GlobalException(500, msg);
					}
				}
				// callSt.execute();
				// rs = callSt.getResultSet();
				if (rs != null)
					return true;
			} else if (queryCode.equals(QueryCode.CALL_UPDATE)) {
				try {
					totalUpdate = callSt.executeUpdate();
					if (totalUpdate < 0) {
						String warning = "";
						if (callSt != null && callSt.getWarnings() != null) {
							warning = callSt.getWarnings().getMessage();
							try {
								warning = warning.substring(0, warning.indexOf("row")).trim();
								totalUpdate = Integer.parseInt(warning);
							} catch (Exception e) {

							}
						}
					}
				} catch (SQLException e) {
					SQLWarning warn = callSt.getWarnings();
					if (warn != null)
						throw new GlobalException(428, warn.getMessage());
					else if (e.getErrorCode() == 50000) {
						throw new GlobalException(428, e.getMessage());
					} else {
						String msg = e.getMessage();
						throw new GlobalException(500, msg);
					}

					// throw new YazidException(428, e.getMessage());
				}
				return (totalUpdate >= 1 ? true : false);
			} else if (queryCode.equals(QueryCode.PRE_SELECT)) {
				rs = preSt.executeQuery();
				if (rs != null)
					return true;
			} else if (queryCode.equals(QueryCode.PRE_UPDATE) || queryCode.equals(QueryCode.PRE_UPDATE_GENKEY)) {
				try {
					totalUpdate = preSt.executeUpdate();
				} catch (SQLException e) {
					SQLWarning warn = preSt.getWarnings();
					if (warn != null)
						throw new GlobalException(428, warn.getMessage());
					else if (e.getErrorCode() == 50000) {
						throw new GlobalException(428, e.getMessage());
					} else {
						String msg = e.getMessage();
						throw new GlobalException(500, msg);
					}
				}
				return (totalUpdate >= 1 ? true : false);
			}

		} catch (Exception e) {
			totalUpdate = -1;
			throw new GlobalException(500, e.getMessage(), e);
		}
		return false;
	}

	public void initQuery(String query, QueryCode queryCode) throws GlobalException {
		this.queryCode = queryCode;
		try {
			if (con == null)
				buatKoneksi();

			if (queryCode.equals(QueryCode.CALL_UPDATE)) {
				callSt = con.prepareCall(query);
			} else if (queryCode.equals(QueryCode.CALL_SELECT)) {
				callSt = con.prepareCall(query, ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY);
			} else if (queryCode.equals(QueryCode.PRE_UPDATE)) {
				preSt = con.prepareStatement(query);
			} else if (queryCode.equals(QueryCode.PRE_UPDATE_GENKEY)) {
				preSt = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
			} else if (queryCode.equals(QueryCode.PRE_SELECT)) {
				// preSt = con.prepareStatement(query,
				// ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY);
				preSt = con.prepareStatement(query);
			}

			// System.out.println("initQuery : " + query + " | " + queryCode +"
			// | preSt : " + preSt + " | callSt : " + callSt);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public void close() {
		// System.out.println("close con");
		try {
			if (rs != null) {
				if (!rs.isClosed())
					rs.close();
				rs = null;
			}
			if (preSt != null) {
				// if (!preSt.isClosed())
				preSt.close();
				preSt = null;
			}
			if (callSt != null) {

				if (!callSt.isClosed())
					callSt.close();
				callSt = null;
			}
			if (con != null) {
				if (!con.isClosed())
					con.close();
				con = null;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public String getString(String key) throws GlobalException {
		try {
			return rs.getString(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public byte[] getBytes(String key) throws GlobalException {
		try {
			return rs.getBytes(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public byte[] getBytes(int key) throws GlobalException {
		try {
			return rs.getBytes(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public int getRow() throws GlobalException {
		try {
			return rs.getRow();
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public double getDouble(String key) throws GlobalException {
		try {
			return rs.getDouble(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public double getDouble(int key) throws GlobalException {
		try {
			return rs.getDouble(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public float getFloat(String key) throws GlobalException {
		try {
			return rs.getFloat(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public float getFloat(int key) throws GlobalException {
		try {
			return rs.getFloat(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public String getString(int key) throws GlobalException {
		try {
			return rs.getString(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public String getStringOutput(int key) throws GlobalException {
		try {
			return callSt.getString(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public String getStringOutput(String key) throws GlobalException {
		try {
			return callSt.getString(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public boolean getBooleanOutput(int key) throws GlobalException {
		try {
			return callSt.getBoolean(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public int getIntOutput(int key) throws GlobalException {
		try {
			return callSt.getInt(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public int getInt(String key) throws GlobalException {
		try {
			return rs.getInt(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public Short getShort(String key) throws GlobalException {
		try {
			return rs.getShort(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public BigDecimal getBigDecimal(String key) throws GlobalException {
		try {
			return rs.getBigDecimal(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public int getInt(int key) throws GlobalException {
		try {
			return rs.getInt(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public long getLong(String key) throws GlobalException {
		try {
			return rs.getLong(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public long getLong(int key) throws GlobalException {
		try {
			return rs.getLong(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public Date getDate(String key) throws GlobalException {
		try {
			return rs.getDate(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public Date getDate(int key) throws GlobalException {
		try {
			return rs.getDate(key);
		} catch (SQLException e) {
			if (e.getMessage().contains("The conversion")) {
				return null;
			} else {
				throw new GlobalException(500, e);
			}
		}
	}

	public Timestamp getTimestamp(String key) throws GlobalException {
		try {
			Timestamp time = rs.getTimestamp(key);
//			if (time != null)
//				return new Date(rs.getTimestamp(key).getTime());
			return time;
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public Timestamp getTimestamp(int key) throws GlobalException {
		try {
			Timestamp time = rs.getTimestamp(key);
//			if (time != null)
//				return new Date(rs.getTimestamp(key).getTime());
			return time;
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public boolean getBoolean(String key) throws GlobalException {
		try {
			return rs.getBoolean(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public boolean getBoolean(int key) throws GlobalException {
		try {
			return rs.getBoolean(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public Blob getBlob(String key) throws GlobalException {
		try {
			return rs.getBlob(key);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public boolean nextResult() throws GlobalException {
		try {
			if (rs != null)
				return rs.next();
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
		return false;
	}

	public void setString(int parameterIndex, String st) throws GlobalException {
		// System.out.println("setString : ["+parameterIndex+"] : " + st);
		try {
			if (queryCode.equals(QueryCode.PRE_SELECT) || queryCode.equals(QueryCode.PRE_UPDATE)
					|| queryCode.equals(QueryCode.PRE_UPDATE_GENKEY))
				preSt.setString(parameterIndex, st);
			else
				callSt.setString(parameterIndex, st);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public void setStructured(int parameterIndex, String typeName, SQLServerDataTable sourceDataTable) throws GlobalException {
		// System.out.println("setString : ["+parameterIndex+"] : " + st);
		try {
			if (queryCode.equals(QueryCode.PRE_SELECT) || queryCode.equals(QueryCode.PRE_UPDATE)
					|| queryCode.equals(QueryCode.PRE_UPDATE_GENKEY))
				((SQLServerPreparedStatement)preSt.unwrap(com.microsoft.sqlserver.jdbc.SQLServerCallableStatement.class)).setStructured(parameterIndex, typeName, sourceDataTable);
			else
				((SQLServerCallableStatement)callSt.unwrap(com.microsoft.sqlserver.jdbc.SQLServerCallableStatement.class)).setStructured(parameterIndex, typeName, sourceDataTable);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public Array createArrayOf(String typeName, Object[] elements) throws GlobalException {
		// System.out.println("setString : ["+parameterIndex+"] : " + st);
		try {
			if (queryCode.equals(QueryCode.PRE_SELECT) || queryCode.equals(QueryCode.PRE_UPDATE)
					|| queryCode.equals(QueryCode.PRE_UPDATE_GENKEY))
				return con.createArrayOf(typeName, elements);
			else
				return con.createArrayOf(typeName, elements);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public void setArray(int parameterIndex, Array st) throws GlobalException {
		// System.out.println("setString : ["+parameterIndex+"] : " + st);
		try {
			if (queryCode.equals(QueryCode.PRE_SELECT) || queryCode.equals(QueryCode.PRE_UPDATE)
					|| queryCode.equals(QueryCode.PRE_UPDATE_GENKEY))
				preSt.setArray(parameterIndex, st);
			else
				callSt.setArray(parameterIndex, st);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public void setNull(int parameterIndex, int sqlType) throws GlobalException {
		try {
			if (queryCode.equals(QueryCode.PRE_SELECT) || queryCode.equals(QueryCode.PRE_UPDATE)
					|| queryCode.equals(QueryCode.PRE_UPDATE_GENKEY))
				preSt.setNull(parameterIndex, sqlType);
			else
				callSt.setNull(parameterIndex, sqlType);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public void setDate(int parameterIndex, Date date) throws GlobalException {
		try {
			if (queryCode.equals(QueryCode.PRE_SELECT) || queryCode.equals(QueryCode.PRE_UPDATE)
					|| queryCode.equals(QueryCode.PRE_UPDATE_GENKEY))
				preSt.setDate(parameterIndex, date);
			else
				callSt.setDate(parameterIndex, date);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public void setTimestamp(int parameterIndex, Timestamp date) throws GlobalException {
		try {
			if (queryCode.equals(QueryCode.PRE_SELECT) || queryCode.equals(QueryCode.PRE_UPDATE)
					|| queryCode.equals(QueryCode.PRE_UPDATE_GENKEY))
				preSt.setTimestamp(parameterIndex, date);
			else
				callSt.setTimestamp(parameterIndex, date);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public void setDouble(int parameterIndex, double date) throws GlobalException {
		try {
			if (queryCode.equals(QueryCode.PRE_SELECT) || queryCode.equals(QueryCode.PRE_UPDATE)
					|| queryCode.equals(QueryCode.PRE_UPDATE_GENKEY))
				preSt.setDouble(parameterIndex, date);
			else
				callSt.setDouble(parameterIndex, date);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public void setFloat(int parameterIndex, float param) throws GlobalException {
		try {
			if (queryCode.equals(QueryCode.PRE_SELECT) || queryCode.equals(QueryCode.PRE_UPDATE)
					|| queryCode.equals(QueryCode.PRE_UPDATE_GENKEY))
				preSt.setFloat(parameterIndex, param);
			else
				callSt.setFloat(parameterIndex, param);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public void registerOutParameter(int parameterIndex, int sqlType) throws GlobalException {
		try {
			if (queryCode.equals(QueryCode.CALL_SELECT) || queryCode.equals(QueryCode.CALL_UPDATE))
				callSt.registerOutParameter(parameterIndex, sqlType);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public void registerOutParameter(String parameterName, int sqlType) throws GlobalException {
		try {
			if (queryCode.equals(QueryCode.CALL_SELECT) || queryCode.equals(QueryCode.CALL_UPDATE))
				callSt.registerOutParameter(parameterName, sqlType);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public void setInt(int parameterIndex, int st) throws GlobalException {
		try {
			// System.out.println("setInt ["+parameterIndex+"] : " + st +
			// "queryCode : " + queryCode + "| preSt : " + preSt + " | callSt :
			// " + callSt);
			if (queryCode.equals(QueryCode.PRE_SELECT) || queryCode.equals(QueryCode.PRE_UPDATE)
					|| queryCode.equals(QueryCode.PRE_UPDATE_GENKEY))
				preSt.setInt(parameterIndex, st);
			else
				callSt.setInt(parameterIndex, st);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public void setBigDecimal(int parameterIndex, BigDecimal st) throws GlobalException {
		try {
			// System.out.println("setInt ["+parameterIndex+"] : " + st +
			// "queryCode : " + queryCode + "| preSt : " + preSt + " | callSt :
			// " + callSt);
			if (queryCode.equals(QueryCode.PRE_SELECT) || queryCode.equals(QueryCode.PRE_UPDATE)
					|| queryCode.equals(QueryCode.PRE_UPDATE_GENKEY))
				preSt.setBigDecimal(parameterIndex, st);
			else
				callSt.setBigDecimal(parameterIndex, st);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public void setShort(int parameterIndex, short st) throws GlobalException {
		try {
			// System.out.println("setInt ["+parameterIndex+"] : " + st +
			// "queryCode : " + queryCode + "| preSt : " + preSt + " | callSt :
			// " + callSt);
			if (queryCode.equals(QueryCode.PRE_SELECT) || queryCode.equals(QueryCode.PRE_UPDATE)
					|| queryCode.equals(QueryCode.PRE_UPDATE_GENKEY))
				preSt.setShort(parameterIndex, st);
			else
				callSt.setShort(parameterIndex, st);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public void setBoolean(int parameterIndex, boolean st) throws GlobalException {
		try {
			if (queryCode.equals(QueryCode.PRE_SELECT) || queryCode.equals(QueryCode.PRE_UPDATE)
					|| queryCode.equals(QueryCode.PRE_UPDATE_GENKEY))
				preSt.setBoolean(parameterIndex, st);
			else
				callSt.setBoolean(parameterIndex, st);
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public void getGeneratedKeys() throws GlobalException {
		try {
			rs = preSt.getGeneratedKeys();
		} catch (Exception e) {
			throw new GlobalException(500, e);
		}
	}

	public CallableStatement getCallSt() {
		return callSt;
	}

	public PreparedStatement getPreSt() {
		return preSt;
	}

	public static enum QueryCode {
		PRE_SELECT, PRE_UPDATE, PRE_UPDATE_GENKEY, CALL_SELECT, CALL_UPDATE;
	}

	public Connection getConnection() {
		return con;
	}

	public int getTotalUpdate() {
		return totalUpdate;
	}

	public void setTotalUpdate(int totalUpdate) {
		this.totalUpdate = totalUpdate;
	}

}
