package com.codewithfibbee.facebookminiclone_v_1_2.controllers;

import com.codewithfibbee.facebookminiclone_v_1_2.dto.LoginDto;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import com.codewithfibbee.facebookminiclone_v_1_2.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class UserSignupController {

    private final UserService userService;

    @GetMapping("/signup")
    public String getSignUpPage(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("loginDto", new LoginDto());
        model.addAttribute("thisPage", "Please Sign up");
        return "signUpAndLogin";
    }

    @PostMapping("/signup")
    public String signUp(@Valid @ModelAttribute("user") User user,
                         BindingResult bindingResult,
                         Model model) {
        model.addAttribute("loginDto", new LoginDto());
        if (bindingResult.hasErrors()) {
            return "signUpAndLogin";
        }
        if (userService.getUserByEmail(user.getEmail()) != null) {
            model.addAttribute("thisPage", "user already exists");
            return "signUpAndLogin";
        }
        userService.registerUser(user);
        return "redirect:/?registered";
    }
}
