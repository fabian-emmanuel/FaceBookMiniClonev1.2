package com.codewithfibbee.facebookminiclone_v_1_2.controllers;

import com.codewithfibbee.facebookminiclone_v_1_2.exception.UnauthorizedException;
import com.codewithfibbee.facebookminiclone_v_1_2.models.Comment;
import com.codewithfibbee.facebookminiclone_v_1_2.models.LikesForComment;
import com.codewithfibbee.facebookminiclone_v_1_2.models.LikesForPost;
import com.codewithfibbee.facebookminiclone_v_1_2.models.Post;
import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import com.codewithfibbee.facebookminiclone_v_1_2.services.CommentService;
import com.codewithfibbee.facebookminiclone_v_1_2.services.LikesForPostService;
import com.codewithfibbee.facebookminiclone_v_1_2.services.PostService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class PostController {

    private static final int DEFAULT_PAGE_SIZE = 20;

    private final PostService postService;
    private final CommentService commentService;
    private final LikesForPostService likesForPostService;

    @GetMapping("/home")
    public String getPosts(HttpSession httpSession,
                           Model model,
                           @RequestParam(value = "page", defaultValue = "0") int page,
                           @RequestParam(value = "size", defaultValue = "20") int size) {
        User homeUser = (User) httpSession.getAttribute("user");
        if (homeUser == null) return "redirect:/";

        int safeSize = Math.min(Math.max(size, 1), 100);
        Page<Post> postsPage = postService.getAllPost(
                PageRequest.of(Math.max(page, 0), safeSize, Sort.by(Sort.Direction.DESC, "createdAt")));

        model.addAttribute("post", new Post());
        model.addAttribute("allPost", postsPage.getContent());
        model.addAttribute("currentPage", postsPage.getNumber());
        model.addAttribute("totalPages", postsPage.getTotalPages());
        model.addAttribute("user", homeUser);
        model.addAttribute("comment", new Comment());
        model.addAttribute("deletePost", new Post());
        model.addAttribute("editPost", new Post());
        model.addAttribute("likePost", new LikesForPost());
        model.addAttribute("likeComment", new LikesForComment());
        return "home";
    }

    @GetMapping("/edit/{id}")
    public String editPostPage(@PathVariable("id") Long id, HttpSession httpSession, Model model) {
        User user = (User) httpSession.getAttribute("user");
        if (user == null) return "redirect:/";
        Post post = postService.getPostById(id);
        if (post.getUser() == null || !post.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You are not allowed to edit this post");
        }
        model.addAttribute("thisPost", post);
        return "edit_post";
    }

    @PostMapping("/post")
    public String newPost(HttpSession httpSession,
                          @Valid @ModelAttribute("post") Post post,
                          BindingResult bindingResult) {
        User user = (User) httpSession.getAttribute("user");
        if (user == null) return "redirect:/";
        if (bindingResult.hasErrors()) return "redirect:/home";
        postService.createPost(post, user);
        return "redirect:/home";
    }

    @PostMapping("/delete/{id}")
    public String deletePost(HttpSession httpSession, @PathVariable("id") Long id) {
        User user = (User) httpSession.getAttribute("user");
        if (user == null) return "redirect:/";
        postService.deletePost(id, user);
        return "redirect:/home";
    }

    @PostMapping("/update/{id}")
    public String editPost(HttpSession httpSession,
                           @PathVariable("id") Long id,
                           @Valid @ModelAttribute("thisPost") Post postToUpdate,
                           BindingResult bindingResult) {
        User user = (User) httpSession.getAttribute("user");
        if (user == null) return "redirect:/";
        if (bindingResult.hasErrors()) return "edit_post";
        postService.updatePost(postToUpdate, id, user);
        return "redirect:/home";
    }

    @PostMapping("/likePost/{id}")
    public String likePost(@PathVariable("id") Long id, HttpSession httpSession) {
        User user = (User) httpSession.getAttribute("user");
        if (user == null) return "redirect:/";
        LikesForPost like = new LikesForPost();
        like.setUser(user);
        like.setPost(postService.getPostById(id));
        LikesForPost existing = likesForPostService.getLikes(like);
        if (existing != null) {
            likesForPostService.deleteLike(existing);
        } else {
            likesForPostService.addLike(like);
        }
        return "redirect:/home";
    }
}
