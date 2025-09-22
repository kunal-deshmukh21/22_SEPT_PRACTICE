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
@Table(name = "stock_ledger")
public class StockLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "item_id", nullable = false)
    private ItemMaster item;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "modified_dt")
    private LocalDateTime modifiedDt;

    @Column(nullable = false)
    private Integer status;

    @Column
    private String type;

    @Column(name = "batch_no",nullable = false)
    private String batchNo;

    @Column(nullable = false)
    private String esl;
}