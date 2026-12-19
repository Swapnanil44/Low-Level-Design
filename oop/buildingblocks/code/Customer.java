package buildingblocks.code;

public class Customer {
    private static int totalCustomers = 0;

    private final String name;
    private final String email;
    private final String phone;

    public Customer(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        totalCustomers++;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public static int getTotalCustomers() {
        return totalCustomers;
    }
}
