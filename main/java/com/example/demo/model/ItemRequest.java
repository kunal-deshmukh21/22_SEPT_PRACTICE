package com.example.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "item_request")
public class ItemRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer requestId;

    @ManyToOne
    @JoinColumn(name = "item_id", nullable = false)
    private ItemMaster item;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "requested_at")
    private LocalDateTime requestedAt;

    @Column(name = "batch_no",nullable = false)
    private String batchNo;

    @Column(nullable = false)
    private String esl;
}
