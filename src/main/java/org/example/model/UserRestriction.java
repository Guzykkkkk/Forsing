package org.example.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRestriction {

    private UUID id;
    private UUID userId;
    private BlockType blockType;
    private boolean active;

    public UserRestriction(UUID userId, BlockType blockType) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.blockType = blockType;
        this.active = true;
    }
}
