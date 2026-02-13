package com.utility.xmlcompare.service;

import lombok.Data;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class ComparisonResult {
    private List<String> missingInApi1 = new ArrayList<>();
    private List<String> missingInApi2 = new ArrayList<>();
    private Map<String, String> differences = new HashMap<>(); // ID -> Diff description
}
