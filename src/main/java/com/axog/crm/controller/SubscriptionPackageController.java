package com.axog.crm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.security.access.prepost.PreAuthorize;

@Controller
@RequestMapping("/admin/packages")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
public class SubscriptionPackageController {

    @GetMapping
    public String list() {
        return "admin/packages/list";
    }
}
