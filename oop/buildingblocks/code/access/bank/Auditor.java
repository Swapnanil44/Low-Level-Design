package buildingblocks.code.access.bank;

public class Auditor {
    void audit(Branch b) {
        System.out.println(b.ifsc);              // OK public
        System.out.println(b.cashLimit);         // OK protected (same package)
        System.out.println(b.staffCount);        // OK default  (same package)
        // System.out.println(b.vaultCode);      // ERROR private
    }
}