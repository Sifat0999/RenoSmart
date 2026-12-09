package com.renosmart.service;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import java.awt.*;

public class ChartService {

    public JPanel createCostBreakdownPiePanel(double materialCost, double labourCost) {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        dataset.setValue("Material (RM " + String.format("%.2f", materialCost) + ")", materialCost);
        dataset.setValue("Labour (RM " + String.format("%.2f", labourCost) + ")", labourCost);

        JFreeChart chart = ChartFactory.createPieChart(
                "Material vs. Labour Breakdown",
                dataset,
                true,
                true,
                false
        );
        chart.setBackgroundPaint(Color.WHITE);

        PiePlot<?> plot = (PiePlot<?>) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setSectionPaint(dataset.getKey(0), new Color(31, 78, 61));
        plot.setSectionPaint(dataset.getKey(1), new Color(102, 161, 130));

        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new Dimension(340, 220));
        return panel;
    }

    public JPanel createBudgetComparisonBarPanel(double estimatedTotal, double budget) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(budget, "Amount (RM)", "Target Budget");
        dataset.addValue(estimatedTotal, "Amount (RM)", "Estimated Cost");

        JFreeChart chart = ChartFactory.createBarChart(
                "Budget vs. Estimated Cost",
                "",
                "RM",
                dataset,
                PlotOrientation.VERTICAL,
                false,
                true,
                false
        );
        chart.setBackgroundPaint(Color.WHITE);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(220, 226, 222));

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        Color barColor = estimatedTotal > budget ? new Color(185, 56, 44) : new Color(31, 78, 61);
        renderer.setSeriesPaint(0, barColor);

        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new Dimension(340, 220));
        return panel;
    }
}