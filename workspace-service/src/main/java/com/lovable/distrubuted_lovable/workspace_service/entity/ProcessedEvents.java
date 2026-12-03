package com.lovable.distrubuted_lovable.workspace_service.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name="processed-events")
@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProcessedEvents {

    @Id
    private String sagaId;
    private LocalDateTime processedAt;


}
