package com.recruit.controller;

import java.net.URI;

import com.recruit.dto.CandidatePageResponse;
import com.recruit.dto.CandidateProfileResponse;
import com.recruit.dto.CandidateRequest;
import com.recruit.dto.CandidateResponse;
import com.recruit.dto.CandidateSearchCriteria;
import com.recruit.service.CandidateService;
import com.recruit.service.CandidateProfileService;
import com.recruit.service.CandidateProfileWriteService;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tools.jackson.databind.node.ObjectNode;

@RestController
@RequestMapping("/v1/candidates")
public class CandidateController {
    private final CandidateService service;
    private final CandidateProfileService profiles;
    private final CandidateProfileWriteService profileWrites;

    public CandidateController(CandidateService service, CandidateProfileService profiles, CandidateProfileWriteService profileWrites) {
        this.service = service;
        this.profiles = profiles;
        this.profileWrites = profileWrites;
    }

    @GetMapping
    public CandidatePageResponse list(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.list(page, size);
    }

    @GetMapping("/search")
    public CandidatePageResponse search(@RequestParam(required = false) String q, @RequestParam(required = false) String fullText,
            @RequestParam MultiValueMap<String, String> parameters, @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer minExperience, @RequestParam(required = false) Integer maxExperience,
            @RequestParam(required = false) String preferredRole, @RequestParam(required = false) Integer maxNoticePeriod,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.search(new CandidateSearchCriteria(q, fullText, parameters.get("skill"), location, minExperience, maxExperience,
                preferredRole, maxNoticePeriod), page, size);
    }

    @GetMapping("/{id}")
    public CandidateResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping("/{id}/profile")
    public CandidateProfileResponse profile(@PathVariable Long id) {
        return profiles.get(id);
    }

    @PostMapping("/profile")
    public ResponseEntity<CandidateProfileResponse> createProfile(@RequestBody ObjectNode document) {
        CandidateProfileResponse saved = profileWrites.create(document);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/v1/candidates/{id}/profile").buildAndExpand(saved.candidate().id()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @PatchMapping(value = "/{id}/profile", consumes = {"application/json", "application/merge-patch+json"})
    public CandidateProfileResponse patchProfile(@PathVariable Long id, @RequestBody ObjectNode document) {
        return profileWrites.patch(id, document);
    }

    @PostMapping
    public ResponseEntity<CandidateResponse> create(@RequestBody CandidateRequest candidate) {
        CandidateResponse saved = service.create(candidate);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.id()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @PutMapping("/{id}")
    public CandidateResponse update(@PathVariable Long id, @RequestBody CandidateRequest candidate) {
        return service.update(id, candidate);
    }

    @PatchMapping(value = "/{id}", consumes = {"application/json", "application/merge-patch+json"})
    public CandidateResponse patch(@PathVariable Long id, @RequestBody ObjectNode changes) {
        return service.patch(id, changes);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @RequestParam Long version) {
        service.delete(id, version);
        return ResponseEntity.noContent().build();
    }
}
