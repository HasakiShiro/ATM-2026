package app;

import java.util.ArrayList;

public class User {

    // first name of the User
    private String firstName;
    // last name of the User
    private String lastName;
    // id number of the User
    private String uuid;
    // md5 hash of the User's pin number
    private byte[] pinHash;
    //email of the user
    private String email;

    private byte[] salt;

    private ArrayList <Account> accounts; // create an arraylist of account
    private ArrayList <Limit> limits; // create an arraylist of limits

    public User(String newfirstName, String newlastName, byte[] newpin, String newuserEmail, Bank theBank, byte[] newsalt) // init a new user
    {
 
        this.firstName = newfirstName; // save the first name
        this.lastName = newlastName; // save the last name
        this.uuid = theBank.getNewUserUUID(); // save the uuid created in the bank
        this.pinHash = newpin; // save the new pin created
        this.email = newuserEmail; // save the email
        this.salt = newsalt; // save the salt created
        this.accounts = new ArrayList<Account>(); // create a new array list of account
        this.limits = new ArrayList<Limit>(); // create a new array list of limit
        
    }

    public User(String[] userInfo)
    {
        this.firstName = userInfo[1]; // set the first name
        this.lastName = userInfo[2]; // set the last name
        this.uuid = userInfo[3]; // set the uuid
        this.email = userInfo[6]; // set the email
        this.accounts = new ArrayList<Account>(); // create a new account array list
        this.limits = new ArrayList<Limit>(); // create a new limit array list
    }

    public String getUUID()
    {
        return this.uuid; // get the uuid
    }

    public byte[] getPinHash()
    {
        return this.pinHash; // get the pin hash
    }

    public String getFirstName()
    {
        return this.firstName; // get the first name
    }

    public String getLastName()
    {
        return this.lastName; // get the last name
    }

    public String getEmail()
    {
        return this.email; // get the email
    }

    public byte[] getSalt()
    {
        return this.salt; // get the salt
    }

    public void addAccount(Account anAccount)
    { 
        this.accounts.add(anAccount); // add an account to the accounts array
    }

    public void deleteAccount(int i)
    {
        this.accounts.remove(i); // delete the account from the account array
    }

    public void addLimit(Limit aLimit)
    {
        this.limits.add(aLimit); // add the limit
    }

    public void updateLocalLimit(int i, double amt)
    {
        this.limits.get(i).setTransferLimit(amt); // set the new transfer limit
        this.limits.get(i).setUpdate_TL(amt); // set the new updated transfer limit
    }

    public void updateOverseasLimit(int i, double amt)
    {
        this.limits.get(i).setOverseasTransferLimit(amt); // set the overseas transfer limit
        this.limits.get(i).setUpdated_Overseas_TL(amt); // set the updated overseas transfer limit
    } 

    public void deleteLimit(int i)
    {
        this.limits.remove(i); // delete from limit array
    }

    public Double getWithdrawLimit(int index)
    {
        return this.limits.get(index).getUpdated_WL(); // get the updated withdraw limit
    }

    public Double getOverseasWithLimit(int index)
    {
        return this.limits.get(index).getUpdated_Overseas_WL(); // get the updated overseas withdraw limit
    }

    public Double findTransferLimit(int index, int choice)
    {
        if(choice == 1)
        {
            return getTransferLimit(index); // get the transfer limit from certain account
        }

        if (choice == 2)
        {
            return getOverseasTransLimit(index); // get the overseas transfer limit from certain account
        }

        return 0.0;
    }

    public Double getTransferLimit(int index)
    {
        return this.limits.get(index).getUpdated_TL(); // get updated transfer limit
    }

    public Double getOverseasTransLimit(int index)
    {
        return this.limits.get(index).getUpdated_Overseas_TL(); // get oupdated verseas transfer limit
    }

    public String printAccountSummary() // print the account summary to be displayed in the home page
    {
        String printSummary = "";
        String setWelcomeText = "Welcome back " + this.getFirstName() + " " + this.getLastName() +"! Here is your summary.\n";
        for(int a = 0; a < this.accounts.size(); a++)
        {
            String temp = a+1 + ": " + this.accounts.get(a).getSummaryLine() + "\n"; // print all the user's account summary
            printSummary += temp;
        }
        return setWelcomeText + printSummary;
    }

    public String printAcctTransHistory(int acctIndex)
    {
        return this.accounts.get(acctIndex).printTransHistory(); // print acct transaction history
    }

    public int numAccounts()
    {
        return this.accounts.size(); // number of account the user have
    }

    public double getAcctBalance(int acctIndex)
    {
        return this.accounts.get(acctIndex).getCurrentBalance(); // get the account balance
    }

    public String getAcctUUID(int acctIndex)
    {
        return this.accounts.get(acctIndex).getAcctUUID(); // get the account uuid 
    }

    public void addAcctTransaction(int acctIndex, double amount, String memo, sqlquery sql, String check, double newLimit)
     {
        // Withdraw / Transfer out
        if(amount < 0)
        {
            sql.transactionData(this.uuid, getAcctUUID(acctIndex), new Transaction().getTimeStamp(), 0, amount, memo); // add transaction data to the transaction table
            this.accounts.get(acctIndex).addTransaction(this.uuid, getAcctUUID(acctIndex), new Transaction().getTimeStamp(), 0, amount, memo); // retrieve the account transaction data 
            double currentBal = sql.getCurrentBalance(getAcctUUID(acctIndex).toString()); // get the current balance of the account 
            double availableBal = sql.getAvailableBalance(getAcctUUID(acctIndex).toString()); // get the available balance of the account
            // Cannot just Bal + amount, need to round 2dp if not infinite precision (0.199999999997) instead of (0.2)
            sql.updateBalance(getAcctUUID(acctIndex), Math.round((currentBal + amount)*100.0)/100.0, Math.round((availableBal + amount)*100.0)/100.0);
            this.accounts.get(acctIndex).setAvailableBalance(amount); // set the new available balance 
            this.accounts.get(acctIndex).setCurrentBalance(amount); // set the new current balance
            if (check == "w")
            {
                this.limits.get(acctIndex).setUpdated_WL(newLimit); // set updated withdraw limit
            }            
        }
        // Deposit
        else // codes and data are similar to above 
        {
            sql.transactionData(this.uuid, getAcctUUID(acctIndex), new Transaction().getTimeStamp(), amount, 0, memo);
            this.accounts.get(acctIndex).addTransaction(this.uuid, getAcctUUID(acctIndex), new Transaction().getTimeStamp(), amount, 0, memo);
            double currentBal = sql.getCurrentBalance(getAcctUUID(acctIndex).toString());
            double availableBal = sql.getAvailableBalance(getAcctUUID(acctIndex).toString());
            sql.updateBalance(getAcctUUID(acctIndex), Math.round((currentBal + amount)*100.0)/100.0, Math.round((availableBal + amount)*100.0)/100.0);
            this.accounts.get(acctIndex).setAvailableBalance(amount);
            this.accounts.get(acctIndex).setCurrentBalance(amount);
            if (check == "w")
            {
                this.limits.get(acctIndex).setUpdated_WL(newLimit);
            }
        }

     }

     // send data from one account to another 
     public void addTransact(String acctIndex, double amount, String memo, sqlquery sql, String loc, int choice, double newLimit, int index)
     {
        String newUUID;
        String acctID;

        if(loc == "to") // set the new account information
        {
            newUUID = sql.getUUID(String.valueOf(acctIndex)); 
            acctID = String.valueOf(acctIndex);
        }
        else
        {
            newUUID = this.uuid;
            acctID = getAcctUUID(Integer.valueOf(acctIndex));
        }


        if(amount < 0) // if amount is less than 0
        {
            sql.transactionData(newUUID, acctID, new Transaction().getTimeStamp(), 0, amount, memo); // add transaction data to database
            this.accounts.get(index).addTransaction(newUUID, acctID, new Transaction().getTimeStamp(), 0, amount, memo); // add transaction to account class transaction array
            double currentBal = sql.getCurrentBalance(acctID); // get current balance
            double availableBal = sql.getAvailableBalance(acctID); // get available balance
            sql.updateBalance(acctID, Math.round((currentBal + amount)*100.0)/100.0, Math.round((availableBal + amount)*100.0)/100.0); // update balance
            this.accounts.get(index).setAvailableBalance(amount); // set the available balance
            this.accounts.get(index).setCurrentBalance(amount); // set the current balance
            setnewLimit(choice, Integer.valueOf(acctIndex), newLimit); // set the limit data into the limit database
        }

        else if (amount >= 0) // if amount is more than equal to 0
        {
            sql.transactionData(newUUID, acctID, new Transaction().getTimeStamp(), amount, 0, memo); // add transaction data to sql
            this.accounts.get(index).addTransaction(newUUID, acctID,new Transaction().getTimeStamp(), amount, 0, memo); // add transaction data to account class transaction array 
            double currentBal = sql.getCurrentBalance(acctID); // get current balance
            double availableBal = sql.getAvailableBalance(acctID); // get available balance
            sql.updateBalance(acctID, currentBal + amount, availableBal + amount); // update balance in sql table 
        }

        else
        {
        }
     }

     public void setnewLimit(int choice, int acctIndex, double newLimit)
     {
        if(choice == 1)
        {
            this.limits.get(acctIndex).setUpdate_TL(newLimit); // update the updated transfer limit
        }
        else if(choice == 2)
        {
            this.limits.get(acctIndex).setUpdated_Overseas_TL(newLimit); // update the update overseas transfer limit
        }
     }
}
