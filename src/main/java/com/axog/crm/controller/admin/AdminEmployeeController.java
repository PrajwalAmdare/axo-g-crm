package com.axog.crm.controller.admin;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/employees")
@PreAuthorize("hasRole('SUPER_ADMIN')")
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

    @GetMapping("/performance")
    public String performance() {
        return "admin/employees/performance";
    }
}
