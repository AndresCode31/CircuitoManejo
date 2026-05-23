package com.ServerCircuito.service;

import com.ServerCircuito.dto.CitaDto;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.BaseColor;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class ReceiptPdfService {

    public byte[] generateReceiptPdf(CitaDto citaDetails, String ticketCode) throws DocumentException { // Added ticketCode parameter
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, baos);
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, BaseColor.BLACK);
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.DARK_GRAY);
        Font detailFont = FontFactory.getFont(FontFactory.HELVETICA, 12, BaseColor.BLACK);
        Font boldDetailFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.BLACK);
        Font receiptCodeFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, BaseColor.BLUE);

        // Title
        Paragraph title = new Paragraph("Comprobante de Reserva", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        Paragraph subtitle = new Paragraph("Gracias por tu reserva. Aquí están los detalles de tu cita.", detailFont);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        document.add(subtitle);
        document.add(new Paragraph("\n")); // Add some space

        // Cita Details
        Paragraph detailsHeader = new Paragraph("Detalles de la Cita", headerFont);
        detailsHeader.setAlignment(Element.ALIGN_LEFT);
        document.add(detailsHeader);
        document.add(new Paragraph("\n")); // Add some space

        document.add(new Paragraph(new Phrase("ID de Cita: ", boldDetailFont)));
        document.add(new Paragraph(new Phrase(String.valueOf(citaDetails.getId()), detailFont)));

        document.add(new Paragraph(new Phrase("Profesor: ", boldDetailFont)));
        document.add(new Paragraph(new Phrase(citaDetails.getProfesor().getNombre() + " " + citaDetails.getProfesor().getApellido(), detailFont)));

        document.add(new Paragraph(new Phrase("Alumno: ", boldDetailFont)));
        document.add(new Paragraph(new Phrase(citaDetails.getAlumno().getNombre() + " " + citaDetails.getAlumno().getApellido(), detailFont)));

        document.add(new Paragraph(new Phrase("Fecha: ", boldDetailFont)));
        document.add(new Paragraph(new Phrase(citaDetails.getFechaHoraInicio().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), detailFont)));

        document.add(new Paragraph(new Phrase("Hora de Inicio: ", boldDetailFont)));
        document.add(new Paragraph(new Phrase(citaDetails.getFechaHoraInicio().format(DateTimeFormatter.ofPattern("HH:mm")), detailFont)));

        document.add(new Paragraph(new Phrase("Hora de Fin: ", boldDetailFont)));
        document.add(new Paragraph(new Phrase(citaDetails.getFechaHoraFin().format(DateTimeFormatter.ofPattern("HH:mm")), detailFont)));

        document.add(new Paragraph(new Phrase("Detalles: ", boldDetailFont)));
        document.add(new Paragraph(new Phrase(citaDetails.getDetalles() != null ? citaDetails.getDetalles() : "N/A", detailFont)));

        document.add(new Paragraph(new Phrase("Estado: ", boldDetailFont)));
        document.add(new Paragraph(new Phrase(citaDetails.getEstado().toString(), detailFont)));

        document.add(new Paragraph("\n")); // Add some space

        // Receipt Code (using the passed ticketCode)
        Paragraph receiptCodeHeader = new Paragraph("Código de Ticket", headerFont); // Changed header text
        receiptCodeHeader.setAlignment(Element.ALIGN_CENTER);
        document.add(receiptCodeHeader);

        Paragraph receiptCodeParagraph = new Paragraph(ticketCode, receiptCodeFont); // Use ticketCode parameter
        receiptCodeParagraph.setAlignment(Element.ALIGN_CENTER);
        document.add(receiptCodeParagraph);

        document.close();
        return baos.toByteArray();
    }
}
