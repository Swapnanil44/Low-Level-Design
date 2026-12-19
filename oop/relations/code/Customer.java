package relations.code;

public class Customer {
    private final String name;
    private String phone;

    public Customer(String name, String phone){
        this.name = name;
        this.phone = phone;
    }

    public String getName(){
        return name;
    }

    public String getPhone(){
        return phone;
    }

    public void changePhone(String newPhone){
        this.phone = newPhone;
    }

    @Override
    public String toString(){
        return name;
    }
}
