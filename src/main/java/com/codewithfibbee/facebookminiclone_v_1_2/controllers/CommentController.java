package com.codewithfibbee.facebookminiclone_v_1_2.controllers;

import com.codewithfibbee.facebookminiclone_v_1_2.exception.UnauthorizedException;
import com.codewithfibbee.facebookminiclone_v_1_2.models.Comment;
import com.codewithfibbee.facebookminiclone_v_1_2.models.LikesForComment;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import com.codewithfibbee.facebookminiclone_v_1_2.services.CommentService;
import com.codewithfibbee.facebookminiclone_v_1_2.services.LikesForCommentService;
import com.codewithfibbee.facebookminiclone_v_1_2.services.PostService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class CommentController {

    private static final Logger log = LoggerFactory.getLogger(CommentController.class);

    private final PostService postService;
    private final CommentService commentService;
    private final LikesForCommentService likeForCommentService;

    @GetMapping("/editComment/{id}")
    public String editCommentPage(@PathVariable("id") Long id, HttpSession httpSession, Model model) {
        User user = (User) httpSession.getAttribute("user");
        if (user == null) return "redirect:/";
        Comment comment = commentService.getCommentById(id);
        if (comment.getUser() == null || !comment.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You are not allowed to edit this comment");
        }
        model.addAttribute("comment", comment);
        return "edit_comment";
    }

    @PostMapping("/create_comment/{postId}")
    public String newComment(@PathVariable("postId") long postId,
                             HttpSession httpSession,
                             @Valid @ModelAttribute("comment") Comment comment,
                             BindingResult bindingResult) {
        User user = (User) httpSession.getAttribute("user");
        if (user == null) return "redirect:/";
        if (bindingResult.hasErrors()) {
            log.debug("Rejected comment submission: {}", bindingResult.getAllErrors());
            return "redirect:/home";
        }
        comment.setId(null);
        comment.setUser(user);
        comment.setPost(postService.getPostById(postId));
        commentService.createComment(comment);
        return "redirect:/home";
    }

    @PostMapping("/updateComment/{id}")
    public String updateComment(@PathVariable("id") Long id,
                                HttpSession httpSession,
                                @Valid @ModelAttribute("comment") Comment commentToUpdate,
                                BindingResult bindingResult) {
        User user = (User) httpSession.getAttribute("user");
        if (user == null) return "redirect:/";
        if (bindingResult.hasErrors()) return "edit_comment";
        commentService.updateComment(commentToUpdate, id, user);
        return "redirect:/home";
    }

    @PostMapping("/deleteComment/{id}")
    public String deleteComment(@PathVariable("id") Long id, HttpSession httpSession) {
        User user = (User) httpSession.getAttribute("user");
        if (user == null) return "redirect:/";
        commentService.deleteComment(id, user);
        return "redirect:/home";
    }

    @PostMapping("/likeComment/{id}")
    public String likeComment(@PathVariable("id") Long id, HttpSession httpSession) {
        User user = (User) httpSession.getAttribute("user");
        if (user == null) return "redirect:/";
        LikesForComment like = new LikesForComment();
        like.setUser(user);
        like.setComment(commentService.getCommentById(id));
        LikesForComment existing = likeForCommentService.getLikes(like);
        if (existing != null) {
            likeForCommentService.deleteLike(existing);
        } else {
            likeForCommentService.addLike(like);
        }
        return "redirect:/home";
    }
}
