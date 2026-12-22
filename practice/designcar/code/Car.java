package designcar.code;

// Implement class Car

// Implement class Car

class Car {
    private final String brand;
    private final String model;
    private int speed;

    public Car(String brand, String model) {
        this.brand = brand;
        this.model = model;
        this.speed = 0;
    }

    public int accelerate(int amount) {
        speed += amount;
        return speed;
    }   

    public int brake(int amount) {
        if(amount >= speed){
            speed = 0;
            return speed;
        }
        speed -= amount;
        return speed;
    }

    public int getSpeed() {
        return speed;
    }

    public String describe() {
        return brand + " " + model + " at " + speed + " km/h";
    }

}

/**
 * Your Car object will be instantiated and called as such:
 * Car obj = new Car(brand, model);
 * int param_1 = obj.accelerate(amount);
 * int param_2 = obj.brake(amount);
 * int param_3 = obj.getSpeed();
 * String param_4 = obj.describe();
 */
