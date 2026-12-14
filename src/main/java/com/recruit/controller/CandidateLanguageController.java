package com.recruit.controller;

import java.net.URI;
import java.util.List;

import com.recruit.dto.CandidateLanguageRequest;
import com.recruit.dto.CandidateLanguageResponse;
import com.recruit.service.CandidateLanguageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tools.jackson.databind.node.ObjectNode;

@RestController
@RequestMapping("/v1/candidates/{candidateId}/languages")
public class CandidateLanguageController {
    private final CandidateLanguageService service;

    public CandidateLanguageController(CandidateLanguageService service) {
        this.service = service;
    }

    @GetMapping
    public List<CandidateLanguageResponse> list(@PathVariable Long candidateId) {
        return service.list(candidateId);
    }

    @GetMapping("/{id}")
    public CandidateLanguageResponse get(@PathVariable Long candidateId, @PathVariable Long id) {
        return service.get(candidateId, id);
    }

    @PostMapping
    public ResponseEntity<CandidateLanguageResponse> create(@PathVariable Long candidateId,
            @RequestBody CandidateLanguageRequest request) {
        CandidateLanguageResponse saved = service.create(candidateId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(saved.id()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @PatchMapping(value = "/{id}", consumes = {"application/json", "application/merge-patch+json"})
    public CandidateLanguageResponse patch(@PathVariable Long candidateId, @PathVariable Long id,
            @RequestBody ObjectNode changes) {
        return service.patch(candidateId, id, changes);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long candidateId, @PathVariable Long id) {
        service.delete(candidateId, id);
        return ResponseEntity.noContent().build();
    }
}
