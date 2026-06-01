package com.riwi.m2w1.controllers.admin;

import com.riwi.m2w1.models.Venue;
import com.riwi.m2w1.service.VenueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/venues")
public class AdminVenueController {

    private final VenueService venueService;

    public AdminVenueController(VenueService venueService) {
        this.venueService = venueService;
    }

    @GetMapping
    public String listVenues(Model model) {
        model.addAttribute("venues", venueService.findAll());
        return "admin/venues/list";
    }

    @GetMapping("/new")
    public String newVenueForm(Model model) {
        model.addAttribute("venue", new Venue());
        return "admin/venues/form";
    }

    @GetMapping("/edit/{id}")
    public String editVenueForm(@PathVariable Long id, Model model) {
        model.addAttribute("venue", venueService.getById(id));
        return "admin/venues/form";
    }

    @PostMapping("/save")
    public String saveVenue(@ModelAttribute Venue venue) {
        if (venue.getId() != null) {
            venueService.updateVenue(venue.getId(), venue);
        } else {
            venueService.createVenue(venue);
        }
        return "redirect:/admin/venues";
    }

    @PostMapping("/delete/{id}")
    public String deleteVenue(@PathVariable Long id) {
        venueService.deleteById(id);
        return "redirect:/admin/venues";
    }
}
