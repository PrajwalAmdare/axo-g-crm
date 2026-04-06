package com.axog.crm.controller.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/contractors")
public class AdminContractorController {

    @GetMapping
    public String list() {
        return "admin/contractors/list";
    }

    @GetMapping("/create")
    public String create() {
        return "admin/contractors/create";
    }

    @GetMapping("/{id}")
    public String detail() {
        return "admin/contractors/detail";
    }
}