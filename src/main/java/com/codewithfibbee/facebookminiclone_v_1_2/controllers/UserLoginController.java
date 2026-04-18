package com.codewithfibbee.facebookminiclone_v_1_2.controllers;

import com.codewithfibbee.facebookminiclone_v_1_2.dto.LoginDto;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import com.codewithfibbee.facebookminiclone_v_1_2.services.UserService;
import jakarta.servlet.http.HttpSession;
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
public class UserLoginController {

    private final UserService userService;

    @GetMapping("/")
    public String loginPage(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("loginDto", new LoginDto());
        return "signUpAndLogin";
    }

    @PostMapping("/")
    public String login(@Valid @ModelAttribute("loginDto") LoginDto loginDto,
                        BindingResult bindingResult,
                        Model model,
                        HttpSession httpSession) {
        model.addAttribute("user", new User());
        if (bindingResult.hasErrors()) {
            return "signUpAndLogin";
        }
        User authenticated = userService.authenticate(loginDto.getEmail(), loginDto.getPassword());
        if (authenticated == null) {
            model.addAttribute("loginError", "Invalid email or password");
            return "signUpAndLogin";
        }
        httpSession.setAttribute("user", authenticated);
        return "redirect:/home";
    }

    @GetMapping("/logout")
    public String logout(HttpSession httpSession) {
        if (httpSession != null) {
            httpSession.invalidate();
        }
        return "redirect:/";
    }
}
