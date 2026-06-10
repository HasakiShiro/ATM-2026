package app;

public class callClass { // used singleton to pass data between screens

    private sqlquery sql; // create variable for class sqlquery.java
    private Bank theBank; // create variable for class Bank.java
    private ATM curAtm; // create variable for class ATM.java
    private sha256 hashing; // create variable for class sha256.java
    private User currUser; // create variable for class User.java
    private Account currAccount; // create variable for class Account.java
    private Limit limit; // create variable for class Limit.java
    private EmailOTP email; // create variable for class EmailOTP.java

    private final static callClass INSTANCE = new callClass(); // create a new instance of the class

    private callClass() {
    } // constructor

    public static callClass getInstance() // get instance of CallClass.java
    {
        return INSTANCE; // return the current instance
    }

    public void setSql(sqlquery Sql) // set Sql
    {
        this.sql = Sql; // set sql
    }

    public sqlquery getSQL() // get sql
    {
        return this.sql; // get sql
    }

    public void setBank(Bank bank) // set theBank
    {
        this.theBank = bank; // set bank
    }

    public Bank getBank() // get theBank
    {
        return this.theBank; // get bank
    }

    public void setATM(ATM atm) // set curAtm
    {
        this.curAtm = atm; // set atm
    }

    public ATM getATM() // get curAtm
    {
        return this.curAtm; // get atm
    }

    public void setHashing(sha256 sha) // set hashing
    {
        this.hashing = sha; // set hashing
    }

    public sha256 getHashing() // get hashing
    {
        return this.hashing; // get hashing
    }

    public void setUser(User user) // set currUser
    {
        this.currUser = user; // set iser
    }

    public User getUser() // get currUser
    {
        return this.currUser; // get user
    }

    public void setAccount(Account acct) // set currAccount
    {
        this.currAccount = acct; // set account
    }

    public Account getAccount() // get currAccount
    {
        return this.currAccount; // get account
    }

    public void setLimit(Limit Limit) // set limit
    {
        this.limit = Limit; // set limi
    }

    public Limit getLimit() // get limit
    {
        return this.limit; // get limit
    }

    public void setEmailOTP(EmailOTP Email) // set email
    {
        this.email = Email; // set email otp
    }

    public EmailOTP getEmailOTP() // get email
    {
        return this.email; // get email otp
    }
}
