package com.riwi.m2w1.service;

import com.riwi.m2w1.exceptions.ResourceNotFoundException;
import com.riwi.m2w1.models.Venue;
import com.riwi.m2w1.repositories.VenueRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VenueService {

    private final VenueRepository venueRepository;

    public VenueService(VenueRepository venueRepository) {
        this.venueRepository = venueRepository;
    }

    public Page<Venue> findAll(Pageable pageable) {
        return venueRepository.findAll(pageable);
    }

    public List<Venue> findAll() {
        return venueRepository.findAll();
    }

    public Page<Venue> findByName(String name, Pageable pageable) {
        return venueRepository.findByNameContainingIgnoreCase(name, pageable);
    }

    public Venue getById(Long id) {
        return venueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lugar con ID " + id + " no encontrado"));
    }

    public Venue createVenue(Venue venue) {
        venue.setId(null);
        return venueRepository.save(venue);
    }

    public Venue updateVenue(Long id, Venue updatedVenue) {
        Venue existing = getById(id);
        existing.setName(updatedVenue.getName());
        existing.setAddress(updatedVenue.getAddress());
        existing.setCity(updatedVenue.getCity());       // TASK 1 — campo city
        existing.setCapacity(updatedVenue.getCapacity());
        return venueRepository.save(existing);
    }

    public void deleteById(Long id) {
        if (!venueRepository.existsById(id)) {
            throw new ResourceNotFoundException("Lugar con ID " + id + " no encontrado");
        }
        venueRepository.deleteById(id);
    }
}
