package com.techxyte.controller;

import com.techxyte.entity.User;
import com.techxyte.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    @GetMapping("/")
    public String home() {
        return "redirect:/signin";
    }
    
    @GetMapping("/signin")
    public String showSignInPage(Model model) {
        model.addAttribute("user", new User());
        return "signin";
    }
    
    @PostMapping("/signin")
    public String processSignIn(@RequestParam String username,
                               @RequestParam String password,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        
        Optional<User> authenticatedUser = userService.authenticateUser(username, password);
        
        if (authenticatedUser.isPresent()) {
            session.setAttribute("loggedInUser", authenticatedUser.get());
            return "redirect:/users";
        } else {
            redirectAttributes.addFlashAttribute("error", "Invalid username or password");
            return "redirect:/signin";
        }
    }
    
    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }
    
    @PostMapping("/register")
    public String processRegistration(@Valid @ModelAttribute("user") User user,
                                    BindingResult bindingResult,
                                    RedirectAttributes redirectAttributes) {
        
        if (bindingResult.hasErrors()) {
            return "register";
        }
        
        if (userService.existsByUsername(user.getUsername())) {
            bindingResult.rejectValue("username", "error.user", "Username already exists");
            return "register";
        }
        
        if (userService.existsByEmail(user.getEmail())) {
            bindingResult.rejectValue("email", "error.user", "Email already exists");
            return "register";
        }
        
        userService.saveUser(user);
        redirectAttributes.addFlashAttribute("success", "Registration successful! Please sign in.");
        return "redirect:/signin";
    }
    
    @GetMapping("/users")
    public String showUsersPage(Model model, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/signin";
        }
        
        model.addAttribute("users", userService.getAllActiveUsers());
        model.addAttribute("loggedInUser", loggedInUser);
        return "users";
    }
    
    @GetMapping("/users/edit/{id}")
    public String showEditUserPage(@PathVariable Long id, Model model, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/signin";
        }
        
        Optional<User> user = userService.getUserById(id);
        if (user.isPresent()) {
            model.addAttribute("user", user.get());
            return "edit-user";
        } else {
            return "redirect:/users";
        }
    }
    
    @PostMapping("/users/edit")
    public String processEditUser(@Valid @ModelAttribute("user") User user,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes,
                                 HttpSession session) {
        
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/signin";
        }
        
        if (bindingResult.hasErrors()) {
            return "edit-user";
        }
        
        userService.updateUser(user);
        redirectAttributes.addFlashAttribute("success", "User updated successfully!");
        return "redirect:/users";
    }
    
    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id,
                           RedirectAttributes redirectAttributes,
                           HttpSession session) {
        
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser == null) {
            return "redirect:/signin";
        }
        
        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("success", "User deleted successfully!");
        return "redirect:/users";
    }
    
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/signin";
    }
}