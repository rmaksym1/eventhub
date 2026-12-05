package com.eventservice.service.impl;

import com.eventhub.common.exception.EntityNotFoundException;
import com.eventservice.dto.venue.VenueRequest;
import com.eventservice.dto.venue.VenueResponse;
import com.eventservice.entity.Venue;
import com.eventservice.mapper.VenueMapper;
import com.eventservice.repository.VenueRepository;
import com.eventservice.service.VenueService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VenueServiceImpl implements VenueService {
    private final VenueRepository repository;
    private final VenueMapper venueMapper;

    @Override
    @CacheEvict(value = "venues", allEntries = true)
    @Transactional
    public VenueResponse createVenue(VenueRequest request) {
        Venue venue = venueMapper.toEntity(request);

        return venueMapper.toDto(repository.save(venue));
    }

    @Override
    @Cacheable(value = "venues", key = "#id")
    @Transactional(readOnly = true)
    public VenueResponse getVenue(Long id) {
        return venueMapper.toDto(findVenue(id));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(
            value = "venues",
            key = "#pageable.pageNumber + '-' + #pageable.pageSize"
    )
    public Page<VenueResponse> getAllVenues(Pageable pageable) {
        return repository.findAll(pageable).map(venueMapper::toDto);
    }

    @Override
    @Transactional
    @CachePut(value = "venues", key = "#id")
    public VenueResponse updateVenue(VenueRequest request, Long id) {
        Venue savedVenue = findVenue(id);

        venueMapper.updateVenue(request, savedVenue);

        return venueMapper.toDto(savedVenue);
    }

    @Override
    @CacheEvict(value = "venues", key = "#id")
    @Transactional
    public void deleteVenue(Long id) {
        repository.delete(findVenue(id));
    }

    private Venue findVenue(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Venue by id: " + id + " not found!")
        );
    }
}
