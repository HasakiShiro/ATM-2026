package app;

import java.util.ArrayList;

public class Account {

    private String acctUUID; //account uuid 
    private String UUID; // account 
    private String acctType; // aaccount type
    private double availableBalance; // available balance
    private double currentBalance; // current Balance7

    private ArrayList<Transaction> transactions;

    //initialize using newName and Bank only
    public Account(String newname, Bank theBank)
    {
        this.acctType = newname; // saving the name as account type
        this.acctUUID = theBank.getNewAccountUUID(); // saving the account uuid created by the bank as acctUuid
        this.transactions = new ArrayList<Transaction>(); // create a transaction array in here
    }

    public Account(String newname, Bank theBank, double available, double current, String uuid)
    {
        this.acctType = newname; // saving the name in acctType
        this.acctUUID = theBank.getNewAccountUUID(); // saving the account uuid created by the bank as acctUUid
        this.availableBalance = available; // saving the avaliable balance
        this.currentBalance = current; // save the current baalnce
        this.UUID = uuid; // save the uuid 
        this.transactions = new ArrayList<Transaction>(); // create a transaction array here
    }

    public Account(String[][] accountArr, int i)
    {
        this.acctUUID = accountArr[i][1]; // save the data that was pulled from the sql
        this.UUID = accountArr[i][2]; // save the data that was pulled from the sql
        this.acctType = accountArr[i][3];// save the data that was pulled from the sql
        this.availableBalance = Double.parseDouble(accountArr[i][4]);// save the data that was pulled from the sql
        this.currentBalance = Double.parseDouble(accountArr[i][5]);// save the data that was pulled from the sql
        this.transactions = new ArrayList<Transaction>(); // create a new transaction array here
    }


    public String getAcctUUID()
    {
        return this.acctUUID; // get the account UUID
    }

    public String getUUID()
    {
        return this.UUID; // get the user UUID
    }

    public String getAcctType()
    {
        return this.acctType; // get the account type
    }
    
    public double getAvailableBalance()
    {
        return this.availableBalance; // get the available balance
    }
    public double getCurrentBalance()
    {
        return this.currentBalance; // get the current balance
    }

    public void setCurrentBalance(double amt)
    {
        this.currentBalance += amt; // set the current balance by adding the amount
    }

    public void setAvailableBalance(double amt)
    {
        this.availableBalance += amt; // set the available balance by adding the available balance
    }

    public String getSummaryLine()
    {
        double balance = this.getCurrentBalance();

        return String.format("%s : $%.02f : %s", this.acctUUID, balance, this.acctType); // get the summary line of the account and save it as a String
     
    }

    public double getAvailBalance()
    {
        double currentBalance = this.getCurrentBalance(); // save the current balance in this variable getCurrentBalance
        double pendingBalance = 0; // create a variable name pending balance and set it to 0

        for (Transaction t : this.transactions) // get the transaction aray
        {
            if (t.isPending())
            {
                pendingBalance += t.getAmount(); // add the amount if there is a pending amount
            }
        }

        return currentBalance - pendingBalance; // current balance will display current balance - pending balance
    }

    public void addAcctTransaction(String[][] transactArr, int i)
    {
        Transaction newTrans = new Transaction(transactArr, i); // create a new transaction
        this.transactions.add(newTrans); // and add the transaction 
    }

    public void addTransaction(String UUID, String acctNum, java.util.Date date,double cashin, double cashout, String Memo )
    {
        Transaction newTrans = new Transaction(UUID, acctNum, date, cashin, cashout, Memo); // create a new transaction
        this.transactions.add(newTrans); // and add the transaction
    } 

    public String printTransHistory()
    {
        String printList = ""; 

        for(int t = this.transactions.size()-1; t >= 0; t--) // create a for loop to look through all the transaction
        {
            printList += this.transactions.get(t).getSummaryLine(); // savew the string retrieve in summary line and add it to printlist
            printList += "\n"; // go to new line
        }

        return printList; // return the string
    }

}
