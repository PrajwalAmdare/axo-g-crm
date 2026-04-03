package com.axog.crm.controller.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/employees")
public class AdminEmployeeController {

    @GetMapping
    public String list() {
        return "admin/employees/list";
    }

    @GetMapping("/create")
    public String create() {
        return "admin/employees/create";
    }

    @GetMapping("/{id}")
    public String detail() {
        return "admin/employees/detail";
    }
}