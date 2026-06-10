package app;

import java.sql.*;
import java.text.SimpleDateFormat;

public class sqlquery {

    Connection myConn;
    Statement myStmt;

    public sqlquery() { // create the connection to the mysql

        // get the cloud sql connection
        // String url = "jdbc:mysql://34.134.246.163/atm_project";
        // String user = "user";
        // String password = "user";
        
        // get the local sql connection
        String url = "jdbc:mysql://localhost:3306/atm_project";
        String user = "root";
        String password = "";
        try {
            myConn = DriverManager.getConnection(url, user, password); // connect to the database

            // 2. Create a statement
            myStmt = myConn.createStatement(); 
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }

    }

    // insert data into the sql user Info
    public void insertData(String firstName, String lastName, String uuid, byte[] pin, byte[] salt, String email) {

        try {
            String sql = "INSERT INTO atm_project.userInfo (First_Name, Last_Name, UUID, Hash_Pin, Salt, Email) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = myConn.prepareStatement(sql); // use prepare statement to prevent SQL injection
                                                                    // attacks by separating the SQL code from the user
                                                                    // input
            pstmt.setString(1, firstName); // using these parameters
            pstmt.setString(2, lastName);
            pstmt.setString(3, uuid);
            pstmt.setBytes(4, pin);
            pstmt.setBytes(5, salt);
            pstmt.setString(6, email);
            pstmt.executeUpdate();
            // myConn.close(); // to close the connection in case of memory leak etc.
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }
    }

    // insert data into account table 
    public void accountData(String uuid, String accountUUID, String accountType, double getAvailBalance, double getCurrBalance) {
        try {
            String sql = "INSERT INTO atm_project.account (Account_No, UUID, Account_Type, Available_Balance, Current_Balance) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = myConn.prepareStatement(sql); // use prepare statement to prevent SQL injection
                                                                    // attacks by separating the SQL code from the user
                                                                    // input
            pstmt.setString(1, accountUUID);
            pstmt.setString(2, uuid);
            pstmt.setString(3, accountType);
            pstmt.setDouble(4, getAvailBalance);
            pstmt.setDouble(5, getCurrBalance);
            pstmt.executeUpdate();
            // myConn.close(); // to close the connection in case of memory leak etc.
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }
    }

    // insert data into transaction table
    public void transactionData(String UUID, String accountUUID, java.util.Date date, double cashIn, double cashOut,
            String memo) {
        try {
            java.util.Date utilDate = new java.util.Date();
            java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String mysqlDate = dateFormat.format(sqlDate);
            String sql = "INSERT INTO atm_project.transaction (UUID, Account_No, Date, Cash_In, Cash_Out, Memo) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = myConn.prepareStatement(sql); // use prepare statement to prevent SQL injection
                                                                    // attacks by separating the SQL code from the user
                                                                    // input
            pstmt.setString(1, UUID);
            pstmt.setString(2, accountUUID);
            pstmt.setString(3, mysqlDate); // there is a setDate func in sql but since our proj we using java.util.Date
                                           // so we standardise it and we cannot use setDate here instead we parse it in
                                           // as a string.
            pstmt.setDouble(4, cashIn);
            pstmt.setDouble(5, cashOut);
            pstmt.setString(6, memo);
            pstmt.executeUpdate();
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }
    }

    // update the balance in the account database
    public void updateBalance(String accountNo, double currentbalance, double availableBalance)
    {
        try {
            String sql = "update atm_project.account set Current_Balance = " + currentbalance + ", Available_Balance = " + availableBalance + " where Account_No = " + accountNo;
            PreparedStatement pstmt = myConn.prepareStatement(sql); // use prepare statement to prevent SQL injection
                                                                    // attacks by separating the SQL code from the user
                                                                    // input

            myStmt.executeUpdate(sql);
        }
        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }
    }

    // check if uuid exist in userInfo table
    public int checkUUID(String uuid) {
        ResultSet rowNum;
        int num;

        try {

            String sql = "select count(*) as counting from atm_project.userInfo where uuid = '" + uuid + "'";
            rowNum = myStmt.executeQuery(sql);
            rowNum.next();
            num = rowNum.getInt(1);

        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            num = 1;
        }

        return num;
    }

    // check if uuid and email exist in table
    public int checkUUIDandEmail(String uuid, String email) {
        ResultSet rowNum;
        int num;

        try {

            String sql = "select count(*) as counting from atm_project.userInfo where UUID = '" + uuid + "' and Email = '" + email +"'";
            rowNum = myStmt.executeQuery(sql);
            rowNum.next();
            num = rowNum.getInt(1);

        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            num = 1;
        }

        return num;
    }

    // check if account number exist in database
    public int checkAccountNumber(String acctNumber) {
        ResultSet rowNum;
        int num;

        try {

            String sql = "select count(*) as counting from atm_project.account where Account_No = '" + acctNumber + "'";
            rowNum = myStmt.executeQuery(sql);
            rowNum.next();
            num = rowNum.getInt(1);

            // 4. Close connection
            // myConn.close();
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            num = 1;
        }

        return num;
    }

    // check if userID and pin exist together in the database
    public int checkLogin(String uuid, String pin) {
        int exists;
        ResultSet result;

        try {

            String sql = "select count(*) as counting from atm_project.userInfo where UUID = '" + uuid + "' and Hash_Pin = '" + pin +"'";
            result = myStmt.executeQuery(sql);
            result.next();
            exists = result.getInt(1);
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            exists = 0;
        }

        return exists;
    }

    // retrieve user pin from userInfo table
    public byte[] getUserPin(String uuid)
    {
        byte[] result;
        ResultSet resultSet;

        try {

            String sql = "select Hash_Pin from atm_project.userInfo where UUID = '" + uuid + "'";
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            result = resultSet.getBytes(1);

            
        }

        catch (SQLException e) {
           
            result = null;
        }

        return result;
    }

    // get the salt from userinfo
    public byte[] getUserSalt(String uuid)
    {
        byte[] result;
        ResultSet resultSet;

        try {

            String sql = "select Salt from atm_project.userInfo where UUID = '" + uuid + "'";
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            result = resultSet.getBytes(1);
            
        }

        catch (SQLException e) {        
            result = null;
        }

        return result;
    }

    // find user data in database
    public String[] findUser(String uuid)
    {
        String[] result = new String[10];
        ResultSet resultSet;

        try {

            String sql = "select * from atm_project.userInfo where UUID = '" + uuid + "'";
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
           
            for(int i = 1; i <= 6; i++)
            {
                result[i] = resultSet.getString(i);
            }
            
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            result = null;
        }

        return result;
    }

    // get number of accounts that exist for a specific user
    public int numberAccount(String uuid)
    {
        ResultSet resultSet;
        int result;

        try {

            String sql = "select count(*) as counting from atm_project.account where uuid = '" + uuid + "'";
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            result = resultSet.getInt(1);

        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            result = 0;
        }

        return result;
    }
    // get the number of limit that exist for the specific user
    public int numberLimit(String acctNo)
    {
        ResultSet resultSet;
        int result;

        try {

            String sql = "select count(*) as counting from atm_project.limit where Account_No = '" + acctNo + "'";
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            result = resultSet.getInt(1);

        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            result = 0;
        }

        return result;
    }

    // get total account
    public int totalAccounts()
    {
        ResultSet resultSet;
        int result;

        try {

            String sql = "select count(*) as counting from atm_project.account";
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            result = resultSet.getInt(1);

        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            result = 0;
        }

        return result;
    }

    // check if account exist in the database
    public String[] ifAccountExists()
    {
        String[] result;
        ResultSet resultSet;
        

        try {
            int numberOfAccont = totalAccounts();
            String sql = "select Account_No from atm_project.account";
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            result = new String[numberOfAccont+1];
           
            for(int j = 1; j <= numberOfAccont; j++)
            {
                
                result[j] = resultSet.getString(1);
                
                resultSet.next();
            }

        }

        catch (SQLException e) {
            result = new String[0];
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            result = null;
        }

        return result;
    }

    // retrieve all the account information pertaining to that specific user
    public String[][] findAccount(String uuid)
    {
        ResultSet resultSet;
        String[][] result;
        int numberOfAccont;

        try {

            numberOfAccont = numberAccount(uuid);
            String sql = "select * from atm_project.account where uuid = '" + uuid + "'";
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            result = new String[numberOfAccont+1][6];
           
            for(int j = 1; j <= numberOfAccont; j++)
            {
                for(int i = 1; i <= 3; i++)
                {
                    result[j][i] = resultSet.getString(i);
                }
                for(int i = 4; i <= 5; i++)
                {
                    result[j][i] = String.valueOf(resultSet.getDouble(i));
                }
                resultSet.next();
            }
        }

        catch (SQLException e) {
            result = new String[0][0];
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            result = null;
        }

        return result;
    }

    // get the available balance from a specific account no
    public double getAvailableBalance(String acctNo)
    {
        ResultSet resultSet;
        double result;

        try {

            String sql = "select Available_Balance from atm_project.account where Account_No = '" + acctNo + "'";
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            result = resultSet.getDouble(1);

        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            result = 0;
        }

        return result;
    }

    // get the current balance from a specific account number
    public double getCurrentBalance(String acctNo)
    {
        ResultSet resultSet;
        double result;

        try {

            String sql = "select Current_Balance from atm_project.account where Account_No = '" + acctNo + "'";
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            result = resultSet.getDouble(1);

        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            result = 0;
        }

        return result;
    }

    // get the number of transaction from a specific user account
    public int numberTransaction(String acctNo)
    {
        ResultSet resultSet;
        int result;

        try {

            String sql = "select count(*) as counting from atm_project.transaction where Account_No = '" + acctNo + "'";
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            result = resultSet.getInt(1);

        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            result = 0;
        }

        return result;
    }

    // retrieve all the transaction details for a specific user
    public String[][] findTransaction (String acctNo)
    {
        ResultSet resultSet;
        String[][] result;
        int numberOfAccont;

        try {

            numberOfAccont = numberTransaction(acctNo);
            String sql = "select * from atm_project.transaction where Account_No = '" + acctNo + "'";
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            result = new String[numberOfAccont+1][8];
            
            for(int j = 1; j <= numberOfAccont; j++)
            {
                for(int i = 2; i <= 4; i++)
                {
                    result[j][i] = resultSet.getString(i);
                }
                for(int i = 5; i <= 6; i++)
                {
                    result[j][i] = String.valueOf(resultSet.getDouble(i));
                }
                result[j][7] = resultSet.getString(7);
                resultSet.next();
            }

        }

        catch (SQLException e) {
            result = new String[0][0];
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            result = null;
        }

        return result;
    }

    // get all the account number for a specific uuid
    public String[] getAcctNumber(String uuid)
    {
        ResultSet resultSet;
        String[] result;
        int numberOfAccount;

        try {

            numberOfAccount = numberAccount(uuid);
            String sql = "select Account_No from atm_project.account where UUID = '" + uuid + "'";
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            result = new String[numberOfAccount+1];

           
            for(int j = 1; j <= numberOfAccount; j++)
            {
                result[j] = resultSet.getString(1);
                resultSet.next();
            }

        }

        catch (SQLException e) {
            result = new String[0];
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            result = null;
        }

        return result;
    }
    // update the available balance, current balance and for a specific account number
    public void transferToAccount(String acctNo, Double availableBalance, Double currentBalance)
    {
        try {
            String sql = "update atm_project.account set Available_Balance = ?, Current_Balance = ? where Account_No = ?";
            PreparedStatement pstmt = myConn.prepareStatement(sql); // use prepare statement to prevent SQL injection
                                                                    // attacks by separating the SQL code from the user
                                                                    // input
            pstmt.setDouble(1, availableBalance);
            pstmt.setDouble(2, currentBalance);
            pstmt.setString(3, acctNo);
            pstmt.executeUpdate();
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }
    }

    // get uuid for a specific account number
    public String getUUID(String acctNo)
    {
        ResultSet resultSet;
        String result;
        
        try {

            String sql = "select UUID from atm_project.account where Account_No = '" + acctNo + "'";
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            result = resultSet.getString(1);

  
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            result = null;
        }

        return result;
    }

    // update the password in the userinfo table
    public void updatePassword(String uuid, byte[] salt, byte[] hashedPassword)
    {
        try {
            String sql = "UPDATE atm_project.userInfo set Hash_Pin = ?, Salt = ? where UUID = ?";
            PreparedStatement pstmt = myConn.prepareStatement(sql);

            pstmt.setBytes(1, hashedPassword);
            pstmt.setBytes(2, salt);
            pstmt.setString(3, uuid);
            pstmt.executeUpdate();

        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }
    }

    // create a new date and time
    public String[] createDateAndTime()
    {
        java.util.Date utilDate = new java.util.Date();

        // Convert the java.util.Date to a java.sql.Date
        java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String mysqlDate = dateFormat.format(sqlDate);

        // Split the date and time from the mysqlDate variable
        String[] datetimeParts = mysqlDate.split(" ");

        return datetimeParts;
    }

    // create a new date
    public String createDate()
    {
        String[] date = createDateAndTime();

        return date[0];
    }

    // create a new time
    public String createTime()
    {
        String[] time = createDateAndTime();

        return time[1];
    }

    // insert a new limit data into the limit data
    public void limitData(String accountUUID, double transferLimit, double updatedTL, double overseasTransferLimit, double updatedOverseasTL, double withdrawLimit, double updatedWL, 
                            double overseasWithdrawLimit, double overseasWL) 
    {
        try {

            String sql = "INSERT INTO atm_project.limit (Account_No, Transfer_Limit, Updated_TL, Overseas_Transfer_Limit, Updated_Overseas_TL, Withdraw_Limit, Updated_WL, Overseas_Withdraw_Limit, Updated_Overseas_WL, Date, Time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = myConn.prepareStatement(sql); // use prepare statement to prevent SQL injection
                                                                    // attacks by separating the SQL code from the user
                                                                    // input
            pstmt.setString(1, accountUUID);
            pstmt.setDouble(2, transferLimit);
            pstmt.setDouble(3, updatedTL);
            pstmt.setDouble(4, overseasTransferLimit);
            pstmt.setDouble(5, updatedOverseasTL);
            pstmt.setDouble(6, withdrawLimit);
            pstmt.setDouble(7, updatedWL);
            pstmt.setDouble(8, overseasWithdrawLimit);
            pstmt.setDouble(9, overseasWL);
            pstmt.setString(10, createDate());
            pstmt.setString(11, createTime());
            pstmt.executeUpdate();
            // myConn.close(); // to close the connection in case of memory leak etc.
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }
    }

    // find the limit of a certain account 
    public String[] findLimit(String acctNo)
    {
        ResultSet resultSet;
        String[] result;

        try {
            String sql = "select * from atm_project.limit where Account_No = '" + acctNo + "'";
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            result = new String[12];

            result[1] = resultSet.getString(1);
            for(int i = 2; i <= 9; i++)
            {
                result[i] = String.valueOf(resultSet.getDouble(i));
            }
            for(int i = 10; i <= 11; i++)
            {
                result[i] = resultSet.getString(i);
            }
            resultSet.next();
            

            // 4. Close connection
            // myConn.close();
        }

        catch (SQLException e) {
            result = new String[0];
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            result = null;
        }

        return result;
    }

    // update the withdraw limit of a certain account
    public void updateWithdrawlLimit(String acctUUID, Double amount, Integer type)
    {
        try 
        {
            String sql = "";
            if(type == 1)// local withdraw limit
            {
                sql = "Update atm_project.limit set Updated_WL = '" + amount +"', Withdraw_Limit = '" + amount +"' where Account_No ='" + acctUUID + "'";
            }
            else if (type == 2)
            {
                sql = "Update atm_project.limit set Updated_Overseas_WL = '" + amount +"', Overseas_Withdraw_Limit = '" + amount +"' where Account_No ='" + acctUUID + "'";
            }

            PreparedStatement pstmt = myConn.prepareStatement(sql);
            pstmt.executeUpdate();
            
        }
        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }
    }

    //update transfer limit of a certain account number
    public void updateTransferLimit(String acctUUID, Double amount, Integer type)
    {
        try 
        {
            String sql = "";
            if(type == 1)// local withdraw limit
            {
                sql = "Update atm_project.limit set Updated_TL = '" + amount +"', Transfer_Limit = '" + amount +"' where Account_No ='" + acctUUID + "'";
            }
            else if (type == 2)
            {
                sql = "Update atm_project.limit set Updated_Overseas_TL = '" + amount +"', Overseas_Transfer_Limit = '" + amount +"' where Account_No ='" + acctUUID + "'";
            }

            PreparedStatement pstmt = myConn.prepareStatement(sql);
            pstmt.executeUpdate();
            
        }
        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }
    }

    // get transfer limit for a certain account number
    public double getTransferLimit(String acctNo, int i)
    {
        double limit;
        ResultSet resultSet;
        String sql = "";

        try{
            if(i == 1)
            {
                sql = "select Updated_TL from atm_project.limit where Account_No = '" + acctNo + "'";
                
            }
            else if(i == 2)
            {
                sql = "select Updated_Overseas_TL from atm_project.limit where Account_No = '" + acctNo + "'";
            }
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            limit = resultSet.getDouble(1);
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            limit = 0;
        }

        return limit;
    }

    // update the new transfer limit for an account
    public void updatenewTransferLimit(String acctUUID, Double amount, Integer type)
    {
        try 
        {
            String sql = "";
            if(type == 1)// local withdraw limit
            {
                sql = "Update atm_project.limit set Updated_TL = '" + amount +"' where Account_No ='" + acctUUID + "'";
            }
            else if (type == 2)
            {
                sql = "Update atm_project.limit set Updated_Overseas_TL = '" + amount +"' where Account_No ='" + acctUUID + "'";
            }

            // System.out.println(sql);
            PreparedStatement pstmt = myConn.prepareStatement(sql);
            pstmt.executeUpdate();
            
        }
        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }
    }

    // get the withdraw limit of an account 
    public double getWithdrawLimit(String acctNo, int i)
    {
        double limit;
        ResultSet resultSet;
        String sql = "";

        try{
            if(i == 1)
            {
                sql = "select Updated_WL from atm_project.limit where Account_No = '" + acctNo + "'";
                
            }
            else if(i == 2)
            {
                sql = "select Updated_Overseas_WL from atm_project.limit where Account_No = '" + acctNo + "'";
            }
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            limit = resultSet.getDouble(1);
            // System.out.println(limit);
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            limit = 0;
        }

        return limit;
    }

    //update the new withdraw limit
    public void updatenewWithdrawLimit(String acctUUID, Double amount, Integer type)
    {
        try 
        {
            String sql = "";
            if(type == 1)// local withdraw limit
            {
                sql = "Update atm_project.limit set Updated_WL = '" + amount +"' where Account_No ='" + acctUUID + "'";
            }
            else if (type == 2)
            {
                sql = "Update atm_project.limit set Updated_Overseas_WL = '" + amount +"' where Account_No ='" + acctUUID + "'";
            }

            PreparedStatement pstmt = myConn.prepareStatement(sql);
            pstmt.executeUpdate();
            
        }
        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }
    }

    // delete account from all the tables
    public void deleteAccount(String acctNo)
    {
        try{
            String sql = "DELETE FROM atm_project.limit WHERE Account_No = " + acctNo;
            String sql_Two = "DELETE FROM atm_project.transaction WHERE Account_No = " + acctNo;
            String sql_Three = "DELETE FROM atm_project.account WHERE Account_No = " + acctNo;

            PreparedStatement pstmt = myConn.prepareStatement(sql);
            pstmt.executeUpdate();

            PreparedStatement pstmt_two = myConn.prepareStatement(sql_Two);
            pstmt_two.executeUpdate();

            PreparedStatement pstmt_three = myConn.prepareStatement(sql_Three);
            pstmt_three.executeUpdate();
        }
        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }
    }

    // get the date from the limit table
    public String getDate(String acctNo)
    {
        String date;
        ResultSet resultSet;
        String sql = "";

        try{
            sql = "select Date from atm_project.limit where Account_No = " + acctNo;
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            date = resultSet.getString(1);
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            date = null;
        }

        return date;
    }

    // get the limit for a certain account
    public double getLimit(String acctNo, Integer choice)
    {
        ResultSet resultSet;
        String sql = "";
        double amount;

        try{
            if(choice == 1) // local
            {

                sql = "select Transfer_Limit from atm_project.limit where Account_No = " + acctNo;
            }

            else if(choice == 2)//overseas
            {
                sql = "select Overseas_Transfer_Limit from atm_project.limit where Account_No = " + acctNo;
            }
            
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            amount = resultSet.getDouble(1);
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            amount = 0;
        }

        return amount;

    }

    // get the withdraw limit for a certain account
    public double getWithdrawLimit(String acctNo, Integer choice)
    {
        ResultSet resultSet;
        String sql = "";
        double amount;

        try{
            if(choice == 1) // local
            {

                sql = "select Withdraw_Limit from atm_project.limit where Account_No = " + acctNo;
            }

            else if(choice == 2)//overseas
            {
                sql = "select Overseas_withdraw_Limit from atm_project.limit where Account_No = " + acctNo;
            }
            
            resultSet = myStmt.executeQuery(sql);
            resultSet.next();
            amount = resultSet.getDouble(1);
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
            amount = 0;
        }

        return amount;

    }
    
    // update the new limit
    public void updateLimit(String acctNo, Integer choice)
    {
        double amt = getLimit(acctNo, choice);
        String sql = "";

        try{
            if(choice == 1) // local
            {

                sql = "update atm_project.limit set Updated_TL = " + amt + " where Account_No = " + acctNo;
            }

            else if(choice == 2)
            {
                sql = "update atm_project.limit set Updated_Overseas_TL = " + amt + " where Account_No = " + acctNo;
            }
            
            myStmt.executeUpdate(sql);
            // System.out.println(sql);
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }

    }

    // update the withdraw limit
    public void updateWithdrawLimit(String acctNo, Integer choice)
    {
        double amt = getWithdrawLimit(acctNo, choice);
        String sql = "";

        try{
            if(choice == 1) // local
            {

                sql = "update atm_project.limit set Updated_WL = " + amt + " where Account_No = " + acctNo;
            }

            else if(choice == 2)
            {
                sql = "update atm_project.limit set Updated_Overseas_WL = " + amt + " where Account_No = " + acctNo;
            }
            
            myStmt.executeUpdate(sql);
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }

    }


    //update the time and date
    public void updateDateAndTime(String acctNo)
    {
        try {
            java.util.Date utilDate = new java.util.Date();

            java.sql.Date sqlDate = new java.sql.Date(utilDate.getTime());

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String mysqlDate = dateFormat.format(sqlDate);

            String[] datetimeParts = mysqlDate.split(" ");
            String datePart = datetimeParts[0]; // contains the date part "yyyy-MM-dd"
            String timePart = datetimeParts[1]; // contains the time part "HH:mm:ss"

            String sql = "update atm_project.limit set Date = '" + datePart + "', Time = '" + timePart + "' where Account_No = " + acctNo;
            PreparedStatement pstmt = myConn.prepareStatement(sql); // use prepare statement to prevent SQL injection
                                                                    // attacks by separating the SQL code from the user
            pstmt.executeUpdate();
        }

        catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("VendorError: " + e.getErrorCode());
        }
    }
}
