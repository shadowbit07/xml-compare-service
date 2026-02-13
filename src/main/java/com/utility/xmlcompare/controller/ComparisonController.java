package com.utility.xmlcompare.controller;

import com.utility.xmlcompare.service.ComparisonResult;
import com.utility.xmlcompare.service.XmlComparisonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/compare")
@RequiredArgsConstructor
public class ComparisonController {

    private final XmlComparisonService comparisonService;

    @GetMapping
    public ResponseEntity<ComparisonResult> performComparison() {
        ComparisonResult result = comparisonService.compare();
        return ResponseEntity.ok(result);
    }
}
