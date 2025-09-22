package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.model.ItemReceive;
import com.example.demo.repository.ItemMasterRepository;

import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.model.ItemRequest;

@Controller
@RequestMapping("/test")
public class HomeController {

    @Autowired
    private ItemMasterRepository itemMasterRepo;

    @GetMapping("/ds_table")
    public String AddData() {
        return "ds_table";
    }

    @GetMapping("/receive_item")
    public String receiveItem(Model model) {
        model.addAttribute("itemReceiveCMD", new ItemReceive());
        model.addAttribute("itemList", itemMasterRepo.findAll()); // for dropdown
        return "receive_item";
    }

    @GetMapping("/request_item")
    public String requestItem(Model model) {
        model.addAttribute("itemRequestCMD", new ItemRequest());
        model.addAttribute("itemList", itemMasterRepo.findAll()); // for dropdown
        return "request_item";
    }

    @GetMapping("/item_master")
    public String itemMaster() {
        return "item_master";
    }

    @GetMapping("/stock_ledger")
    public String stockLedger() {
        return "stock_ledger";
    }

    @GetMapping("/inventory")
    public String inventory() {
        return "inventory";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

}
