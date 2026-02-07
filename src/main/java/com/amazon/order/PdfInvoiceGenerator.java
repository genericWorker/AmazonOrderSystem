package com.amazon.order;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;


import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class PdfInvoiceGenerator {

    private void drawRightAlignedString(PDPageContentStream contentStream, PDFont font, int fontSize, String text, float xRight, float y) throws IOException {
        float stringWidth = font.getStringWidth(text) * fontSize / 1000f;
        contentStream.beginText();
        contentStream.setFont(font, fontSize);
        contentStream.newLineAtOffset(xRight - stringWidth, y);
        contentStream.showText(text);
        contentStream.endText();
    }

    public void generatePdfInvoice(Order order) {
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
            //  Add your code below
          //  contentStream.showText("Order # // code to get the order here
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
}