package buildingblocks.code.access.outside;

import buildingblocks.code.access.bank.Branch;

public class Visitor {
    void look(Branch b) {
        System.out.println(b.ifsc);              // OK public
        // System.out.println(b.cashLimit);      // ERROR protected
        // System.out.println(b.staffCount);     // ERROR default
        // System.out.println(b.vaultCode);      // ERROR private
    }
}

