package com.amazon.order;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.awt.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class ReceiptService {
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
    private final DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("h:mm a");

    // FORMAL EMAIL FORMATTING
    public void sendOrderConfirmationEmail(Order order) {
        Customer c = order.getCustomer();
        System.out.println("\n--------------------------------------------------");
        System.out.println("✉️  EMAIL TO: " + c.getEmail());
        System.out.println("SUBJECT: Order Confirmation - #" + order.getOrderNumber());
        System.out.println("--------------------------------------------------");
        System.out.println("Hello " + c.getCustomerName() + ",");
        System.out.println("We've received your order! We'll notify you when it ships.");
        System.out.println("Initial Est. Delivery: " + order.getEstimatedDeliveryDate().format(dateFormat));
        System.out.println("--------------------------------------------------\n");
    }

    public void sendOrderStatus(Order order) {
        Customer c = order.getCustomer();
        Order.OrderStatus status = order.getOrderStatus();

        System.out.println("\n--- [AMAZON NOTIFICATION] ---");
        System.out.println("To: " + c.getEmail());

        // Using a switch statement to vary the message based on status
        switch (status) {
            case PENDING:
                System.out.println("Status: We've received your order and are verifying payment.");
                break;
            case PROCESSING:
                System.out.println("Status: Great news! Your order is being packed at our fulfillment center.");
                break;
            case SHIPPED:
                System.out.println("Status: Your package is on its way!");
                break;
            case DELIVERED:
                System.out.println("Status: Delivered. Enjoy your purchase!");
                order.getShipment().setDeliveryDate(LocalDateTime.now());
                break;
            default:
                System.out.println("Status Update: " + status);
        }
        System.out.println("-----------------------------\n");
    }



    // BRIEF TEXT MESSAGE FORMATTING
    public void sendShipmentUpdate(Order order) {
        Customer c = order.getCustomer();
        Shipment s = order.getShipment();

        if (s == null) {
            System.out.println("SYSTEM ERROR: Cannot send update for null shipment.");
            return;
        }

        System.out.println("📱 SMS TO: " + c.getMobilePhone());
        System.out.println("[AMAZON] Your order #" + order.getOrderNumber() + " has shipped via " + s.getCarrier() + "!");
        System.out.println("Track here: " + s.getTrackingNumber());
        System.out.println();
    }

    public void sendDeliveryNotification(Order order) {
        Customer c = order.getCustomer();
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        order.getShipment().setStatus(Shipment.Status.DELIVERED);

        System.out.println("📱 SMS TO: " + c.getMobilePhone());
        System.out.println("[AMAZON] DELIVERED at " + now.format(timeFormat) + ". Your package is at the front door.");
    }

    /**
     * Notifies the customer of a change in delivery schedule.
     * @param order The order being delayed
     * @param oldDate The previously promised date (to show the comparison)
     */
    public void sendDelayNotification(Order order, LocalDateTime oldDate) {
        Customer c = order.getCustomer();
        Shipment s = order.getShipment();

        // Defensive check: Can't notify about a shipment that doesn't exist
        if (s == null) return;

        System.out.println("📱 SMS TO: " + c.getMobilePhone());
        System.out.println("--------------------------------------------------");
        System.out.println("[AMAZON ALERT] Delay for Order #" + order.getOrderNumber());
        System.out.println("Status: Transit delay due to carrier logistics.");

        // Show the "Before and After"
        System.out.println("WAS: " + oldDate.format(dateFormat));
        System.out.println("NOW: " + s.getExpectedArrival().format(dateFormat));

        System.out.println("Check your email for more details.");
        System.out.println("--------------------------------------------------\n");
    }

    public void printInvoice(Order order) {
        Customer c = order.getCustomer();
        ArrayList<Payment> payments = order.getPayments();

        System.out.println("\n==================================================");
        System.out.println("                 AMAZON INVOICE                   ");
        System.out.println("==================================================");

        // Header Info
        System.out.println("Order Number: " + order.getOrderNumber());
        System.out.println("Order Date:   " + order.getOrderDate().format(dateFormat));
        System.out.println("Status:       " + order.getOrderStatus());
        System.out.println("--------------------------------------------------");

        // Customer Info
        System.out.println("SOLD TO:");
        System.out.println(c.getCustomerName());
        System.out.println(c.getEmail());
        System.out.println(c.getShippingAddress().getFormattedAddress());
        System.out.println("-------------------------------------------------------------------------");

        // Line Items
        System.out.printf("%-50s %-5s %-10s\n", "ITEM", "QTY", "TOTAL");
        for (OrderItem item : order.getOrderItems()) {
            System.out.printf("%-50s %-5s $%-10.2f\n",
                    item.getProduct().getDescription(),
                    item.getQuantity(),
                    item.calculateItemTotal());
        }

        System.out.println("--------------------------------------------------------------------");

        // Totals
        System.out.printf("%-56s $%-10.2f\n", "Shipping & Handling:" , order.getShippingCost());
        System.out.printf("%-56s $%-10.2f\n", "Total before Tax: ", order.calculateSubtotal() );
        System.out.printf("%-56s $%-10.2f\n", "Estimated tax: ", order.calculateTax() );
        System.out.println("-------------------------------------------------------------------");

        // Payment Info

         /*   if (p.getType() == Payment.PaymentType.CREDIT_CARD) {
                System.out.println("PAID: " + p.getIssuer() + " (" + p.getMaskedAccountNumber() + ")");
            } else {
                System.out.println("PAYMENT STATUS: PENDING");
            }
        }*/
        printPayments(order);

        System.out.println("===================================================================\n");
    }


    private void printPayments(Order order)  {
        ArrayList<Payment> payments = order.getPayments();
          if (payments.size() == 0) {
              System.out.println("PAYMENT STATUS: PENDING");
              return;
          }
        double discounts=0.0;
        for (Payment p: payments) {
            switch (p.getType()) {
          //      case (Payment.PaymentType.CREDIT_CARD):
          //          System.out.printf("%-10s %s (%s) Payment:             $%-10.2f\n", "Prime Visa:",   p.getIssuer(),  p.getMaskedAccountNumber(),   p.getPaymentAmount());
          //          break;
                case (Payment.PaymentType.GIFT_CARD):
                    System.out.printf("%-56s %-6.2f\n","Gift Card Amount:", p.getPaymentAmount()* (-1) );
                    discounts += p.getPaymentAmount();
                    break;
                case (Payment.PaymentType.REWARD_POINTS):
                    System.out.printf("%-56s %-6.2f\n", "Rewards Points Amount:", p.getPaymentAmount()* (-1));
                    discounts += p.getPaymentAmount();
                    break;
            }
        }
        System.out.printf("%-56s $%-10.2f\n" ,"Payments after discounts: ",order.calculateGrandTotal());



        /*    if (p.getType() == Payment.PaymentType.CREDIT_CARD) {
                System.out.println("PAID: " + p.getIssuer() + " (" + p.getMaskedAccountNumber() + ")");
            } else {
                */
          //  }
    }

    private void drawRightAlignedString(PDPageContentStream contentStream, PDFont font, int fontSize, String text, float xRight, float y) throws IOException {
        float stringWidth = font.getStringWidth(text) * fontSize / 1000f;
        contentStream.beginText();
        contentStream.setFont(font, fontSize);
        contentStream.newLineAtOffset(xRight - stringWidth, y);
        contentStream.showText(text);
        contentStream.endText();
    }

    public void generatePdfInvoicStartere(Order order) {
        String fileName = "Invoice_" + order.getOrderNumber() + ".pdf";
        Customer c = order.getCustomer();
        ArrayList<Payment> payments = order.getPayments();
        Shipment s = order.getShipment();

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            PDPageContentStream contentStream = new PDPageContentStream(document, page);

            // --- SECTION 1: TOP ORDER SUMMARY BAR ---
            contentStream.addRect(50, 730, 500, 50);
            contentStream.stroke();
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
            contentStream.newLineAtOffset(60, 760);
            contentStream.showText("Order Summary");
            contentStream.setFont(PDType1Font.HELVETICA, 9);
            contentStream.newLineAtOffset(0, -15);
            contentStream.showText("Order placed: " + order.getOrderDate().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
            contentStream.newLineAtOffset(200, 0);
            contentStream.showText("Order # " + order.getOrderNumber());
            contentStream.endText();

            // --- SECTION 2: SHIP TO, PAYMENT, & TOTALS ---
            int box2Y = 600;
            int box2Height = 120;
            contentStream.addRect(50, box2Y, 500, box2Height);
            contentStream.stroke();

            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 9);
            contentStream.newLineAtOffset(60, box2Y + 105);
            contentStream.showText("Ship to");
            contentStream.newLineAtOffset(160, 0);
            contentStream.showText("Payment method");
            contentStream.newLineAtOffset(160, 0);
            contentStream.showText("Order Summary");
            contentStream.endText();

            // 2A. Address Column
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 8);
            contentStream.setLeading(10f);
            contentStream.newLineAtOffset(60, box2Y + 90);
            contentStream.showText(c.getCustomerName());
            for (String line : c.getShippingAddress().getFormattedAddress().split("\n")) {
                contentStream.newLine();
                contentStream.showText(line);
            }
            contentStream.endText();

            // 2B. Payment Column
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 8);
            contentStream.setLeading(11f);
            contentStream.newLineAtOffset(220, box2Y + 90);
            for (Payment p : payments) {
                Payment.PaymentType type = p.getType();

                // 1. Check if it's a standard payment (Visa, MC, etc.)
                // and NOT the deduction types (Gift Card/Reward Points)
                if (type != Payment.PaymentType.GIFT_CARD && type != Payment.PaymentType.REWARD_POINTS) {

                    String issuer = p.getIssuer(); // e.g., "Amazon Rewards Visa"
                    String accountNum = p.getMaskedAccountNumber();
                    String lastFour = "****";

                    // 2. Safe substring logic for the account number
                    if (accountNum != null && accountNum.length() >= 4) {
                        lastFour = accountNum.substring(accountNum.length() - 4);
                    }

                    contentStream.showText(issuer + " ending in " + lastFour);
                    contentStream.newLine();
                }
            }
            contentStream.endText();

            // 2C. Totals Column (Labels & Right-Aligned Prices)
            float labelX = 380;
            float valueRightX = 540; // Right margin for amounts
            float currentLineY = box2Y + 90;
            float leading = 11f;

            // Draw Labels
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 8);
            contentStream.setLeading(leading);
            contentStream.newLineAtOffset(labelX, currentLineY);
            contentStream.showText("Item(s) Subtotal:"); contentStream.newLine();
            contentStream.showText("Shipping:"); contentStream.newLine();
            contentStream.showText("Total before tax:"); contentStream.newLine();
            contentStream.showText("Estimated tax:"); contentStream.newLine();

            for (Payment p : payments) {
                if (p.getType() == Payment.PaymentType.REWARD_POINTS) {
                    contentStream.showText("Reward Points:"); contentStream.newLine();
                } else if (p.getType() == Payment.PaymentType.GIFT_CARD) {
                    contentStream.showText("Gift Card:"); contentStream.newLine();
                }
            }
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 9);
            contentStream.showText("Grand Total:");
            contentStream.endText();

            // Draw Values (Right Aligned)
            float valueY = currentLineY;
            drawRightAlignedString(contentStream, PDType1Font.HELVETICA, 8, "$" + String.format("%.2f", order.calculateItemsSubtotal()), valueRightX, valueY);
            valueY -= leading;
            // UPDATED: Get actual shipping cost instead of hardcoded $0.00
            double shippingCost = (order.getShipment() != null) ? order.getShippingCost() : 0.00;
            drawRightAlignedString(contentStream, PDType1Font.HELVETICA, 8, "$" + String.format("%.2f", shippingCost), valueRightX, valueY);
            valueY -= leading;
            drawRightAlignedString(contentStream, PDType1Font.HELVETICA, 8, "$" + String.format("%.2f", order.calculateItemsSubtotal()), valueRightX, valueY);
            valueY -= leading;
            drawRightAlignedString(contentStream, PDType1Font.HELVETICA, 8, "$" + String.format("%.2f", order.calculateTax()), valueRightX, valueY);
            valueY -= leading;

            for (Payment p : payments) {
                if (p.getType() == Payment.PaymentType.GIFT_CARD || p.getType() == Payment.PaymentType.REWARD_POINTS) {
                    String amountText = "-$" + String.format("%.2f", p.getPaymentAmount());
                    drawRightAlignedString(contentStream, PDType1Font.HELVETICA, 8, amountText, valueRightX, valueY);
                    valueY -= leading;
                }
            }
            drawRightAlignedString(contentStream, PDType1Font.HELVETICA_BOLD, 9, "$" + String.format("%.2f", order.calculateGrandTotal()), valueRightX, valueY);

            // --- SECTION 3: DELIVERED & ITEMS ---
            int box3Y = 320;
            int box3Height = 260;
            int itemY = box3Y + box3Height - 50;
            for (OrderItem item : order.getOrderItems()) {
                int qty = item.getQuantity(); // Get the quantity (e.g., 2)

                // 1. Draw the Image (only once per line item)
                try {
                    String imgPath = "src/main/resources/images/" + item.getProduct().getProductId() + ".jpg";
                    PDImageXObject pdImage = PDImageXObject.createFromFile(imgPath, document);
                    contentStream.drawImage(pdImage, 60, itemY - 40, 50, 50);
                } catch (Exception e) {
                    contentStream.addRect(60, itemY - 40, 50, 50);
                    contentStream.stroke();
                }

                // 2. Item Description & Quantity
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 8);
                contentStream.newLineAtOffset(120, itemY);

                String desc = item.getProduct().getDescription();
                if (desc.length() > 60) desc = desc.substring(0, 57) + "...";

                // If qty > 1, add a suffix like " (Qty: 2)"
                String displayDesc = (qty > 1) ? desc + " (Qty: " + qty + ")" : desc;
                contentStream.showText(displayDesc);
                contentStream.endText();

                // 3. Right-align the Line Item Total (Price * Quantity)
                // Assuming calculateItemTotal() already does (price * qty)
                double lineTotal = item.calculateItemTotal();
                drawRightAlignedString(contentStream, PDType1Font.HELVETICA_BOLD, 8,
                        "$" + String.format("%.2f", lineTotal), valueRightX, itemY);

                itemY -= 70; // Move down for the next unique product
            }
            // --- SECTION 4: FOOTER & BARCODE ---
            float footerY = 80;
            // Draw a separator line
            contentStream.setStrokingColor(200, 200, 200);
            contentStream.moveTo(50, footerY + 40);
            contentStream.lineTo(550, footerY + 40);
            contentStream.stroke();
            contentStream.setStrokingColor(0, 0, 0);
            // Return Policy Text
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 7);
            contentStream.setLeading(9f);
            contentStream.newLineAtOffset(60, footerY + 25);
            contentStream.showText("For more information on your orders, please visit your Account page.");
            contentStream.newLine();
            contentStream.showText("Items may be returned within 30 days of delivery. See our Return Policy for details.");
            contentStream.endText();

            // Barcode Simulation (Decorative)
            float barcodeX = 430;
            float barcodeY = footerY - 10;
            for (int i = 0; i < 40; i++) {
                float width = (i % 3 == 0) ? 2f : 0.5f; // Varying widths for "barcode" look
                contentStream.addRect(barcodeX + (i * 2), barcodeY, width, 25);
                contentStream.fill();
            }

            // Order Number under barcode
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 7);
            contentStream.newLineAtOffset(barcodeX + 5, barcodeY - 10);
            contentStream.showText("*" + order.getOrderNumber() + "*");
            contentStream.endText();
            contentStream.close();
            document.save(fileName);
            System.out.println("[SUCCESS] Invoice Generated: " + fileName);

        } catch (IOException e) {
            System.err.println("PDF Generation Failed: " + e.getMessage());
        }
    }


    public void generatePdfInvoice(Order order) {
        // Order Summary
        String fileName = "Invoice_" + order.getOrderNumber() + ".pdf";
        Customer c = order.getCustomer();
        ArrayList<Payment> payments = order.getPayments();
        Shipment s = order.getShipment();

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            PDPageContentStream contentStream = new PDPageContentStream(document, page);

            // --- SECTION 1: TOP ORDER SUMMARY BAR ---
            contentStream.addRect(50, 730, 500, 50);
            contentStream.stroke();
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
            contentStream.newLineAtOffset(60, 760);
            contentStream.showText("Order Summary");
            contentStream.setFont(PDType1Font.HELVETICA, 9);
            contentStream.newLineAtOffset(0, -15);
            contentStream.showText("Order placed: " + order.getOrderDate().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
            contentStream.newLineAtOffset(200, 0);
            contentStream.showText("Order # " + order.getOrderNumber());
            contentStream.endText();

            // --- SECTION 2: SHIP TO, PAYMENT, & TOTALS ---
            int box2Y = 600;
            int box2Height = 120;
            contentStream.addRect(50, box2Y, 500, box2Height);
            contentStream.stroke();

            //  Headers for Ship To, Payment Methods and Order Suymmary
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 9);
            contentStream.newLineAtOffset(60, box2Y + 105);
            contentStream.showText("Ship to");
            contentStream.newLineAtOffset(160, 0);
            contentStream.showText("Payment method");
            contentStream.newLineAtOffset(160, 0);
            contentStream.showText("Order Summary");
            contentStream.endText();

            // 2A. Address Column
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 8);
            contentStream.setLeading(10f);
            contentStream.newLineAtOffset(60, box2Y + 90);
            contentStream.showText(c.getCustomerName());
            for (String line : c.getShippingAddress().getFormattedAddress().split("\n")) {
                contentStream.newLine();
                contentStream.showText(line);
            }
            contentStream.endText();

            // 2B. Payment Column
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 8);
            contentStream.setLeading(11f);
            contentStream.newLineAtOffset(220, box2Y + 90);
            for (Payment p : payments) {
                Payment.PaymentType type = p.getType();

                // 1. Check if it's a standard payment (Visa, MC, etc.)
                // and NOT the deduction types (Gift Card/Reward Points)
                if (type != Payment.PaymentType.GIFT_CARD && type != Payment.PaymentType.REWARD_POINTS) {

                    String issuer = p.getIssuer(); // e.g., "Amazon Rewards Visa"
                    String accountNum = p.getMaskedAccountNumber();
                    String lastFour = "****";

                    // 2. Safe substring logic for the account number
                    if (accountNum != null && accountNum.length() >= 4) {
                        lastFour = accountNum.substring(accountNum.length() - 4);
                    }

                    contentStream.showText(issuer + " ending in " + lastFour);
                    contentStream.newLine();
                }
            }
            contentStream.endText();

            // 2C. Totals Column (Labels & Right-Aligned Prices)
            float labelX = 380;
            float valueRightX = 540; // Right margin for amounts
            float currentLineY = box2Y + 90;
            float leading = 11f;

            // Draw Labels
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 8);
            contentStream.setLeading(leading);
            contentStream.newLineAtOffset(labelX, currentLineY);
            contentStream.showText("Item(s) Subtotal:"); contentStream.newLine();
            contentStream.showText("Shipping:"); contentStream.newLine();
            contentStream.showText("Total before tax:"); contentStream.newLine();
            contentStream.showText("Estimated tax:"); contentStream.newLine();

            for (Payment p : payments) {
                if (p.getType() == Payment.PaymentType.REWARD_POINTS) {
                    contentStream.showText("Reward Points:"); contentStream.newLine();
                } else if (p.getType() == Payment.PaymentType.GIFT_CARD) {
                    contentStream.showText("Gift Card:"); contentStream.newLine();
                }
            }
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 9);
            contentStream.showText("Grand Total:");
            contentStream.endText();

            // Draw Values (Right Aligned)
            float valueY = currentLineY;
            drawRightAlignedString(contentStream, PDType1Font.HELVETICA, 8, "$" + String.format("%.2f", order.calculateItemsSubtotal()), valueRightX, valueY);
            valueY -= leading;
            // UPDATED: Get actual shipping cost instead of hardcoded $0.00
            double shippingCost = (order.getShipment() != null) ? order.getShippingCost() : 0.00;
            drawRightAlignedString(contentStream, PDType1Font.HELVETICA, 8, "$" + String.format("%.2f", shippingCost), valueRightX, valueY);
            valueY -= leading;
            drawRightAlignedString(contentStream, PDType1Font.HELVETICA, 8, "$" + String.format("%.2f", order.calculateItemsSubtotal()), valueRightX, valueY);
            valueY -= leading;
            drawRightAlignedString(contentStream, PDType1Font.HELVETICA, 8, "$" + String.format("%.2f", order.calculateTax()), valueRightX, valueY);
            valueY -= leading;

            for (Payment p : payments) {
                if (p.getType() == Payment.PaymentType.GIFT_CARD || p.getType() == Payment.PaymentType.REWARD_POINTS) {
                    String amountText = "-$" + String.format("%.2f", p.getPaymentAmount());
                    drawRightAlignedString(contentStream, PDType1Font.HELVETICA, 8, amountText, valueRightX, valueY);
                    valueY -= leading;
                }
            }
            drawRightAlignedString(contentStream, PDType1Font.HELVETICA_BOLD, 9, "$" + String.format("%.2f", order.calculateGrandTotal()), valueRightX, valueY);

            // --- SECTION 3: DELIVERED & ITEMS ---
            int box3Y = 320;
            int box3Height = 260;
            int itemY = box3Y + box3Height - 50;
            for (OrderItem item : order.getOrderItems()) {
                int qty = item.getQuantity(); // Get the quantity (e.g., 2)

                // 1. Draw the Image (only once per line item)
                try {
                    String imgPath = "src/main/resources/images/" + item.getProduct().getProductId() + ".jpg";
                    PDImageXObject pdImage = PDImageXObject.createFromFile(imgPath, document);
                    contentStream.drawImage(pdImage, 60, itemY - 40, 50, 50);
                } catch (Exception e) {
                    contentStream.addRect(60, itemY - 40, 50, 50);
                    contentStream.stroke();
                }

                // 2. Item Description & Quantity
                // 2. Item Description & Quantity
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 8);
                contentStream.newLineAtOffset(120, itemY);

                String desc = item.getProduct().getDescription();
                if (desc.length() > 60) desc = desc.substring(0, 57) + "...";

                String displayDesc = (qty > 1) ? desc + " (Qty: " + qty + ")" : desc;
                contentStream.showText(displayDesc);
                contentStream.newLine();

// --- START BLUE TEXT LOGIC ---
                contentStream.setFont(PDType1Font.HELVETICA, 8); // Switch to regular font
                contentStream.setNonStrokingColor(160, 160, 160);      // Reset to Light Gray
                contentStream.showText("Sold by: ");

                contentStream.setNonStrokingColor(0, 0, 230);    // Set to Blue (R, G, B)
                contentStream.showText(item.getProduct().getSoldBy());

                contentStream.setNonStrokingColor(160, 160, 160);      // Reset to LIght Gray
                contentStream.showText(" Supplied by: ");

                contentStream.setNonStrokingColor(0, 0, 230);    // Set to Blue
                contentStream.showText(item.getProduct().getSuppliedBy());

                contentStream.setNonStrokingColor(0, 0, 0);      // Reset to Black for next iteration
// --- END BLUE TEXT LOGIC ---

                contentStream.endText();
                // 3. Right-align the Line Item Total (Price * Quantity)
                // Assuming calculateItemTotal() already does (price * qty)
                double lineTotal = item.calculateItemTotal();
                drawRightAlignedString(contentStream, PDType1Font.HELVETICA_BOLD, 8,
                        "$" + String.format("%.2f", lineTotal), valueRightX, itemY);

                itemY -= 70; // Move down for the next unique product
            }
            // --- SECTION 4: FOOTER & BARCODE ---
            float footerY = 80;
            // Draw a separator line
            contentStream.setStrokingColor(200, 200, 200);
            contentStream.moveTo(50, footerY + 40);
            contentStream.lineTo(550, footerY + 40);
            contentStream.stroke();
            contentStream.setStrokingColor(0, 0, 0);
            // Return Policy Text
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 7);
            contentStream.setLeading(9f);
            contentStream.newLineAtOffset(60, footerY + 25);
            contentStream.showText("For more information on your orders, please visit your Account page.");
            contentStream.newLine();
            contentStream.showText("Items may be returned within 30 days of delivery. See our Return Policy for details.");
            contentStream.endText();

            // Barcode Simulation (Decorative)
            float barcodeX = 430;
            float barcodeY = footerY - 10;
            for (int i = 0; i < 40; i++) {
                float width = (i % 3 == 0) ? 2f : 0.5f; // Varying widths for "barcode" look
                contentStream.addRect(barcodeX + (i * 2), barcodeY, width, 25);
                contentStream.fill();
            }

            // Order Number under barcode
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 7);
            contentStream.newLineAtOffset(barcodeX + 5, barcodeY - 10);
            contentStream.showText("*" + order.getOrderNumber() + "*");
            contentStream.endText();
            contentStream.close();
            document.save(fileName);
            System.out.println("[SUCCESS] Invoice Generated: " + fileName);

        } catch (IOException e) {
            System.err.println("PDF Generation Failed: " + e.getMessage());
        }
    }
}