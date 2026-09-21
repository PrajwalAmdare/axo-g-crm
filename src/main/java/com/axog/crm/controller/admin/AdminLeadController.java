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
    public String createForm(org.springframework.ui.Model model) {
        model.addAttribute("pageTitle", "New Lead");
        return "admin/leads/create";
    }

    @GetMapping("/matching")
    public String matchingList(org.springframework.ui.Model model) {
        model.addAttribute("pageTitle", "Smart Matching");
        return "admin/leads/matching";
    }

    @GetMapping("/follow-ups")
    public String followUps(org.springframework.ui.Model model) {
        model.addAttribute("pageTitle", "Follow-up Reminders");
        return "admin/leads/follow-ups";
    }

    @GetMapping("/work-tracking")
    public String workTracking(org.springframework.ui.Model model) {
        model.addAttribute("pageTitle", "Work Tracking");
        return "admin/leads/work-tracking";
    }

    @GetMapping("/test")
    @ResponseBody
    public String test() {
        return "AdminLeadController is reachable at /admin/leads/test";
    }

    @GetMapping("/{id}")
    public ModelAndView leadDetail(@PathVariable Long id) {
        ModelAndView mv = new ModelAndView("admin/leads/detail");
        mv.addObject("leadId", id);
        mv.addObject("pageTitle", "Lead #" + id);
        return mv;
    }
}
