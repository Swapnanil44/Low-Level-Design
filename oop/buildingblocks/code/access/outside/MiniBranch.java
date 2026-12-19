package buildingblocks.code.access.outside;

import buildingblocks.code.access.bank.Branch;

public class MiniBranch extends Branch {
    void report(Branch other) {
        System.out.println(ifsc);                // OK public
        System.out.println(cashLimit);           // OK protected, through inheritance (this)
        // System.out.println(other.cashLimit);  // ERROR! not through a parent-type reference
        // System.out.println(staffCount);       // ERROR default
    }
}
