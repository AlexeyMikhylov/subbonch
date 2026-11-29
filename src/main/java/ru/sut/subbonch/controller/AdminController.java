package ru.sut.subbonch.controller;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.sut.subbonch.repository.UserRepository;
import ru.sut.subbonch.service.ApplicationService;
import ru.sut.subbonch.service.UserAdminService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ApplicationService applicationService;
    private final UserAdminService userAdminService;
    private final UserRepository userRepository;

    public AdminController(ApplicationService applicationService,
                           UserAdminService userAdminService,
                           UserRepository userRepository) {
        this.applicationService = applicationService;
        this.userAdminService = userAdminService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String adminPage(Model model) {
        model.addAttribute("applications", applicationService.getPendingApplications());
        model.addAttribute("users", userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")));
        model.addAttribute("active", "admin");
        return "admin";
    }

    @PostMapping("/applications/{id}/approve")
    public String approve(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            applicationService.approveApplication(id);
            redirectAttributes.addFlashAttribute("successMessage", "Заявка одобрена, клуб создан.");
            return "redirect:/admin";
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    ex.getReason() == null ? "Не удалось одобрить заявку" : ex.getReason());
            return "redirect:/admin";
        }
    }

    @PostMapping("/users/{id}/block")
    public String blockUser(@PathVariable("id") Integer id,
                            @RequestParam(name = "blockReason", required = false) String blockReason,
                            RedirectAttributes redirectAttributes) {
        try {
            userAdminService.blockUser(id, blockReason);
            redirectAttributes.addFlashAttribute("successMessage", "Пользователь заблокирован.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/users/{id}/unblock")
    public String unblockUser(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            userAdminService.unblockUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "Пользователь разблокирован.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin";
    }
}
