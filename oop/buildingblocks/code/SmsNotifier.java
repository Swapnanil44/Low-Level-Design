package buildingblocks.code;

public class SmsNotifier implements Notifier {
    @Override
    public void send(Customer to, String message){
        System.out.println(" SMS to " + to.getPhone() + ": [ " + BANK_NAME + " ] " + message);
    }
}
