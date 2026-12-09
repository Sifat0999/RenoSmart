package com.renosmart.service;

import com.renosmart.model.Material;
import com.renosmart.model.RenovationService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RecommendationService {

    public record RecommendationOption(
            Material material,
            double estimatedTotal,
            double savings,
            double remainingBudget
    ) {}

    public List<RecommendationOption> findAffordableAlternatives(
            RenovationService currentService,
            double budget,
            List<Material> allMaterials
    ) {
        double currentTotal = currentService.calculateTotalCost();
        String targetCategory = currentService.getMaterial().getCategory();
        int currentMaterialId = currentService.getMaterial().getMaterialId();

        List<RecommendationOption> recommendations = new ArrayList<>();

        for (Material candidate : allMaterials) {
            // Only compare materials in the same category and exclude the currently selected one
            if (!candidate.getCategory().equalsIgnoreCase(targetCategory)
                    || candidate.getMaterialId() == currentMaterialId) {
                continue;
            }

            // Polymorphically re-evaluate full project cost using candidate's price & coverage
            RenovationService simulated = currentService.withMaterial(candidate);
            double newTotal = simulated.calculateTotalCost();

            if (newTotal <= budget) {
                double savings = currentTotal - newTotal;
                double remainingBudget = budget - newTotal;
                recommendations.add(new RecommendationOption(candidate, newTotal, savings, remainingBudget));
            }
        }

        // Rank affordable options from lowest total cost to highest
        recommendations.sort(Comparator.comparingDouble(RecommendationOption::estimatedTotal));
        return recommendations;
    }
}