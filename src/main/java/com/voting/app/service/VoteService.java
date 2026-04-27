package com.voting.app.service;

import com.voting.app.entity.Vote;
import com.voting.app.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class VoteService {
    
    @Autowired
    private VoteRepository voteRepository;
    
    public void vote(String option) {
        Vote vote = voteRepository.findByOption(option);
        if (vote != null) {
            vote.setVoteCount(vote.getVoteCount() + 1);
            voteRepository.save(vote);
        }
    }
    
    public List<Vote> getAllVotes() {
        return voteRepository.findAll();
    }
    
    public Vote getVoteByOption(String option) {
        return voteRepository.findByOption(option);
    }
    
    public void initializeVotes() {
        if (voteRepository.count() == 0) {
            Vote cat = new Vote();
            cat.setOption("Cat");
            cat.setVoteCount(0);
            
            Vote dog = new Vote();
            dog.setOption("Dog");
            dog.setVoteCount(0);
            
            voteRepository.save(cat);
            voteRepository.save(dog);
        }
    }
}
