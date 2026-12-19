package buildingblocks.code;

public class EmailNotifier implements Notifier{
    @Override
    public void send(Customer to, String message){
        System.out.println(" Email to " + to.getEmail()  + ": [ " + BANK_NAME + " ] " + message);
    } 
}
