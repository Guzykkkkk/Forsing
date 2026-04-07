package org.example.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.example.model.BlockType;

import java.util.UUID;

@Data
public class CreateRestrictionRequest {

    @NotNull(message = "User ID обязателен")
    private UUID userId;

    @NotNull(message = "Тип блокировки обязателен")
    private BlockType blockType;
}
