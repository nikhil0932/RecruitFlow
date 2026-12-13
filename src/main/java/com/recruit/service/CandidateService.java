package com.recruit.service;

import java.util.List;
import java.util.Locale;

import com.recruit.model.Candidate;
import com.recruit.repository.CandidateRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class CandidateService {
    private final CandidateRepository repository;

    public CandidateService(CandidateRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Candidate> list() {
        return repository.findAll(Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public Candidate get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidate not found"));
    }

    public Candidate create(Candidate candidate) {
        normalize(candidate);
        if (repository.existsByEmailIgnoreCase(candidate.getEmail())) {
            throw duplicateEmail();
        }
        return repository.saveAndFlush(candidate);
    }

    public Candidate update(Long id, Candidate candidate) {
        Candidate existing = get(id);
        normalize(candidate);
        if (repository.existsByEmailIgnoreCaseAndIdNot(candidate.getEmail(), id)) {
            throw duplicateEmail();
        }
        candidate.setId(id);
        candidate.setCreatedAt(existing.getCreatedAt());
        candidate.setUpdatedAt(existing.getUpdatedAt());
        return repository.saveAndFlush(candidate);
    }

    public void delete(Long id) {
        repository.delete(get(id));
        repository.flush();
    }

    private void normalize(Candidate candidate) {
        candidate.setFullName(candidate.getFullName().strip());
        candidate.setEmail(candidate.getEmail().toLowerCase(Locale.ROOT));
    }

    private ResponseStatusException duplicateEmail() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "A candidate with this email already exists");
    }
}
