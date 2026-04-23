import java.sql.*;
import java.util.*;

public class AIHelper {

    private Connection conn;

    public AIHelper(Connection conn) {
        this.conn = conn;
    }

    // ── FEATURE 1: Smart Price Suggestion ──
    // Looks at last 5 sales of this item and suggests the average price
    public double suggestPrice(String itemName) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT AVG(total_price / quantity) as avg_price " +
                            "FROM sale WHERE item_name = ? AND quantity > 0 LIMIT 5"
            );
            ps.setString(1, itemName);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getDouble("avg_price") > 0) {
                return Math.round(rs.getDouble("avg_price") * 100.0) / 100.0;
            }
        } catch (SQLException e) {
            System.out.println("AIHelper - suggestPrice error: " + e.getMessage());
        }
        return -1;
    }

    // ── FEATURE 2: Sales Forecast (3-day Moving Average) ──
    // Predicts how many units of an item will sell tomorrow
    public int forecastSales(String itemName) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT SUM(quantity) as daily_qty FROM sale " +
                            "WHERE item_name = ? AND sale_date >= DATE_SUB(NOW(), INTERVAL 3 DAY) " +
                            "GROUP BY DATE(sale_date) ORDER BY sale_date DESC LIMIT 3"
            );
            ps.setString(1, itemName);
            ResultSet rs = ps.executeQuery();
            int total = 0, count = 0;
            while (rs.next()) {
                total += rs.getInt("daily_qty");
                count++;
            }
            if (count > 0) return total / count;
        } catch (SQLException e) {
            System.out.println("AIHelper - forecastSales error: " + e.getMessage());
        }
        return 0;
    }

    // ── FEATURE 3: Low Stock AI Alert ──
    // Returns items where stock is critically low compared to sales rate
    public List<String> getLowStockAlerts() {
        List<String> alerts = new ArrayList<>();
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT item_name, quantity FROM stock");
            while (rs.next()) {
                String item = rs.getString("item_name");
                int qty = rs.getInt("quantity");
                int forecast = forecastSales(item);
                if (qty < 5 || (forecast > 0 && qty < forecast * 2)) {
                    alerts.add("⚠  " + item + " — only " + qty +
                            " left (selling ~" + forecast + "/day)");
                }
            }
        } catch (SQLException e) {
            System.out.println("AIHelper - lowStock error: " + e.getMessage());
        }
        return alerts;
    }

    // ── FEATURE 4: Autocomplete ──
    // Returns item name suggestions based on what the user has typed so far
    public List<String> autoComplete(String prefix) {
        List<String> results = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT item_name FROM stock WHERE item_name LIKE ? LIMIT 5"
            );
            ps.setString(1, prefix + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                results.add(rs.getString("item_name"));
            }
        } catch (SQLException e) {
            System.out.println("AIHelper - autoComplete error: " + e.getMessage());
        }
        return results;
    }

    // ── FEATURE 5: AI Insights Report ──
    // Returns a full text report for all items
    public String getInsightsReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("========== AI INSIGHTS REPORT ==========\n\n");
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
                    "SELECT DISTINCT item_name FROM sale ORDER BY item_name LIMIT 15"
            );
            while (rs.next()) {
                String item = rs.getString("item_name");
                int forecast = forecastSales(item);
                double price  = suggestPrice(item);
                sb.append("📦  ").append(item).append("\n");
                sb.append("    Forecast Demand : ~").append(forecast).append(" units/day\n");
                sb.append("    Suggested Price : ")
                        .append(price > 0 ? "₹" + price : "Not enough data").append("\n\n");
            }
        } catch (SQLException e) {
            sb.append("Error generating report: ").append(e.getMessage());
        }
        sb.append("========================================");
        return sb.toString();
    }
}