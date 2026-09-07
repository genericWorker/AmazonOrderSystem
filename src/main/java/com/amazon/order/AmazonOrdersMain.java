package com.amazon.order;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class AmazonOrdersMain {

    private List<Product> productCatalog = new ArrayList<>();

    private List<Customer> customers = new ArrayList<>();

    public void populateProductList() {
        // Tech Category
        productCatalog.add(new Product("TECH-001",
                "Echo Dot (5th Gen) - Deep Sea Blue",
                49.99,
                Condition.New,
                "images/TECH-001.jpg",
                "Amazon.com",
                "Other"));

        // Kitchen Category
        productCatalog.add(new Product("KITCH-042",
                "Instant Pot Duo 7-in-1 Electric Pressure Cooker",
                89.00,
                Condition.Reconditioned,
                "instant_pot_7in1.png",
                "Amazon.com",
                "Other"));

        // Gaming Category
        productCatalog.add(new Product("GAME-777",
                "Wireless Controller for PS5 - Galactic Purple",
                74.99,
                Condition.New,
                "ps5_controller_purple.webp",
                "Amazon.com",
                "Other"
        ));

        // Home Office
        productCatalog.add(new Product("OFFICE-101",
                "Ergonomic Mesh Office Chair with Lumbar Support",
                129.50,
                Condition.Used,
                "images/OFFICE-101.jpg",
                "Amazon.com",
                "Other"));

        // Outdoor
        productCatalog.add(new Product("OUT-505",
                "Solar Powered Path Lights (Set of 6)",
                35.25,
                Condition.New,
                "solar_lights_pathway.png",
                "Amazon.com",
                "Other"));

        System.out.println("\nSuccessfully loaded " + productCatalog.size() + " products into the catalog.");
    }

    public void populateCustomers() {
        // Customer 1: Standard (Billing and Shipping are the same)
        Address davisBilling = new Address("1298 Hares Hill Road", "Kimberton", "PA", "19442", "United States");
        //  Billing and Shipping Address the same
        customers.add(new Customer("CUS-221", "Michael Davis", "m.whitehead483@gmail.com","+1-484-923-0320",  davisBilling, davisBilling));

        // Customer 2: Gift Giver (Billing and Shipping are different)
        Address simpsonBilling = new Address("742 Evergreen Terrace", "Springfield", "IL", "62704", "United States");
        Address simpsonShipping = new Address("100 Universal City Plaza", "Universal City", "CA", "91608", "United States");
        customers.add(new Customer("CUS-007", "Marge Simpson", "Marge@simpsons.io", "+1-904-222-3141", simpsonBilling, simpsonShipping));

        // Customer 3: International User
        Address holmesBillling = new Address("221B Baker Street", "London", "UK", "NW1 6XE", "United Kingdom");
        customers.add(new Customer("CUS-999", "Sherlock Holmes","sholemes@sherlock.uk", "44-902-334-527",  holmesBillling, holmesBillling));

        System.out.println("Customer database populated: " + customers.size() + " records loaded.");
    }

    // Lookup Product by Description (or ID)
    public Product findProductByName(String partialName) {
        for (Product p : productCatalog) {
            if (p.getDescription().toLowerCase().contains(partialName.toLowerCase())) {
                return p;
            }
        }
        System.out.println("Warning: Product '" + partialName + "' not found.");
        return null;
    }

    // Lookup Customer by Name
    public Customer findCustomerByName(String name) {
        for (Customer c : customers) {
            if (c.getCustomerName().equalsIgnoreCase(name)) {
                return c;
            }
        }
        System.out.println("Warning: Customer '" + name + "' not found.");
        return null;
    }


    // Use only for order testing
    public void createTestOrder() {
        // 1. Pick a customer and products from our populated lists
        Customer buyer = findCustomerByName("Michael Davis");
        Product chair = findProductByName("Ergonomic Mesh Office Chair"); // Chair
        Product gadget = findProductByName("Echo Dot"); // Echo Dot
        // 2. Create the line items
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(gadget, 2)); // Buying two
        items.add(new OrderItem(chair, 1)); // Buying two
        // 3. Create the Order
        Order myOrder = new Order("114-4625135", buyer, items, 5.99);

        // 4. Attach Payment and Shipment
        myOrder.addPayment(new Payment(Payment.PaymentType.CREDIT_CARD, "1234567890123456", "Amazon Visa", 275.00));
        myOrder.addPayment(new Payment(Payment.PaymentType.GIFT_CARD, "na", "Amazon Gift Card", 50.00));
        myOrder.addPayment(new Payment(Payment.PaymentType.REWARD_POINTS, "na", "Amazon Rewards", 27.53));

        myOrder.setShipment(new Shipment("1Z3Y67380", "UPS", Shipment.ShipmentSpeed.TWO_DAY, myOrder.getEstimatedDeliveryDate()));

        // 5. Print the result
        ReceiptService receipt = new ReceiptService();
        receipt.printInvoice(myOrder);
    }

    public void simulateOrderLifecycle() {
        ReceiptService service = new ReceiptService();
        Scanner scanner = new Scanner(System.in);
        System.out.println("\nStarting customer authentication process:");

        System.out.print("Enter customer name: ");
        String customerName = scanner.nextLine();

        // --- STAGE 1: PLACEMENT (Day 0) ---
        Customer buyer = findCustomerByName(customerName);
        if (buyer == null) {
            System.out.println("Cannot process order.  Customer not found...");
            return;
        }
        System.out.println("Login successful for customer: <" + customerName + ">\n");

        //  setting up order
        Product echo = findProductByName("Echo Dot");
        Product chair = findProductByName("Ergonomic Mesh Office Chair");
        List<OrderItem> cart = new ArrayList<>();
        cart.add(new OrderItem(echo, 1));
        cart.add(new OrderItem(chair, 2));

        // Order starts as PENDING
        Order myOrder = new Order("114-4373821", buyer, cart, 15.00);
        service.sendOrderStatus(myOrder);

        System.out.println(">>> STEP 1: ORDER PLACEMENT");
        // Send order confirmation
        service.sendOrderConfirmationEmail(myOrder);

        // --- STAGE 2: WAREHOUSE PROCESSING (Day 1-2) ---
        System.out.println("...2 Days Pass: Items are being sourced ...\n");
        myOrder.setOrderStatus(Order.OrderStatus.PROCESSING);
        System.out.println(">>> STEP 2: WAREHOUSE PROCESSING");
        System.out.println("Status Updated: " + myOrder.getOrderStatus() + "\n");

        // --- STAGE 3: SHIPPING & CHARGING (Day 3) ---
        // Create shipment with initial estimate
        Shipment ups = new Shipment("1Z3Y67380", "UPS", Shipment.ShipmentSpeed.TWO_DAY, myOrder.getEstimatedDeliveryDate());
        ups.setStatus(Shipment.Status.SHIPPED);

        // Attach details to order
        myOrder.setShipment(ups);
        myOrder.addPayment(new Payment(Payment.PaymentType.GIFT_CARD, "12345674444678", "Amazon Gift Card",50.00));
        myOrder.addPayment(new Payment(Payment.PaymentType.REWARD_POINTS, "na", "Amazon Rewards",27.53));
        myOrder.addPayment(new Payment(Payment.PaymentType.CREDIT_CARD, "1234567812345678", "Amazon Visa", myOrder.calculateGrandTotal()));
        myOrder.setOrderStatus(Order.OrderStatus.SHIPPED);

        System.out.println(">>> STEP 3: ITEM SHIPPED & PAYMENT CHARGED");
        service.sendShipmentUpdate(myOrder);
        service.printInvoice(myOrder);


        //  Send order delay notification

        // --- STAGE 4: CARRIER DELAY (Day 4) ---
        System.out.println("\n>>> STEP 4: CARRIER TRANSIT UPDATE (DELAY ENCOUNTERED)");

        // Capture old date, then update to 3 days later
        LocalDateTime originalEstimate = myOrder.getShipment().getExpectedArrival();
        LocalDateTime delayedDate = originalEstimate.plusDays(3);
        myOrder.getShipment().setExpectedArrival(delayedDate);

        // Send specific delay alert
        service.sendDelayNotification(myOrder, originalEstimate);

        // --- STAGE 5: FINAL DELIVERY (Day 7) ---
        System.out.println("... Package travels through carrier network ...\n");

        // Update state to Delivered
        myOrder.getShipment().setStatus(Shipment.Status.DELIVERED);
        myOrder.getShipment().setDeliveryDate(LocalDateTime.now());
        myOrder.setOrderStatus(Order.OrderStatus.DELIVERED);

        System.out.println(">>> STEP 5: FINAL DELIVERY");
        service.sendDeliveryNotification(myOrder);
        service.generatePdfInvoice(myOrder);
    }


    public static void main(String[] args) {
        AmazonOrdersMain main = new AmazonOrdersMain();
        main.populateProductList();
        main.populateCustomers();
       // main.createTestOrder();
        main.simulateOrderLifecycle();
    }
}
