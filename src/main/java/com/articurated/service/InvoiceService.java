package com.articurated.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class InvoiceService {

    private static final String INVOICES_DIR = "invoices";

    public void generateInvoiceAndSendEmail(UUID orderId, UUID customerId) {
        String fileName = generateInvoicePdf(orderId, customerId);
        simulateSendEmail(customerId, fileName);
    }

    private String generateInvoicePdf(UUID orderId, UUID customerId) {
        // Ensure invoices directory exists
        File dir = new File(INVOICES_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String fileName = INVOICES_DIR + "/invoice_" + orderId + ".pdf";

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
                contentStream.newLineAtOffset(50, 750);
                contentStream.showText("INVOICE");
                contentStream.endText();

                contentStream.beginText();
                contentStream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                contentStream.newLineAtOffset(50, 700);
                contentStream.showText("Order ID: " + orderId);
                contentStream.endText();

                contentStream.beginText();
                contentStream.newLineAtOffset(50, 680);
                contentStream.showText("Customer ID: " + customerId);
                contentStream.endText();

                contentStream.beginText();
                contentStream.newLineAtOffset(50, 660);
                contentStream.showText("Date: " + LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                contentStream.endText();

                contentStream.beginText();
                contentStream.newLineAtOffset(50, 620);
                contentStream.showText("Thank you for your order!");
                contentStream.endText();
            }

            document.save(fileName);
            System.out.println("Invoice PDF generated: " + fileName);

        } catch (IOException e) {
            System.err.println("Error generating invoice PDF: " + e.getMessage());
            throw new RuntimeException("Failed to generate invoice PDF", e);
        }

        return fileName;
    }

    private void simulateSendEmail(UUID customerId, String fileName) {
        System.out.println("Email sent to customerId " + customerId + " with invoice " + fileName);
    }
}
