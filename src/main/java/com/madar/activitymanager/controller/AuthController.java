/**
 * Controller pentru autentificare (login si register)
 * @author Madar Gabriel
 * @version 10 Decembrie 2025
 */
package com.madar.activitymanager.controller;

import com.madar.activitymanager.model.User;
import com.madar.activitymanager.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Pagina de login
     */
    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {
        if (error != null) {
            model.addAttribute("error", "Email sau parolă incorecte");
        }
        if (logout != null) {
            model.addAttribute("message", "Ați fost deconectat cu succes");
        }
        return "login";
    }

    /**
     * Pagina de inregistrare
     */
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    /**
     * Procesare inregistrare cu validare backend
     */
    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        // Validare Bean Validation
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            // Validare manuala in service
            userService.registerUser(user);
            redirectAttributes.addFlashAttribute("success", "Cont creat cu succes! Vă puteți autentifica.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    /**
     * Pagina principala - redirect la dashboard sau login
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }
}
