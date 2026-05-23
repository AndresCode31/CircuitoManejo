package com.ServerCircuito.controller;

import com.ServerCircuito.dto.CitaDto;
import com.ServerCircuito.enums.EstadoCita;
import com.ServerCircuito.enums.UserRole;
import com.ServerCircuito.model.User;
import com.ServerCircuito.repository.UserRepository;
import com.ServerCircuito.service.CitaService;
import com.ServerCircuito.service.ReceiptPdfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/citas")
public class CitaController {

    @Autowired
    private CitaService citaService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReceiptPdfService receiptPdfService;

    @GetMapping("/mis-citas")
    public String misCitas(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = authentication.getName();
        Optional<User> userOpt = userRepository.findFirstByEmail(email);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.getUserRole().name().equals("ALUMNO")) {
                List<CitaDto> citas = citaService.getCitasByAlumno(user.getId());
                model.addAttribute("citas", citas);
            } else if (user.getUserRole().name().equals("PROFESOR")) {
                List<CitaDto> citas = citaService.getCitasByProfesor(user.getId());
                model.addAttribute("citas", citas);
            }
        }

        return "citas/mis-citas";
    }

    @GetMapping("/reservar")
    public String viewReservarForm(Model model) {
        model.addAttribute("citaDto", new CitaDto());
        List<User> profesores = userRepository.findByUserRole(UserRole.PROFESOR);
        model.addAttribute("profesores", profesores);
        return "citas/reservar";
    }

    @PostMapping("/book")
    public String bookCita(@ModelAttribute CitaDto citaDto, Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = authentication.getName();
        Optional<User> userOpt = userRepository.findFirstByEmail(email);

        if (userOpt.isPresent()) {
            citaDto.setAlumnoId(userOpt.get().getId());
            try {
                citaService.bookCita(citaDto);
                redirectAttributes.addFlashAttribute("successMessage", "Cita reservada con éxito.");
            } catch (RuntimeException e) {
                redirectAttributes.addFlashAttribute("errorMessage", "Error al reservar la cita: " + e.getMessage());
            }
        }
        return "redirect:/citas/mis-citas";
    }

    @PostMapping("/cancel/{citaId}")
    public String cancelCita(@PathVariable Long citaId, RedirectAttributes redirectAttributes) {
        try {
            citaService.cancelCita(citaId);
            redirectAttributes.addFlashAttribute("successMessage", "Cita cancelada.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error al cancelar.");
        }
        return "redirect:/citas/mis-citas";
    }

    @GetMapping("/{citaId}/receipt-pdf")
    public ResponseEntity<byte[]> downloadReceiptPdf(@PathVariable Long citaId) {
        try {
            CitaDto citaDetails = citaService.getCitaById(citaId);
            String receiptCode = citaService.getReceiptCodeForCita(citaId);

            byte[] pdfBytes = receiptPdfService.generateReceiptPdf(citaDetails, receiptCode);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            String filename = "comprobante_cita_" + citaId + "_" + receiptCode + ".pdf";
            headers.setContentDispositionFormData("attachment", filename);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
