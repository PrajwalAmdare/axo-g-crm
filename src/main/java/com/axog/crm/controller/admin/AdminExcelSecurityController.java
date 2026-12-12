package com.axog.crm.controller.admin;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/excel-security")
public class AdminExcelSecurityController {

    @GetMapping
    public String page(Model model) {
        model.addAttribute("pageTitle", "Excel Security & Downloads");
        return "admin/excel-security";
    }
}
