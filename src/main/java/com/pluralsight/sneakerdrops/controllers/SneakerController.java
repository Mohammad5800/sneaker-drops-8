package com.pluralsight.sneakerdrops.controllers;

import com.pluralsight.sneakerdrops.models.Sneaker;
import com.pluralsight.sneakerdrops.service.SneakerService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Year;
import java.util.List;

@RestController
@RequestMapping("/sneakers")
@CrossOrigin
public class SneakerController {

    private final SneakerService sneakerService;

    public SneakerController(SneakerService sneakerService) {
        this.sneakerService = sneakerService;
    }

    // GET ALL OR SEARCH SNEAKERS
    @GetMapping
    public List<Sneaker> getAll(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean limited
    ) {
        return sneakerService.search(
                brand,
                minPrice,
                maxPrice,
                limited
        );
    }

    // GET ONE SNEAKER
    @GetMapping("/{id}")
    public Sneaker getById(@PathVariable int id) {

        if (id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sneaker ID must be greater than zero: " + id
            );
        }

        Sneaker sneaker = sneakerService.getById(id);

        if (sneaker == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No sneaker with id " + id
            );
        }

        return sneaker;
    }

    // CREATE SNEAKER
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sneaker create(@Valid @RequestBody Sneaker sneaker) {

        checkReleaseYear(sneaker);

        Sneaker savedSneaker = sneakerService.create(sneaker);

        if (savedSneaker == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A sneaker with this brand and model already exists"
            );
        }

        return savedSneaker;
    }

    // UPDATE SNEAKER
    @PutMapping("/{id}")
    public Sneaker update(
            @PathVariable int id,
            @Valid @RequestBody Sneaker sneaker
    ) {

        if (id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sneaker ID must be greater than zero: " + id
            );
        }

        checkReleaseYear(sneaker);

        Sneaker updatedSneaker = sneakerService.update(id, sneaker);

        if (updatedSneaker == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No sneaker with id " + id
            );
        }

        return updatedSneaker;
    }

    // DELETE SNEAKER
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {

        if (id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sneaker ID must be greater than zero: " + id
            );
        }

        boolean deleted = sneakerService.delete(id);

        if (!deleted) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No sneaker with id " + id
            );
        }
    }

    // CHECK RELEASE YEAR
    private void checkReleaseYear(Sneaker sneaker) {

        int nextYear = Year.now().getValue() + 1;

        if (sneaker.getReleaseYear() > nextYear) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Release year cannot be later than " + nextYear
            );
        }
    }
}