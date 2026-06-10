package app;

import java.util.Scanner;

public class ATM {

    private String userUUID;

    // register the user
    public String register(Bank theBank, sha256 hashing, sqlquery sql, String firstName, String lastName,
            String userEmail, String pin) {

        byte[] salt = theBank.getSalt(hashing); // get a byte array for the salt - password hashing
        byte[] hashedPassword = theBank.getHashedPin(hashing, pin, salt); // get a hashed password that will be saved in the byte array
        User newUser = new User(firstName, lastName, hashedPassword, userEmail, theBank, salt); // create a new user 
        sql.insertData(firstName, lastName, newUser.getUUID(), newUser.getPinHash(), newUser.getSalt(), userEmail); // insert the data into the 

        Account checkingAcct = new Account("Checking", theBank); // create a new account called "checking
        sql.accountData(newUser.getUUID(), checkingAcct.getAcctUUID(), checkingAcct.getAcctType(), 0, 0); // add this data to the account class
        sql.limitData(checkingAcct.getAcctUUID(), 1000, 1000, 1000, 1000, 5000, 5000, 5000, 5000); // add the limit data to the sql limit table
        Account savingAcct = new Account("Savings", theBank); // create a new account
        sql.accountData(newUser.getUUID(), savingAcct.getAcctUUID(), savingAcct.getAcctType(), 0, 0); // add this data to the account class
        sql.limitData(savingAcct.getAcctUUID(), 1000, 1000, 1000, 1000, 5000, 5000, 5000, 5000); // add the limit data to the sql limit table
        this.userUUID = newUser.getUUID(); // set the userUUID as the newly created userID
        return this.userUUID;  // return this variable
    }

    public String getRegisterUUID()
    {
        return this.userUUID; // return the registered userID
    }

    public void forgetPassword(String uuid, String pin, sqlquery sql, Bank theBank, sha256 hashing) {
        newPassword(theBank, hashing, uuid, pin, sql); // call the new password function when forget password has been called

    }

    public static void addTransactions(String userID, sqlquery sql, Account newAccount) {

        int numberOfAccount = sql.numberTransaction(newAccount.getAcctUUID()); // save the number of transaction of this account

        if (numberOfAccount > 0) { // if number of transaction is more than 0
            String[][] getTransactions = sql.findTransaction(newAccount.getAcctUUID()); // save tje transaction in a nested array
            for (int j = 1; j <= numberOfAccount; j++) {
                newAccount.addAcctTransaction(getTransactions, j); // create a for loop that will create add trasaction in the account class
            }
        }

    }

    public void initUserInfo(sqlquery sql, String userID, Bank theBank, sha256 hashing, User currUser,
            Account newAccount, Limit newLimit) {
        int numberOfAccount = sql.numberAccount(userID); // save the number of account 

        String[][] arrayOfAccounts = sql.findAccount(userID); // save an array of account that was retriveve 

        for (int i = 1; i <= numberOfAccount; i++) { // create a for loop to loop through all the number of account to add them to them accounts array in the user class
            newAccount = new Account(arrayOfAccounts, i); // create a new account   
            currUser.addAccount(newAccount); // add account 
            addTransactions(userID, sql, newAccount); // add the transaction in the user

            String[] arrayOfLimits = sql.findLimit(currUser.getAcctUUID(i - 1)); // create an array of limit
            newLimit = new Limit(arrayOfLimits); // create a new limit
            currUser.addLimit(newLimit); // add limit  in the user
        }
    }

    public static void deleteAccount(int accntNo, String confirm, sqlquery sql, User currUser) {
        String confirm_Input = currUser.getAcctUUID(accntNo); // retrieve the account number that will be deleted
        if (confirm.equals(confirm_Input)) { // if user types the same account number
            sql.deleteAccount(currUser.getAcctUUID(accntNo)); // account will be deleted in database
 
            currUser.deleteAccount(accntNo); // account will be deleted from user Class
        }
    }

    public static void changeTransferLimit(int choice, int accntNo, double limit, sqlquery sql, User currUser) {

        sql.updateTransferLimit(currUser.getAcctUUID(accntNo), limit, choice); // update transfer limit in the sql
    }

    public static boolean changePassword(String oldPin, String newPin, sha256 hashing, Bank theBank, User currUser, sqlquery sql) {
        Boolean exist;
        exist = theBank.validateUser(currUser.getUUID(), oldPin, hashing); // change if user exist 
        if (exist) { // if user exist
            newPassword(theBank, hashing, currUser.getUUID(), newPin, sql); // create a new password
        }
        return exist; // return if user exist (true or false)
    }

    public static void newPassword(Bank theBank, sha256 hashing, String uuid, String newPin, sqlquery sql) { 
        byte[] salt = theBank.getSalt(hashing); // create a new byte array
        byte[] newHashedPin = theBank.getHashedPin(hashing, newPin, salt); // create a new hashed pin, depending on the salt and pin

        sql.updatePassword(uuid, salt, newHashedPin); // update the password, and salt in the sql
    }

    //transfer funds between users
    public static void transferFunds(User theUser, sqlquery sql, Bank theBank, int fromAcct, int toAcct, double amount) {

        theUser.addAcctTransaction(fromAcct, -1 * amount,
                String.format("Transfer to account %s", theUser.getAcctUUID(toAcct)), sql, "", 0); // add the account transaction and transaction history while the amount will be deducted from the account
        theUser.addAcctTransaction(toAcct, amount,
                String.format("Transfer from account %s", theUser.getAcctUUID(fromAcct)), sql, "", 0); // add the account transaction and transaction history while the amount will be added from the account

    }

    public static void withdrawFunds(User theUser, sqlquery sql, Bank theBank, int fromAcct, double amount, double acctBal, String memo) {

        acctBal = theUser.getAcctBalance(fromAcct); // get the account balance from the user class and save it to acct bal

        double limit = sql.getWithdrawLimit(theUser.getAcctUUID(fromAcct), 1); // get the withdraw limit of the account and save it to this variable
        boolean checking = theBank.checkNextDay(sql, theUser.getAcctUUID(fromAcct)); // do a check if it is the next day
        if (limit > 0) { // if the limit is more than 0 - the user is still able to transfer funds
            if (checking) {
                System.out.println(checking);
            }

            sql.updateWithdrawLimit(theUser.getAcctUUID(fromAcct), 1); //sql update withdraw the new withdraw limit

            do {
                if ((limit - amount) >= 0) { // if after limit minus amouint is more than 0
                    theUser.addAcctTransaction(fromAcct, -1 * amount, memo, sql, "w", limit - amount); // add transaction to user
                    sql.updatenewWithdrawLimit(theUser.getAcctUUID(fromAcct), limit - amount, 1); // update the new withdraw limit in sql
                }
            } while ((limit - amount) < 0);
        }
    }

    public static void depositFunds(User theUser, sqlquery sql, int toAcct, double amount, double acctBal,
            String memo) {

        theUser.addAcctTransaction(toAcct, amount, memo, sql, "0", 0); // add transaction when user deposit funds into account
    }

    // add new account 
    public static void addNewAccount(String acctName, Bank theBank, User newUser, sqlquery sql, Account checkingAcct,
            Limit newLimit) {
        checkingAcct = new Account(acctName, theBank, 0.0, 0.0, newUser.getUUID()); // create a new account
        sql.accountData(newUser.getUUID(), checkingAcct.getAcctUUID(), checkingAcct.getAcctType(), 0, 0); // update the sql with the new account details
        sql.limitData(checkingAcct.getAcctUUID(), 1000, 1000, 1000, 1000, 5000, 5000, 5000, 5000); // update the sql with the new limit data
        newUser.addAccount(checkingAcct); // add thje new acocunt to the array of account in user

        newLimit = new Limit(checkingAcct.getAcctUUID(), 1000, 1000, 1000, 1000, 5000, 5000, 5000, 5000,
                sql.createDate(), sql.createTime()); // get the new limit 
    }

    public static boolean transferAcct(User theUser, sqlquery sql, Bank theBank, int fromAcct, String toAcct,
            double amount, double acctBal, int choice) {

        boolean checking = theBank.checkNextDay(sql, theUser.getAcctUUID(fromAcct)); // check if it is next day

        double limit = sql.getTransferLimit(theUser.getAcctUUID(fromAcct), choice); // check the limit

        if (limit > 0) { // if limit is more than 0
            do {
                if (checking) { // if next day
                    sql.updateLimit(theUser.getAcctUUID(fromAcct), 1); // update the new limit
                    sql.updateLimit(theUser.getAcctUUID(fromAcct), 2); // update the new limit
                    limit = sql.getLimit(theUser.getAcctUUID(fromAcct), choice); // get the limit and save it as a variable

                    theUser.setnewLimit(1, fromAcct, limit); // set the new limit in user class
                    theUser.setnewLimit(2, fromAcct, limit); // set the new limit in user class
                }

                if ((limit - amount) >= 0) { // if limit is more than equal to 0
                    sql.updateDateAndTime(theUser.getAcctUUID(fromAcct)); // update the new time and date of the transaciton 
                    theUser.addTransact(toAcct, amount,
                            String.format("Transfer from account %s", theUser.getAcctUUID(fromAcct)), sql, "to", choice,
                            limit - amount, fromAcct); // add the transaction to the user class
                    sql.updatenewTransferLimit(theUser.getAcctUUID(fromAcct), // update the new transfer limit
                            Math.round((limit - amount) * 100.0) / 100.0, choice);

                    theUser.addTransact(String.valueOf(fromAcct), -1 * amount, // add the transaction to user class
                            String.format("Transfer to account %s", toAcct), sql, "from", choice, limit - amount, fromAcct);

                }

            } while ((limit - amount) < 0);
            return true;

        } else {
            return false;
        }
    }
}
