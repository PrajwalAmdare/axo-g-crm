package com.axog.crm.controller.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/admin/leads")
public class AdminLeadController {

    @GetMapping
    public ModelAndView leadList() {
        ModelAndView mv = new ModelAndView("admin/leads/list");
        mv.addObject("pageTitle", "Leads");
        return mv;
    }

    @GetMapping("/create")
    public ModelAndView createForm() {
        ModelAndView mv = new ModelAndView("admin/leads/create");
        mv.addObject("pageTitle", "New Lead");
        return mv;
    }

    @GetMapping("/{id}")
    public ModelAndView leadDetail(@PathVariable Long id) {
        ModelAndView mv = new ModelAndView("admin/leads/detail");
        mv.addObject("leadId", id);
        mv.addObject("pageTitle", "Lead #" + id);
        return mv;
    }
}