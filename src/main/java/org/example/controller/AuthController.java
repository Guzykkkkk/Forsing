package org.example.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.dto.request.LoginRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private static final String HARDCODED_PHONE = "+79991234567";
    private static final String HARDCODED_PASSWORD = "admin123";

    @GetMapping
    public String loginPage(HttpSession session, Model model) {
        if (isAuthenticated(session)) {
            return "redirect:/restrictions";
        }
        model.addAttribute("loginRequest", new LoginRequest());
        return "login";
    }

    @PostMapping
    public String login(@Valid @ModelAttribute("loginRequest") LoginRequest request,
                        BindingResult bindingResult,
                        HttpSession session,
                        Model model) {

        if (bindingResult.hasErrors()) {
            return "login";
        }

        String phone = request.getPhoneNumber().replaceAll("[^0-9+]", "");

        if (HARDCODED_PHONE.equals(phone) && HARDCODED_PASSWORD.equals(request.getPassword())) {
            session.setAttribute("authenticated", true);
            session.setAttribute("phoneNumber", phone);
            session.setAttribute("username", "Admin");
            return "redirect:/restrictions";
        }

        model.addAttribute("error", "Неверный номер телефона или пароль");
        model.addAttribute("hint", "Тестовые данные: " + HARDCODED_PHONE + " / " + HARDCODED_PASSWORD);
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/auth";
    }

    private boolean isAuthenticated(HttpSession session) {
        if (session == null) return false;
        return session.getAttribute("authenticated") != null;
    }
}
