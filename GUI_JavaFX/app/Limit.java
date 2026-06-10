package app;

public class Limit {
    
    private String account_No;
    private Double transferLimit;
    private Double updated_TL;
    private Double overseasTransferLimit;
    private Double updated_overseas_TL;
    private Double withdrawLimit;
    private Double updated_WL;
    private Double overseasWithdrawLimit;
    private Double updated_overseas_WL;
    private String dateString;
    private String timeString;

    public Limit()
    {
        
    }

    public Limit(String acctNo, double tl, double updated_TL, double overseasTL, double updated_overseasTL, double wl, double updated_wl,
    double overseasWl, double updated_overseasWl, String date, String time ) // init a new limit
    {
        this.account_No = acctNo; // set account number
        this.transferLimit = tl; // set transfer limit
        this.updated_TL = updated_TL; // set updated transfer limit
        this.overseasTransferLimit = overseasTL; // set overtransfer limit
        this.updated_overseas_TL = updated_overseasTL; // set the updated overseas transfer limit
        this.withdrawLimit = wl; // set withdraw limit
        this.updated_WL = updated_wl; // set updated withdraw limit
        this.overseasWithdrawLimit = overseasWl; // set overseas withdraw limit
        this.updated_overseas_WL = updated_overseasWl; // set updated overseas withdraw limit 
        this.dateString = date; // set date string
        this.timeString = time; // set time string
    }
 
    public Limit(String[] arr) // retrieve array and set all the details
    {
        this.account_No = arr[1];
        this.transferLimit = Double.parseDouble(arr[2]);
        this.updated_TL = Double.parseDouble(arr[3]);
        this.overseasTransferLimit = Double.parseDouble(arr[4]);
        this.updated_overseas_TL = Double.parseDouble(arr[5]);
        this.withdrawLimit = Double.parseDouble(arr[6]);
        this.updated_WL = Double.parseDouble(arr[7]);
        this.overseasWithdrawLimit = Double.parseDouble(arr[8]);
        this.updated_overseas_WL = Double.parseDouble(arr[9]);
        this.dateString = arr[10];
        this.timeString = arr[11];
    }

    public String getAcctNo()
    {
        return this.account_No; // get the account No
    }

    public Double getTransferLimit()
    {
        return this.transferLimit; // get the transfer limit
    }

    public void setTransferLimit(double limit)
    {
        this.transferLimit = limit; // set transfer limit
    }

    public Double getUpdated_TL()
    {
        return this.updated_TL; //get the updated transfer limit
    }

    public void setUpdate_TL(double amt)
    {
        this.updated_TL = amt; // set update transfer limit
    }

    public Double getOverseasTransferLimit()
    {
        return this.overseasTransferLimit; // set overseas transfer limit
    }

    public void setOverseasTransferLimit(double limit)
    {
        this.overseasTransferLimit = limit; // get overseas transfer limit
    }

    public Double getUpdated_Overseas_TL()
    {
        return this.updated_overseas_TL; // get updated overseas transfer limit
    } 

    public void setUpdated_Overseas_TL(double amt)
    {
        this.updated_overseas_TL = amt; // set updated overseas transfer limit
    }

    public Double getWithdrawLimit()
    {
        return this.withdrawLimit; // get wtihdraw lmit
    }
    public Double getUpdated_WL()
    {
        return this.updated_WL; // get updated withdraw limig
    } 

    public void setUpdated_WL(double amt)
    {
        this.updated_WL = amt; // set updated withdraw limit
    }

    public Double getOverseasWithdrawLimit()
    {
        return this.overseasWithdrawLimit; // get overseas withdraw limit
    }
    public Double getUpdated_Overseas_WL()
    { 
        return this.updated_overseas_WL; // get updated overseas withdraw limit
    }

    public void setUpdated_Overseas_WL(double amt)
    {
        this.updated_overseas_WL = amt; // set updated overseas withdraw limit
    }
    public String getDateString()
    {
        return this.dateString; // get date
    } 
    public String getTimeString()
    {
        return this.timeString; // get time
    }
}
