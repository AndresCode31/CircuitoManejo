package com.ServerCircuito.service;

import com.ServerCircuito.model.Paquete;
import com.ServerCircuito.model.Compra; // Changed from Purchase
import com.ServerCircuito.model.User;
import com.ServerCircuito.repository.PaqueteRepository;
import com.ServerCircuito.repository.CompraRepository; // Changed from PurchaseRepository
import com.ServerCircuito.repository.UserRepository;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List; // Added import for List
import java.util.Optional;
import java.util.UUID;

@Service
public class CompraService { // Changed from PurchaseService

    @Autowired
    private CompraRepository compraRepository; // Changed from purchaseRepository
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PaqueteRepository paqueteRepository;

    public Compra createCompra(Long userId, Long paqueteId) { // Changed from createPurchase
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Paquete paquete = paqueteRepository.findById(paqueteId)
                .orElseThrow(() -> new RuntimeException("Paquete not found"));

        // Always create a new purchase record to allow generating multiple payment codes
        // If a previous pending purchase exists, it will remain pending unless explicitly cancelled or completed by admin.
        // This allows the user to generate multiple payment codes for the same package.

        Compra compra = new Compra(); // Changed from Purchase purchase
        compra.setUser(user);
        compra.setPaquete(paquete);
        compra.setPaymentCode(generateUniquePaymentCode());
        compra.setPurchaseDate(LocalDateTime.now());
        compra.setStatus("PENDING"); // Initial status

        return compraRepository.save(compra); // Changed from purchaseRepository.save(purchase)
    }

    public Compra getCompraByPaymentCode(String paymentCode) { // Changed from getPurchaseByPaymentCode
        return compraRepository.findByPaymentCode(paymentCode) // Changed from purchaseRepository
                .orElseThrow(() -> new RuntimeException("Compra not found for payment code: " + paymentCode)); // Changed from Purchase
    }

    public Compra getCompraById(Long compraId) { // Changed from getPurchaseById
        return compraRepository.findById(compraId) // Changed from purchaseRepository
                .orElseThrow(() -> new RuntimeException("Compra not found for ID: " + compraId)); // Changed from Purchase
    }

    private String generateUniquePaymentCode() {
        return "PAGO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public byte[] generateReceiptPdf(Long paqueteId, String paymentCode) throws DocumentException {
        Compra compra = compraRepository.findByPaymentCode(paymentCode) // Changed from Purchase purchase
                .orElseThrow(() -> new RuntimeException("Compra not found for payment code: " + paymentCode)); // Changed from Purchase

        if (!compra.getPaquete().getId().equals(paqueteId)) { // Changed from purchase
            throw new RuntimeException("Paquete ID mismatch for the given payment code.");
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, baos);
            document.open();

            // Title
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 24, Font.BOLD, BaseColor.BLUE);
            Paragraph title = new Paragraph("Comprobante de Compra de Paquete", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Payment Code
            Font codeFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.RED);
            Paragraph code = new Paragraph("Código de Pago: " + compra.getPaymentCode(), codeFont); // Changed from purchase
            code.setAlignment(Element.ALIGN_CENTER);
            code.setSpacingAfter(30);
            document.add(code);

            // Buyer Details
            Font sectionFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
            Font contentFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);

            document.add(new Paragraph("Detalles del Comprador:", sectionFont));
            document.add(new Paragraph("Nombre: " + compra.getUser().getNombre() + " " + compra.getUser().getApellido(), contentFont)); // Changed from purchase
            document.add(new Paragraph("Email: " + compra.getUser().getEmail(), contentFont)); // Changed from purchase
            document.add(new Paragraph(compra.getUser().getDocumentType()+" : " + compra.getUser().getDocumentNumber(), contentFont)); // Changed from purchase
            document.add(new Paragraph("\n"));

            // Package Details
            document.add(new Paragraph("Detalles del Paquete:", sectionFont));
            document.add(new Paragraph("Tipo de Paquete: " + compra.getPaquete().getTipo().name(), contentFont)); // Changed from purchase
            document.add(new Paragraph("Descripción: " + compra.getPaquete().getDescripcion(), contentFont)); // Changed from purchase
            document.add(new Paragraph("Precio: S/. " + String.format("%.2f", compra.getPaquete().getPrecio()), contentFont)); // Changed from purchase
            document.add(new Paragraph("Horas Incluidas: " + compra.getPaquete().getHoras(), contentFont)); // Changed from purchase
            document.add(new Paragraph("\n"));

            // Compra Details
            document.add(new Paragraph("Detalles de la Compra:", sectionFont));
            document.add(new Paragraph("Fecha de Compra: " + compra.getPurchaseDate().toLocalDate(), contentFont)); // Changed from purchase
            document.add(new Paragraph("Hora de Compra: " + compra.getPurchaseDate().toLocalTime(), contentFont)); // Changed from purchase
            document.add(new Paragraph("Estado: " + compra.getStatus(), contentFont)); // Changed from purchase
            document.add(new Paragraph("\n"));

            document.close();
        } catch (DocumentException e) {
            throw new DocumentException("Error generating PDF: " + e.getMessage());
        }
        return baos.toByteArray();
    }

    // Method to update compra status (for admin)
    public Compra updateCompraStatus(Long compraId, String newStatus) {
        Compra compra = compraRepository.findById(compraId)
                .orElseThrow(() -> new RuntimeException("Compra not found for ID: " + compraId));

        // If status is being changed to COMPLETED, add hours to user
        if ("COMPLETED".equalsIgnoreCase(newStatus) && !"COMPLETED".equalsIgnoreCase(compra.getStatus())) {
            User user = compra.getUser();
            Paquete paquete = compra.getPaquete();
            user.setHorasDisponibles(user.getHorasDisponibles() + paquete.getHoras());
            userRepository.save(user); // Save updated user
        }

        compra.setStatus(newStatus);
        return compraRepository.save(compra);
    }

    public List<Compra> getComprasByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return compraRepository.findByUser(user);
    }

    public void deleteCompra(Long compraId) {
        Compra compra = compraRepository.findById(compraId)
                .orElseThrow(() -> new RuntimeException("Compra not found for ID: " + compraId));
        compraRepository.delete(compra);
    }
}
