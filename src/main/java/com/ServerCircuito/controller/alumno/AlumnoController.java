package com.ServerCircuito.controller.alumno;

import com.ServerCircuito.model.Compra;
import com.ServerCircuito.model.User;
import com.ServerCircuito.repository.UserRepository;
import com.ServerCircuito.service.CompraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/alumno")
public class AlumnoController {

    @Autowired
    private CompraService compraService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        return "alumno/dashboard";
    }

    @GetMapping("/mis-compras")
    public String misCompras(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        String email = authentication.getName();
        Optional<User> userOpt = userRepository.findFirstByEmail(email);

        if (userOpt.isPresent()) {
            List<Compra> misCompras = compraService.getComprasByUserId(userOpt.get().getId());
            model.addAttribute("compras", misCompras);
        }

        return "alumno/mis-compras";
    }
}
