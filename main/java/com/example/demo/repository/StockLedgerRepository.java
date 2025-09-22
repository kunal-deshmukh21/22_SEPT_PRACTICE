package com.example.demo.repository;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.StockLedger;

@Repository
public interface StockLedgerRepository extends CrudRepository<StockLedger, Integer> {

    @Query(value = """
        SELECT 
            DATE(sl.modified_dt) AS txn_date,
            STRING_AGG(sl.id::TEXT, ',') AS stock_ids,
            im.item_id AS item_id,
            im.item_name AS item_name,
            COALESCE(SUM(CASE WHEN sl.type = 'RECEIVE' THEN sl.quantity END), 0) AS total_received,
            COALESCE(SUM(CASE WHEN sl.type = 'REQUEST' THEN sl.quantity END), 0) AS total_requested,
            COALESCE(inv.quantity, 0) AS current_stock
        FROM stock_ledger sl
        JOIN item_master im ON sl.item_id = im.item_id
        LEFT JOIN inventory_main inv ON inv.item_id = sl.item_id
        WHERE sl.status = 0
        GROUP BY DATE(sl.modified_dt), im.item_id, im.item_name, inv.quantity
        ORDER BY txn_date ASC, im.item_name
        """, nativeQuery = true)
    List<Map<String, Object>> getPendingItemReport();

        @Query(value = """
        SELECT 
            DATE(sl.modified_dt) AS txn_date,
            STRING_AGG(sl.id::TEXT, ',') AS stock_ids,
            im.item_id AS item_id,
            im.item_name AS item_name,
            sl.batch_no AS batch_no,
            sl.esl AS esl,
            COALESCE(SUM(CASE WHEN sl.type = 'RECEIVE' THEN sl.quantity END), 0) AS total_received,
            COALESCE(SUM(CASE WHEN sl.type = 'REQUEST' THEN sl.quantity END), 0) AS total_requested,
            COALESCE(inv.quantity, 0) AS current_stock
        FROM stock_ledger sl
        JOIN item_master im ON sl.item_id = im.item_id
        LEFT JOIN inventory_main inv ON inv.item_id = sl.item_id
        WHERE sl.status = 0
        GROUP BY DATE(sl.modified_dt), im.item_id, im.item_name, sl.batch_no, sl.esl, inv.quantity
        ORDER BY txn_date ASC, im.item_name, sl.batch_no, sl.esl
        """, nativeQuery = true)
    List<Map<String, Object>> getPendingItemReportBatchAndEslWise();

}
