package com.example.demo.repository;

import com.example.demo.model.ItemReceive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemReceiveRepository extends JpaRepository<ItemReceive, Integer> {
}
