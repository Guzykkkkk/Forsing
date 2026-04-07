package org.example.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.dto.request.CreateRestrictionRequest;
import org.example.model.BlockType;
import org.example.model.UserRestriction;
import org.example.service.UserRestrictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequestMapping("/restrictions")
public class UserRestrictionController {

    private final UserRestrictionService restrictionService;

    @Autowired
    public UserRestrictionController(UserRestrictionService restrictionService) {
        this.restrictionService = restrictionService;
    }

    @GetMapping
    public String listRestrictions(HttpSession session, Model model) {
        if (!isAuthenticated(session)) {
            return "redirect:/auth";
        }
        List<UserRestriction> restrictions = restrictionService.findAllActive();
        model.addAttribute("restrictions", restrictions);
        model.addAttribute("blockTypes", BlockType.values());
        model.addAttribute("createRequest", new CreateRestrictionRequest());
        return "restrictions";
    }

    @GetMapping("/check")
    public String checkUserRestriction(@RequestParam String userId,
                                       HttpSession session,
                                       Model model) {
        if (!isAuthenticated(session)) {
            return "redirect:/auth";
        }
        try {
            UUID userUuid = UUID.fromString(userId);
            Optional<UserRestriction> restriction = restrictionService.findActiveByUserId(userUuid);
            model.addAttribute("checkResult", restriction.orElse(null));
            model.addAttribute("searchedUserId", userId);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", "Неверный формат UUID");
        }

        model.addAttribute("restrictions", restrictionService.findAllActive());
        model.addAttribute("blockTypes", BlockType.values());
        model.addAttribute("createRequest", new CreateRestrictionRequest());
        return "restrictions";
    }

    @PostMapping("/create")
    public String createRestriction(@Valid @ModelAttribute("createRequest") CreateRestrictionRequest request,
                                    BindingResult bindingResult,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {
        if (!isAuthenticated(session)) {
            return "redirect:/auth";
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("restrictions", restrictionService.findAllActive());
            model.addAttribute("blockTypes", BlockType.values());
            return "restrictions";
        }
        try {
            restrictionService.createRestriction(request.getUserId(), request.getBlockType());
            redirectAttributes.addFlashAttribute("success", "Ограничение успешно создано");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/restrictions";
    }

    @PostMapping("/{id}/update")
    public String updateRestriction(@PathVariable UUID id,
                                    @RequestParam BlockType blockType,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        if (!isAuthenticated(session)) {
            return "redirect:/auth";
        }
        boolean updated = restrictionService.updateBlockType(id, blockType);
        if (updated) {
            redirectAttributes.addFlashAttribute("success", "Тип блокировки обновлён");
        } else {
            redirectAttributes.addFlashAttribute("error", "Ограничение не найдено или уже неактивно");
        }
        return "redirect:/restrictions";
    }

    @PostMapping("/{id}/delete")
    public String deleteRestriction(@PathVariable UUID id,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        if (!isAuthenticated(session)) {
            return "redirect:/auth";
        }
        boolean deleted = restrictionService.softDelete(id);
        if (deleted) {
            redirectAttributes.addFlashAttribute("success", "Ограничение деактивировано");
        } else {
            redirectAttributes.addFlashAttribute("error", "Ограничение не найдено");
        }
        return "redirect:/restrictions";
    }

    private boolean isAuthenticated(HttpSession session) {
        if (session == null) return false;
        return session.getAttribute("authenticated") != null;
    }
}
