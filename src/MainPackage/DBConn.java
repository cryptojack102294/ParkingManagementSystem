
package MainPackage;
import java.sql.*;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class DBConn {
    private static final String url = "jdbc:sqlite:database/parking.db";
    
    public Connection connect(){
        Connection conn = null;
        try{
            conn = DriverManager.getConnection(url);
            
        }catch(SQLException e){
            e.printStackTrace();
        }
        return conn;
    }
    
    public Integer login(String username, String password, boolean isRemembered){
        
        String query = "SELECT * FROM users WHERE username = ? AND password = ? ";
        String remember = "UPDATE users SET is_remembered = ? WHERE username = ? ";
        
        try(Connection conn = connect();
                PreparedStatement ptstmt = conn.prepareStatement(query)){
            ptstmt.setString(1, username);
            ptstmt.setString(2, password);
            ResultSet rs = ptstmt.executeQuery();
            
            if(rs.next()){
                
                if (isRemembered) {
                   
                try (PreparedStatement updateStmt = conn.prepareStatement(remember)) {
                        updateStmt.setString(1, "True");
                        updateStmt.setString(2, username);
                        updateStmt.executeUpdate();
                    }
                }
                return rs.getInt("id");
            }
 
        }catch(SQLException e){
            e.printStackTrace();
            
            
        }
        return null;
    }
    public void checkSavedUser(JTextField username, JPasswordField password){
        String query = "SELECT * FROM users WHERE is_remembered IS NOT NULL";
        try(Connection conn = connect();
            PreparedStatement pstmt = conn.prepareStatement(query);){
            
            ResultSet rs = pstmt.executeQuery();
            if(rs.next()){
                username.setText(rs.getString("username"));
                password.setText(rs.getString("password"));
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    
    public void fetchAllSlots(JTable table){
        String query = "SELECT * FROM slots";
        String[] colNames = {"No" , "Level", "Category" , "Area" , "Slot Number","Availability"};
        DefaultTableModel model = new DefaultTableModel(colNames , 0);
        int number = 1;
        try(Connection conn = connect();
            Statement stmt = conn.createStatement();){
            
            ResultSet rs = stmt.executeQuery(query);
            while(rs.next()){
                String level = rs.getString("level");
                String category = rs.getString("category");
                String area = rs.getString("area");
                String slotNumber = rs.getString("slot_number");
                String status = rs.getString("status");
                
                Object[] row = {number, level, category,area,slotNumber,status};
                model.addRow(row);
                number++;
            }
            table.setModel(model);
        }catch(SQLException e){
            e.printStackTrace();
        }
    }
    public boolean addSlot(String level, String category , String area, int slotNumber){
        String query = "INSERT INTO slots (level,category,area,slot_number) VALUES (?,?,?,?)";
        try(Connection conn = connect();
            PreparedStatement pstmt = conn.prepareStatement(query);){
            
            pstmt.setString(1, level);
            pstmt.setString(2, category);
            pstmt.setString(3, area);
            pstmt.setInt(4, slotNumber);
            pstmt.executeUpdate();
            return true;
            
        }catch(SQLException e){
            e.printStackTrace();
            return false;
        }
    }
    public void getSlotCount(JLabel totalCount, JLabel availableCount, JLabel occupiedCount, JLabel reserveCount){
        String query = "SELECT * FROM slots";
        int total = 0;
        int occupied = 0;
        int available = 0;
        int reserve = 0;
        try(Connection conn = connect();
            Statement stmt = conn.createStatement();){
            
            ResultSet rs = stmt.executeQuery(query);
            
            while(rs.next()){
               total ++;
               String status = rs.getString("status");
               System.out.println(status);
               if(status.equals("Available")){
                   available++;
               }
               if(status.equals("Unavailable")){
                   occupied++;
               }
               if(status.equals("Reserved")){
                   reserve++;
               }
            }
            
            totalCount.setText(String.valueOf(total));
            occupiedCount.setText(String.valueOf(occupied));
            availableCount.setText(String.valueOf(available));
            reserveCount.setText(String.valueOf(reserve));
            
        }catch(SQLException e){
            e.printStackTrace();
        }
        
    }
}
