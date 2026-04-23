import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import javax.swing.JOptionPane;

public class DB {

	public static Connection DBConnection()
	{
		Connection conn = null;
		try
		{
			Class.forName("com.mysql.jdbc.Driver");

			conn = DriverManager.getConnection("jdbc:mysql://localhost/caddey","root", "");
			System.out.print("Database is connected !");

		}
		catch(Exception e)
		{
			JOptionPane.showMessageDialog(null, "Do not connect to DB - Error:"+e);

		}
		return conn;
	}

	public static void addProductToDB(String id,String detail,String comp,int quan)
	{
		Connection conn=DBConnection();
		try {
			Statement statement = conn.createStatement();
			statement.executeUpdate("INSERT INTO stock VALUES ('"+id+"','"+detail+"','"+comp+"',"+quan+");");
			JOptionPane.showMessageDialog(null, "Product added to database");
			conn.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			e.printStackTrace();
		}
	}

	public static void updateProductToDB(String id,String detail,String comp,int quan)
	{
		Connection conn=DBConnection();
		try {
			Statement statement = conn.createStatement();
			int status=statement.executeUpdate("UPDATE stock set Detail = '"+detail+"', Company = '"+comp+"', Quantity = "+quan+" WHERE ProductID = '"+id+"';");
			if(status==1)
				JOptionPane.showMessageDialog(null,  "Product updted");
			else
				JOptionPane.showMessageDialog(null,  "ProductID not found!");
			conn.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			e.printStackTrace();
		}
	}

	public static void deleteProductToDB(String id)
	{
		Connection conn=DBConnection();
		try {
			Statement statement = conn.createStatement();
			int status=statement.executeUpdate("DELETE from stock WHERE ProductID = '"+id+"';");
			if(status==1)
				JOptionPane.showMessageDialog(null,  "Product deleted");
			else
				JOptionPane.showMessageDialog(null,  "ProductID not found!");
			conn.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			e.printStackTrace();
		}
	}

	public static void searchProduct(String id)
	{
		Connection conn=DBConnection();
		try {
			Statement statement = conn.createStatement();
			ResultSet rs = statement.executeQuery("Select * from stock WHERE ProductID = '"+id+"';");
			if (!rs.next())
				JOptionPane.showMessageDialog(null,"No product found with this id!");
			else
				JOptionPane.showMessageDialog(null, "ProductID: "+id+"\nQuantity: "+rs.getString("Quantity"));
			conn.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			e.printStackTrace();
		}
	}

	public static void searchCashier(String email)
	{
		Connection conn=DBConnection();
		try {
			Statement statement = conn.createStatement();
			ResultSet rs = statement.executeQuery("Select * from users WHERE Email = '"+email+"';");
			if (!rs.next())
				JOptionPane.showMessageDialog(null,"No cashier found with this email!");
			else
				JOptionPane.showMessageDialog(null, "Email: "+email+"\nPassword: "+rs.getString("Password"));
			conn.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			e.printStackTrace();
		}
	}

	public static boolean varifyLogin(String email,String pass)
	{
		boolean login=false;
		Connection conn=DBConnection();
		try {
			Statement statement = conn.createStatement();
			ResultSet rs = statement.executeQuery("Select * from users WHERE Email = '"+email+"' and Password = '"+pass+"';");
			if (!rs.next())
				login=false;
			else
				login=true;
			conn.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			e.printStackTrace();
		}
		return login;
	}

	public static void addCashier(String user,String pass)
	{
		Connection conn=DBConnection();
		try {
			Statement statement = conn.createStatement();
			statement.executeUpdate("INSERT INTO users VALUES ('"+user+"','"+pass+"');");
			JOptionPane.showMessageDialog(null, "Cashier added to database");
			conn.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			e.printStackTrace();
		}
	}

	public static void deleteCashier(String user,String pass)
	{
		Connection conn=DBConnection();
		try {
			Statement statement = conn.createStatement();
			int status=statement.executeUpdate("DELETE from users WHERE Email = '"+user+"' AND Password = '"+pass+"';");
			if(status==1)
				JOptionPane.showMessageDialog(null,  "Cashier deleted");
			else
				JOptionPane.showMessageDialog(null,  "Cashier not found!");
			conn.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			e.printStackTrace();
		}
	}

	public static String searchPDetail(String id,int q)
	{
		Connection conn=DBConnection();
		String rt="";
		try {
			int quan;
			Statement statement = conn.createStatement();
			ResultSet rs = statement.executeQuery("Select * from stock WHERE ProductID = '"+id+"';");
			if (!rs.next())
				rt="nill";
			else{
				quan=Integer.parseInt(rs.getString("Quantity"))-q;
				if(quan<0)
					rt="item is out of stock";
				else
				{
					rt=rs.getString("Detail")+"%"+rs.getString("Company");
					statement.executeUpdate("UPDATE stock set Quantity = "+quan+" WHERE ProductID = '"+id+"';");
				}
			}
			conn.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			e.printStackTrace();
		}
		return rt;
	}

	public static void addSaleToDB(Object data[],ArrayList<String> comp,String name)
	{
		Connection conn=DBConnection();
		DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd");
		Date date = new Date();
		String d=dateFormat.format(date);
		try {
			Statement statement = conn.createStatement();
			for(int x=0;x<data.length;x=x+5)
			{
				statement.executeUpdate("INSERT INTO sale VALUES ('"+data[x]+"','"+comp.get(0)+"','"+d+"','"+data[x+3]+"',"+data[x+4]+",'"+name+"');");
				comp.remove(0);
			}
			conn.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			e.printStackTrace();
		}
	}

	public static ArrayList<String> getSale(String date,String comp)
	{
		String q;
		ArrayList<String> r=new ArrayList<String>();
		if(comp.equals("All"))
			q="Select * from sale WHERE Date = '"+date+"';";
		else
			q="Select * from sale WHERE Date = '"+date+"' AND Company = '"+comp+"';";
		Connection conn=DBConnection();
		try {
			Statement statement = conn.createStatement();
			ResultSet rs = statement.executeQuery(q);
			while(rs.next())
			{
				r.add(rs.getString("Date"));
				r.add(rs.getString("ProductID"));
				r.add(rs.getString("Company"));
				r.add(rs.getString("Payment"));
			}
			conn.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			e.printStackTrace();
		}
		return r;
	}

	public static ArrayList<String> showStock(String comp)
	{
		String q;
		ArrayList<String> r=new ArrayList<String>();
		if(comp.equals("All"))
			q="Select * from stock;";
		else
			q="Select * from stock WHERE Company = '"+comp+"';";
		Connection conn=DBConnection();
		try {
			Statement statement = conn.createStatement();
			ResultSet rs = statement.executeQuery(q);
			while(rs.next())
			{
				r.add(rs.getString("ProductID"));
				r.add(rs.getString("Detail"));
				r.add(rs.getString("Company"));
				r.add(rs.getString("Quantity"));
			}
			conn.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			e.printStackTrace();
		}
		return r;
	}

	public static String getPDetail(String id,int q)
	{
		Connection conn=DBConnection();
		String rt="";
		try {
			int quan;
			Statement statement = conn.createStatement();
			ResultSet rs = statement.executeQuery("Select * from stock WHERE ProductID = '"+id+"';");
			if (!rs.next())
				rt="nill";
			else{
				quan=Integer.parseInt(rs.getString("Quantity"))-q;
				if(quan<0)
					rt="item is out of stock";
				else
				{
					rt=rs.getString("Detail")+"%"+rs.getString("Company");
					statement.executeUpdate("UPDATE stock set Quantity = "+quan+" WHERE ProductID = '"+id+"';");
				}
			}
			conn.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			e.printStackTrace();
		}
		return rt;
	}

	public static ArrayList<String> searchP(String id)
	{
		Connection conn=DBConnection();
		ArrayList<String> data=new ArrayList<String>();
		try {
			Statement statement = conn.createStatement();
			ResultSet rs = statement.executeQuery("Select * from stock WHERE ProductID = '"+id+"';");
			if (rs.next())
			{
				data.add(rs.getString("Detail"));
				data.add(rs.getString("Company"));
				data.add(rs.getString("Quantity"));
			}
			conn.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			e.printStackTrace();
		}
		return data;
	}

	public static void updateProduct(String id,int quan)
	{
		Connection conn=DBConnection();
		try {
			Statement statement = conn.createStatement();
			ResultSet rs = statement.executeQuery("Select * from stock WHERE ProductID = '"+id+"';");
			int q=0;
			if(rs.next())
			{
				q=Integer.parseInt(rs.getString("Quantity"))+quan;
				statement.executeUpdate("UPDATE stock set Quantity = "+q+" WHERE ProductID = '"+id+"';");
			}
			conn.close();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(null, e.getMessage());
			e.printStackTrace();
		}
	}

	// ══════════════════════════════════════════
	// ══         AI HELPER METHODS            ══
	// ══════════════════════════════════════════

	// AI Feature 1: Smart Price Suggestion
	public static double suggestPrice(String productId)
	{
		Connection conn = DBConnection();
		try {
			Statement st = conn.createStatement();
			ResultSet rs = st.executeQuery(
					"SELECT AVG(Payment / Quantity) as avg_price FROM sale " +
							"WHERE ProductID = '" + productId + "' LIMIT 5"
			);
			if (rs.next() && rs.getDouble("avg_price") > 0) {
				double result = Math.round(rs.getDouble("avg_price") * 100.0) / 100.0;
				conn.close();
				return result;
			}
			conn.close();
		} catch (SQLException e) {
			System.out.println("suggestPrice error: " + e.getMessage());
		}
		return -1;
	}

	// AI Feature 2: Sales Forecast (3-day Moving Average)
	public static int forecastSales(String productId)
	{
		Connection conn = DBConnection();
		try {
			Statement st = conn.createStatement();
			ResultSet rs = st.executeQuery(
					"SELECT SUM(Quantity) as daily_qty FROM sale " +
							"WHERE ProductID = '" + productId + "' " +
							"AND Date >= DATE_SUB(NOW(), INTERVAL 3 DAY) " +
							"GROUP BY Date ORDER BY Date DESC LIMIT 3"
			);
			int total = 0, count = 0;
			while (rs.next()) {
				total += rs.getInt("daily_qty");
				count++;
			}
			conn.close();
			if (count > 0) return total / count;
		} catch (SQLException e) {
			System.out.println("forecastSales error: " + e.getMessage());
		}
		return 0;
	}

	// AI Feature 3: Low Stock Alert
	public static ArrayList<String> getLowStockAlerts()
	{
		ArrayList<String> alerts = new ArrayList<String>();
		Connection conn = DBConnection();
		try {
			Statement st = conn.createStatement();
			ResultSet rs = st.executeQuery("SELECT ProductID, Detail, Quantity FROM stock");
			while (rs.next()) {
				String pid   = rs.getString("ProductID");
				String name  = rs.getString("Detail");
				int qty      = rs.getInt("Quantity");
				int forecast = forecastSales(pid);
				if (qty < 5 || (forecast > 0 && qty < forecast * 2)) {
					alerts.add("⚠  " + name + " (ID: " + pid + ") — only "
							+ qty + " left, selling ~" + forecast + "/day");
				}
			}
			conn.close();
		} catch (SQLException e) {
			System.out.println("getLowStockAlerts error: " + e.getMessage());
		}
		return alerts;
	}

	// AI Feature 4: Autocomplete
	public static ArrayList<String> autoComplete(String prefix)
	{
		ArrayList<String> results = new ArrayList<String>();
		Connection conn = DBConnection();
		try {
			Statement st = conn.createStatement();
			ResultSet rs = st.executeQuery(
					"SELECT ProductID, Detail FROM stock " +
							"WHERE ProductID LIKE '" + prefix + "%' " +
							"OR Detail LIKE '" + prefix + "%' LIMIT 5"
			);
			while (rs.next()) {
				results.add(rs.getString("ProductID") + " - " + rs.getString("Detail"));
			}
			conn.close();
		} catch (SQLException e) {
			System.out.println("autoComplete error: " + e.getMessage());
		}
		return results;
	}

	// AI Feature 5: Full Insights Report
	public static String getInsightsReport()
	{
		StringBuilder sb = new StringBuilder();
		sb.append("========== AI INSIGHTS REPORT ==========\n\n");
		Connection conn = DBConnection();
		try {
			Statement st = conn.createStatement();
			ResultSet rs = st.executeQuery(
					"SELECT DISTINCT ProductID, Detail FROM stock ORDER BY ProductID LIMIT 15"
			);
			while (rs.next()) {
				String pid   = rs.getString("ProductID");
				String name  = rs.getString("Detail");
				int forecast = forecastSales(pid);
				double price = suggestPrice(pid);
				sb.append("Product: ").append(name).append(" (ID: ").append(pid).append(")\n");
				sb.append("    Forecast Demand : ~").append(forecast).append(" units/day\n");
				sb.append("    Suggested Price : ")
						.append(price > 0 ? "Rs." + price : "Not enough data yet")
						.append("\n\n");
			}
			conn.close();
		} catch (SQLException e) {
			sb.append("Error: ").append(e.getMessage());
		}
		sb.append("========================================");
		return sb.toString();
	}

	// ══════════════════════════════════════════

	public static void main(String args[])
	{
	}

}