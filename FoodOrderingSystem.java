package foodorderingsystem;

// This program lets the user add, update, delete, order and save food items using file handling (.txt files).

import java.io.*;
import java.util.Scanner;

// Class for normal food items
class FoodItem {
    private int id;
    private String name;
    private double price;

    public FoodItem(int id, String name, double price){
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public FoodItem(){
    }

    public int getId(){
        return id;
    }

    public void setId(int id){
        this.id = id;
    }

    public String getName(){
        return name;
    }

    public void setName(String name){
        this.name = name;
    }

    public double getPrice(){
        return price;
    }

    public void setPrice(double price){
        this.price = price;
    }

    public void showInfo(){
        System.out.println(id + " - " + name + " ($" + price + ")");
    }
}

// Class for special food items which have discount
class SpecialFoodItem extends FoodItem {
    private double discount;

    public SpecialFoodItem(int id, String name, double price, double discount){
        super(id, name, price);
        this.discount = discount;
    }

    public double getDiscount(){
        return discount;
    }

    public void setDiscount(double discount){
        this.discount = discount;
    }

    @Override
    public void showInfo(){
        System.out.println(getId() + " - " + getName() + " ($" + getPrice() + ") - discount " + discount + "%");
    }
}

public class FoodOrderingSystem {

    static Scanner sc = new Scanner(System.in);
    static FoodItem[] menu = new FoodItem[50];
    static int count = 0;

    public static void main(String[] args) {

        // loads the existing data from .txt file if exists
        loadMenuFromFile();
        while(true){
            System.out.println("\n-----FOOD ORDERING SYSTEM -----");
            System.out.println("1. Add Food Item");
            System.out.println("2. Show All Food Items");
            System.out.println("3. Update Food Item");
            System.out.println("4. Delete Food Item");
            System.out.println("5. Take Order");
            System.out.println("6. Generate Report");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            // takes input from the user
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } 
            catch(Exception e){
                System.out.println("Please enter valid number!");
                continue;
            }

            if(choice == 7){
                saveMenuToFile();
                System.out.println("Program ended. Menu is saved.");
                break;
            }

            switch (choice) {
                case 1:
                    addFoodItem();
                    break;
                    
                case 2:
                    showAllFood();
                    break;

                case 3:
                    updateFoodItem();
                    break;

                case 4:
                    deleteFoodItem();
                    break;

                case 5:
                    takeOrder();
                    break;

                case 6:
                    generateReport();
                    break;

                default:
                    System.out.println("Invalid choice, try again.");
                    break;
            }

        }
    }

    // This function is used to add new food item in our system 
    public static void addFoodItem(){
        System.out.println("---- Add New Food ----");
        try{
            System.out.print("Enter ID: ");
            int id = Integer.parseInt(sc.nextLine());
            System.out.print("Enter Food Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Price: ");
            double price = Double.parseDouble(sc.nextLine());

            System.out.print("Is this special item? (y/n): ");
            String ans = sc.nextLine();

            if(ans.equalsIgnoreCase("y")){
                System.out.print("Enter discount percentage: ");
                double disc = Double.parseDouble(sc.nextLine());
                menu[count++] = new SpecialFoodItem(id, name, price, disc);
            } 
            else {
                menu[count++] = new FoodItem(id, name, price);
            }

            System.out.println("Food added successfully!");
        }
        catch(Exception e){
            System.out.println("Error while adding food.");
        }
    }

    // This functions shows all food items stored in array
    public static void showAllFood(){
        System.out.println("---- All Food Items ----");
        if(count == 0){
            System.out.println("No food items yet.");
            return;
        }
        for(int i=0;i<count;i++){
            menu[i].showInfo(); // Outputs the info of each food item
        }
    }

    // update food details using id
    public static void updateFoodItem(){
        System.out.println("---- Update Food ----");
        System.out.print("Enter ID: ");
        int id = Integer.parseInt(sc.nextLine());
        boolean found = false;

        for(int i=0;i<count;i++){
            if(menu[i].getId()==id){
                found = true;
                System.out.print("Enter new name: ");
                menu[i].setName(sc.nextLine());
                System.out.print("Enter new price: ");
                menu[i].setPrice(Double.parseDouble(sc.nextLine()));
                System.out.println("Food updated!");
                break;
            }
        }
        if(!found){
            System.out.println("Food not found!");
        }
    }

    // delete food using id
    public static void deleteFoodItem(){
        System.out.println("---- Delete Food ----");
        System.out.print("Enter ID: ");
        int id = Integer.parseInt(sc.nextLine());
        boolean found = false;

        for(int i=0;i<count;i++){
            if(menu[i].getId()==id){
                found = true;
                for(int j=i;j<count-1;j++){
                    menu[j] = menu[j+1];
                }
                count--;
                System.out.println("Food deleted!");
                break;
            }
        }
        if(!found){
            System.out.println("Food not found!");
        }
    }

    // simple order taking function
    public static void takeOrder(){
        System.out.println("---- Take Order ----");
        if(count == 0){
            System.out.println("No food items to order.");
            return;
        }

        double grandTotal = 0; 
        while(true){
            showAllFood();

            System.out.print("Enter food ID to order (or 0 to finish): ");
            int id = Integer.parseInt(sc.nextLine());

            //user wants to stop ordering
            if(id == 0){
                break;
            }
            FoodItem selected = null;
            for(int i=0;i<count;i++){
                if(menu[i].getId() == id){
                    selected = menu[i];
                    break;
                }
            }
            if(selected == null){
                System.out.println("Food not found!");
                continue;
            }

            System.out.print("Enter quantity: ");
            int qty = Integer.parseInt(sc.nextLine());

            double price = selected.getPrice();

            // check if it’s a special food with discount
            if(selected instanceof SpecialFoodItem){
                double discount = ((SpecialFoodItem) selected).getDiscount();
                double discountAmount = price * (discount / 100);
                price = price - discountAmount;
            }

            double total = price * qty;
            grandTotal += total;
            System.out.println("Added " + qty + " x " + selected.getName() + " to order. Subtotal: $" + total);
        }

        System.out.println("--------------------------");
        System.out.println("Total Amount: $" + grandTotal);
        System.out.println("Thank you for your order!");
    }


    // save all food data to file
    public static void saveMenuToFile(){
        try (FileWriter fw = new FileWriter("menu.txt")) {
            for(int i=0;i<count;i++){
                fw.write(menu[i].getId() + "," + menu[i].getName() + "," + menu[i].getPrice() + "\n");
            }
        } 
        catch(Exception e){
            System.out.println("Error saving menu.");
        }
    }

    // read food data from file when program starts
    public static void loadMenuFromFile(){
        File file = new File("menu.txt");
        if(!file.exists()){
            return;
        } 

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while((line = br.readLine()) != null){
                String[] p = line.split(",");
                if(p.length == 3){
                    menu[count++] = new FoodItem(Integer.parseInt(p[0]), p[1], Double.parseDouble(p[2]));
                }
            }
        } 
        catch(Exception e){
            System.out.println("Error when reading file.");
        }
    }

    // create report file 
    public static void generateReport(){
        System.out.println("---- Generating Report ----");
        try (FileWriter fw = new FileWriter("report.txt")) {
            fw.write("Food Report\n");
            fw.write("------------------\n");
            for(int i=0;i<count;i++){
                fw.write(menu[i].getId() + " - " + menu[i].getName() + " - $" + menu[i].getPrice() + "\n");
            }
            fw.write("------------------\n");
            fw.write("Total food items: " + count);
            System.out.println("Report generated in report.txt");
        } 
        catch(Exception e){
            System.out.println("Something went wrong while writing report.");
        }
    }
}
