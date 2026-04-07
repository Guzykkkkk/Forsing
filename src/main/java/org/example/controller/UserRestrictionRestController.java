package org.example.controller;

import org.example.dto.RestrictionResponseDto;
import org.example.model.UserRestriction;
import org.example.service.UserRestrictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/restrictions")
public class UserRestrictionRestController {

    private final UserRestrictionService restrictionService;

    @Autowired
    public UserRestrictionRestController(UserRestrictionService restrictionService) {
        this.restrictionService = restrictionService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestrictionResponseDto> checkByUserId(@PathVariable UUID id) {
        Optional<UserRestriction> restriction = restrictionService.findActiveByUserId(id);

        return ResponseEntity.ok(
                restriction.map(r -> RestrictionResponseDto.builder()
                                .userId(r.getUserId())
                                .blockType(r.getBlockType())
                                .blocked(true)
                                .build())
                        .orElse(RestrictionResponseDto.builder()
                                .userId(id)
                                .blockType(null)
                                .blocked(false)
                                .build())
        );
    }
}
