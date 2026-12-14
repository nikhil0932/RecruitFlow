package com.recruit.controller;

import java.net.URI;
import java.util.List;

import com.recruit.dto.CandidateOnlineProfileRequest;
import com.recruit.dto.CandidateOnlineProfileResponse;
import com.recruit.service.CandidateOnlineProfileService;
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
@RequestMapping("/v1/candidates/{candidateId}/online-profiles")
public class CandidateOnlineProfileController {
    private final CandidateOnlineProfileService service;

    public CandidateOnlineProfileController(CandidateOnlineProfileService service) {
        this.service = service;
    }

    @GetMapping
    public List<CandidateOnlineProfileResponse> list(@PathVariable Long candidateId) {
        return service.list(candidateId);
    }

    @GetMapping("/{id}")
    public CandidateOnlineProfileResponse get(@PathVariable Long candidateId, @PathVariable Long id) {
        return service.get(candidateId, id);
    }

    @PostMapping
    public ResponseEntity<CandidateOnlineProfileResponse> create(@PathVariable Long candidateId, @RequestBody CandidateOnlineProfileRequest request) {
        CandidateOnlineProfileResponse saved = service.create(candidateId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(saved.id()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @PatchMapping(value = "/{id}", consumes = {"application/json", "application/merge-patch+json"})
    public CandidateOnlineProfileResponse patch(@PathVariable Long candidateId, @PathVariable Long id, @RequestBody ObjectNode changes) {
        return service.patch(candidateId, id, changes);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long candidateId, @PathVariable Long id) {
        service.delete(candidateId, id);
        return ResponseEntity.noContent().build();
    }
}
