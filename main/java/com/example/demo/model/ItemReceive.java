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
@Table(name = "item_receive")
public class ItemReceive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer receiveId;

    @ManyToOne
    @JoinColumn(name = "item_id", nullable = false)
    private ItemMaster item;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "received_at")
    private LocalDateTime receivedAt;

    @Column(name = "batch_no",nullable = false)
    private String batchNo;

    @Column(nullable = false)
    private String esl;
}
