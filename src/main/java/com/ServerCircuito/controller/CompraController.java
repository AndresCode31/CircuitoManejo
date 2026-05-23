package com.ServerCircuito.controller;

import com.ServerCircuito.model.Compra;
import com.ServerCircuito.model.User;
import com.ServerCircuito.model.Paquete;
import com.ServerCircuito.repository.UserRepository;
import com.ServerCircuito.service.CompraService;
import com.ServerCircuito.service.PaqueteService;
import com.ServerCircuito.service.UserService;
import com.itextpdf.text.DocumentException;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/compras")
public class CompraController {

    @Autowired
    private CompraService compraService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PaqueteService paqueteService;

    @Autowired
    private UserService userService;

    @PostMapping("/comprar")
    public String registerCompra(@RequestParam Long paqueteId, Authentication authentication,
            RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = authentication.getName();
        Optional<User> userOpt = userRepository.findFirstByEmail(email);

        if (userOpt.isPresent()) {
            try {
                compraService.createCompra(userOpt.get().getId(), paqueteId);
                redirectAttributes.addFlashAttribute("successMessage", "Compra registrada exitosamente.");
            } catch (RuntimeException e) {
                redirectAttributes.addFlashAttribute("errorMessage", "Error al procesar la compra.");
            }
        }

        return "redirect:/alumno/mis-compras";
    }

    /**
     * Mostrar página de pago para un paquete específico
     */
    @GetMapping("/pago/{paqueteId}")
    public String mostrarPago(@PathVariable Long paqueteId, Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        Paquete paquete = paqueteService.getPaqueteById(paqueteId);
        User usuario = userService.getUserByEmail(authentication.getName());

        PagoDto pagoDto = new PagoDto();
        pagoDto.setPaqueteId(paqueteId);
        pagoDto.setUserId(usuario.getId());

        model.addAttribute("paquete", paquete);
        model.addAttribute("usuario", usuario);
        model.addAttribute("pagoDto", pagoDto);

        return "pago";
    }

    /**
     * Procesar el pago y guardar la compra en base de datos
     */
    @PostMapping("/procesar-pago")
    public String procesarPago(
            @ModelAttribute PagoDto pagoDto,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            User usuario = userService.getUserByEmail(authentication.getName());
            Paquete paquete = paqueteService.getPaqueteById(pagoDto.getPaqueteId());

            // Crear compra con estado COMPLETED (simulación de pago)
            Compra compra = compraService.createCompra(usuario.getId(), paquete.getId());
            compra.setStatus("COMPLETED");

            // Guardar compra actualizada
            compra = compraService.updateCompraStatus(compra.getId(), "COMPLETED");

            // Redirigir a confirmación
            redirectAttributes.addAttribute("paymentCode", compra.getPaymentCode());
            redirectAttributes.addAttribute("paqueteId", paquete.getId());
            redirectAttributes.addFlashAttribute("successMessage", "¡Pago procesado exitosamente!");

            return "redirect:/compras/confirmacion";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error al procesar el pago: " + e.getMessage());
            return "redirect:/";
        }
    }

    /**
     * Mostrar página de confirmación de pago
     */
    @GetMapping("/confirmacion")
    public String mostrarConfirmacion(
            @RequestParam String paymentCode,
            @RequestParam Long paqueteId,
            Model model) {

        Compra compra = compraService.getCompraByPaymentCode(paymentCode);
        Paquete paquete = paqueteService.getPaqueteById(paqueteId);

        double total = paquete.getPrecio() * 1.18; // IGV

        model.addAttribute("compra", compra);
        model.addAttribute("paquete", paquete);
        model.addAttribute("total", total);

        return "alumno/confirmacion-pago";
    }

    /**
     * Ver mis compras (historial del usuario)
     */
    @GetMapping("/mis-compras")
    public String misCompras(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        User usuario = userService.getUserByEmail(authentication.getName());
        List<Compra> compras = compraService.getComprasByUserId(usuario.getId());

        model.addAttribute("compras", compras);
        model.addAttribute("usuario", usuario);

        return "alumno/mis-compras";
    }

    @GetMapping("/comprobante/{paqueteId}")
    public ResponseEntity<byte[]> downloadPaqueteReceipt(
            @PathVariable Long paqueteId,
            @RequestParam String paymentCode) {
        try {
            byte[] pdfBytes = compraService.generateReceiptPdf(paqueteId, paymentCode);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            String filename = "comprobante_" + paymentCode + ".pdf";
            headers.setContentDispositionFormData("attachment", filename);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (RuntimeException | DocumentException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * DTO para formulario de pago
     */
    public static class PagoDto {
        private Long paqueteId;
        private Long userId;
        private String metodoPago; // YAPE, PLIN, TARJETA
        private String numeroTarjeta;
        private String vencimiento;
        private String cvv;

        // Getters y Setters
        public Long getPaqueteId() {
            return paqueteId;
        }

        public void setPaqueteId(Long paqueteId) {
            this.paqueteId = paqueteId;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public String getMetodoPago() {
            return metodoPago;
        }

        public void setMetodoPago(String metodoPago) {
            this.metodoPago = metodoPago;
        }

        public String getNumeroTarjeta() {
            return numeroTarjeta;
        }

        public void setNumeroTarjeta(String numeroTarjeta) {
            this.numeroTarjeta = numeroTarjeta;
        }

        public String getVencimiento() {
            return vencimiento;
        }

        public void setVencimiento(String vencimiento) {
            this.vencimiento = vencimiento;
        }

        public String getCvv() {
            return cvv;
        }

        public void setCvv(String cvv) {
            this.cvv = cvv;
        }
    }
}
