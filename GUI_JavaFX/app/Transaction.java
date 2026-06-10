package app;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Transaction {

    // amount of this transaction
    private double amount;
    // time and date of this transaction
    private Date timestamp;
    // a memo for this transaction
    private String memo;
    // account in which the transaction was performed
    private Account inAccount;

    private boolean isPending;


    private String uuid;
    private String AcctNumber;
    private Double cashIn;
    private Double cashOut;
    private String timeString;


    public Transaction()
    {
        this.timestamp = new Date(); // init a new transaction 
    }

    public Transaction(double amount, Account inAccount) // init a new transaction
    {
        this.amount = amount;
        this.inAccount = inAccount;
        this.timestamp = new Date();
        this.memo = "";
        
    }

    // create a new transaction
    public Transaction(double amount, String memo, Account inAccount)
    {
        //call the two org constructor first
        this(amount, inAccount);
        // set the memo
        this.memo = memo;
        this.isPending = true;
    }

    public Transaction(String[][] transactArr, int i) // create a new transaction
    {
        this.uuid = transactArr[i][2];
        this.AcctNumber = transactArr[i][3];
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            this.timestamp = dateFormat.parse(transactArr[i][4]);
        } catch (ParseException e) {
            this.timestamp = null;
            e.printStackTrace();
        }
        this.cashIn = Double.valueOf(transactArr[i][5]);
        this.cashOut = Double.valueOf(transactArr[i][6]);
        this.memo = transactArr[i][7];
    }

    public Transaction(String UUID, String acctNum, java.util.Date date ,double cashin, double cashout, String Memo) // create a new transaction 
    {
        this.uuid = UUID;
        this.AcctNumber = acctNum;
        this.cashIn = cashin;
        this.cashOut = cashout;
        this.memo = Memo;
        this.timestamp =  date;

    }

    public double getAmount()
    {
        return this.amount; // get amount
    }

    //get a string summarization of the account transaction 
    public String getSummaryLine()
    {
        if(this.cashIn >= 0 && this.cashOut >= 0)
        {
            return String.format("%s : $%.2f : %s", this.timestamp.toString(), this.cashIn, this.memo); // print the transaction into a summary line
        }
        else
        {
            return String.format("%s : $(%.2f) : %s", this.timestamp.toString(), this.cashOut, this.memo); // print the transaction into a summary line
        }

    }

    public Date getTimeStamp()
    {
        return this.timestamp; // get the timestamp
    } 

    public String getMemo()
    {
        return this.memo; // get the memo
    }

     // return true if it is pending and not been cleared yet
    public boolean isPending() 
    {
        return this.isPending;
    }

    // mark the transaction as cleared after it has been processed
    public void setAsCleared() 
    {
        this.isPending = false;
    }

    

    
}
