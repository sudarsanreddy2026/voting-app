package com.voting.app.controller;

import com.voting.app.entity.Vote;
import com.voting.app.service.VoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@Controller
public class VoteController {
    
    @Autowired
    private VoteService voteService;
    
    @GetMapping("/")
    public String index(Model model) {
        voteService.initializeVotes();
        model.addAttribute("votes", voteService.getAllVotes());
        return "index";
    }
    
    @PostMapping("/vote")
    public String submitVote(@RequestParam String option) {
        voteService.vote(option);
        return "redirect:/";
    }
    
    @GetMapping("/results")
    public String results(Model model) {
        model.addAttribute("votes", voteService.getAllVotes());
        return "results";
    }
}
