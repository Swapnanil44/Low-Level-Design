package buildingblocks.code.access.bank;

public class Branch {
    public    String ifsc       = "OOPB0001234"; // everyone
    protected double cashLimit  = 500000;        // same package + subclasses
              int    staffCount = 12;            // (default) same package only
    private   String vaultCode  = "7391";        // this class only
}
