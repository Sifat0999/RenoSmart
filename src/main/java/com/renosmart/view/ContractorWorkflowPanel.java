package com.renosmart.view;

import com.renosmart.dao.*;
import com.renosmart.model.*;
import com.renosmart.service.ChartService;
import com.renosmart.service.PdfExportService;
import com.renosmart.service.RecommendationService;
import com.renosmart.service.RecommendationService.RecommendationOption;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class ContractorWorkflowPanel extends JPanel {
    private final Contractor contractor;
    private final Runnable onLogout;

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final ProjectDAO projectDAO = new ProjectDAO();
    private final RoomDAO roomDAO = new RoomDAO();
    private final MaterialDAO materialDAO = new MaterialDAO();
    private final QuotationDAO quotationDAO = new QuotationDAO();
    private final RecommendationService recommendationService = new RecommendationService();
    private final ChartService chartService = new ChartService();
    private final PdfExportService pdfExportService = new PdfExportService();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(cardLayout);

    // Dashboard KPI Labels
    private final JLabel kpiProjectsLabel = new JLabel("0");
    private final JLabel kpiCustomersLabel = new JLabel("0");
    private final JLabel kpiQuotesLabel = new JLabel("0");

    // Customer & Project State
    private List<Customer> customers;
    private List<Material> allMaterials;
    private Project activeProject;
    private Customer activeCustomer;
    private RenovationService activeService;

    private final JComboBox<Customer> customerCombo = new JComboBox<>();
    private final JTextField custNameField = new JTextField(14);
    private final JTextField custPhoneField = new JTextField(12);
    private final JTextField custAddressField = new JTextField(16);

    private final JTextField projNameField = new JTextField("Living room", 14);
    private final JTextField projBudgetField = new JTextField("450.00", 10);
    private final JTextField lenField = new JTextField("5.0", 6);
    private final JTextField widField = new JTextField("4.0", 6);
    private final JTextField hgtField = new JTextField("3.0", 6);
    private final JTextField coatsField = new JTextField("2", 5);
    private final JComboBox<String> serviceTypeCombo = new JComboBox<>(new String[]{"Wall Painting", "Floor Tiling"});
    private final JComboBox<Material> materialSelectCombo = new JComboBox<>();

    // Material & Rates UI
    private final DefaultTableModel materialTableModel =
            new DefaultTableModel(new String[]{"ID", "Category", "Material Name", "Unit Price (RM)", "Coverage (m2/L)", "Tile Area (m2)", "Wastage (%)"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
    private final JTable materialTable = new JTable(materialTableModel);
    private final JTextField editPriceField = new JTextField(8);
    private final JTextField editCoverageField = new JTextField(8);
    private final JTextField editPaintLabourField = new JTextField("4.00", 8);
    private final JTextField editTileLabourField = new JTextField("12.00", 8);

    // Review Estimate UI
    private final JLabel revMaterialLabel = new JLabel();
    private final JLabel revLabourLabel = new JLabel();
    private final JLabel revTotalLabel = new JLabel();
    private final JLabel revBudgetLeftLabel = new JLabel();
    private final JPanel revChartsPanel = new JPanel(new GridLayout(1, 2, 12, 0));

    // Quotations List UI
    private List<Quotation> savedQuotations;
    private final DefaultTableModel quoteTableModel =
            new DefaultTableModel(new String[]{"Quote ID", "Customer", "Project", "Material (RM)", "Labour (RM)", "Total (RM)"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
    private final JTable quoteTable = new JTable(quoteTableModel);

    public ContractorWorkflowPanel(Contractor contractor, Runnable onLogout) {
        this.contractor = contractor;
        this.onLogout = onLogout;

        setLayout(new BorderLayout());
        setBackground(UiTheme.BG_LIGHT);

        JButton logoutBtn = UiTheme.createPrimaryButton("Log Out");
        logoutBtn.addActionListener(e -> this.onLogout.run());
        add(UiTheme.createHeaderBar(contractor.getDashboardTitle(), logoutBtn), BorderLayout.NORTH);

        // Top Navigation Bar
        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        navBar.setBackground(UiTheme.ACCENT_SAGE);
        navBar.setBorder(new EmptyBorder(4, 16, 4, 16));

        JButton navDash = UiTheme.createPrimaryButton("Dashboard");
        JButton navCustProj = UiTheme.createPrimaryButton("Customer & Project");
        JButton navRates = UiTheme.createPrimaryButton("Material & Rates");
        JButton navQuotes = UiTheme.createPrimaryButton("Quotations");

        navDash.addActionListener(e -> { refreshDashboard(); cardLayout.show(contentArea, "DASHBOARD"); });
        navCustProj.addActionListener(e -> { loadCustomersAndMaterials(); cardLayout.show(contentArea, "CUST_PROJ"); });
        navRates.addActionListener(e -> { loadMaterialsAndRates(); cardLayout.show(contentArea, "RATES"); });
        navQuotes.addActionListener(e -> { loadQuotationsTable(); cardLayout.show(contentArea, "QUOTATIONS"); });

        navBar.add(navDash);
        navBar.add(navCustProj);
        navBar.add(navRates);
        navBar.add(navQuotes);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.add(navBar, BorderLayout.NORTH);

        contentArea.setBackground(UiTheme.BG_LIGHT);
        contentArea.setBorder(new EmptyBorder(16, 20, 16, 20));
        contentArea.add(buildDashboardPanel(), "DASHBOARD");
        contentArea.add(buildCustomerProjectPanel(), "CUST_PROJ");
        contentArea.add(buildMaterialRatesPanel(), "RATES");
        contentArea.add(buildReviewEstimatePanel(), "REVIEW");
        contentArea.add(buildQuotationsPanel(), "QUOTATIONS");

        centerWrapper.add(contentArea, BorderLayout.CENTER);
        add(centerWrapper, BorderLayout.CENTER);

        refreshDashboard();
        cardLayout.show(contentArea, "DASHBOARD");
    }

    // --- SCREEN 2: CONTRACTOR DASHBOARD ---
    private JPanel buildDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(UiTheme.BG_LIGHT);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        kpiGrid.setBackground(UiTheme.BG_LIGHT);
        kpiGrid.add(createKpiCard("Active Projects", kpiProjectsLabel));
        kpiGrid.add(createKpiCard("Total Customers", kpiCustomersLabel));
        kpiGrid.add(createKpiCard("Saved Quotations", kpiQuotesLabel));

        panel.add(kpiGrid, BorderLayout.NORTH);

        JPanel quickActions = UiTheme.createCardPanel();
        quickActions.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 10));
        JButton manageCustBtn = UiTheme.createSolidButton("Manage Customers & New Estimate");
        manageCustBtn.addActionListener(e -> { loadCustomersAndMaterials(); cardLayout.show(contentArea, "CUST_PROJ"); });

        JButton updateRatesBtn = UiTheme.createPrimaryButton("Update Material & Labour Rates");
        updateRatesBtn.addActionListener(e -> { loadMaterialsAndRates(); cardLayout.show(contentArea, "RATES"); });

        quickActions.add(manageCustBtn);
        quickActions.add(updateRatesBtn);
        panel.add(quickActions, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createKpiCard(String title, JLabel valueLabel) {
        JPanel card = UiTheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 8));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UiTheme.FONT_SUBHEADER);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(UiTheme.PRIMARY_GREEN);
        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void refreshDashboard() {
        try {
            int projCount = projectDAO.getProjectsByUser(contractor.getUserId()).size();
            int custCount = customerDAO.getCustomersByContractor(contractor.getUserId()).size();
            int quoteCount = quotationDAO.getQuotationsByUser(contractor.getUserId()).size();

            kpiProjectsLabel.setText(String.valueOf(projCount));
            kpiCustomersLabel.setText(String.valueOf(custCount));
            kpiQuotesLabel.setText(String.valueOf(quoteCount));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error refreshing dashboard: " + ex.getMessage());
        }
    }

    // --- SCREEN 3: CUSTOMER & PROJECT ---
    private JPanel buildCustomerProjectPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UiTheme.BG_LIGHT);

        // Top: Add New Customer
        JPanel addCustCard = UiTheme.createCardPanel();
        addCustCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));
        addCustCard.add(new JLabel("New Customer Name:"));
        addCustCard.add(custNameField);
        addCustCard.add(new JLabel("Phone:"));
        addCustCard.add(custPhoneField);
        addCustCard.add(new JLabel("Address:"));
        addCustCard.add(custAddressField);

        JButton addCustBtn = UiTheme.createPrimaryButton("+ Add Customer");
        addCustBtn.addActionListener(e -> handleAddCustomer());
        addCustCard.add(addCustBtn);
        panel.add(addCustCard, BorderLayout.NORTH);

        // Center: Project & Room Form
        JPanel formCard = UiTheme.createCardPanel();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        serviceTypeCombo.addActionListener(e -> filterContractorMaterials());

        gbc.gridx = 0; gbc.gridy = 0; formCard.add(new JLabel("Select Customer:"), gbc);
        gbc.gridx = 1; formCard.add(customerCombo, gbc);
        gbc.gridx = 2; formCard.add(new JLabel("Project / Room Name:"), gbc);
        gbc.gridx = 3; formCard.add(projNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formCard.add(new JLabel("Customer Budget (RM):"), gbc);
        gbc.gridx = 1; formCard.add(projBudgetField, gbc);
        gbc.gridx = 2; formCard.add(new JLabel("Service Type:"), gbc);
        gbc.gridx = 3; formCard.add(serviceTypeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formCard.add(new JLabel("Length / Width (m):"), gbc);
        JPanel lwPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        lwPanel.setBackground(Color.WHITE);
        lwPanel.add(lenField); lwPanel.add(new JLabel("x")); lwPanel.add(widField);
        gbc.gridx = 1; formCard.add(lwPanel, gbc);

        gbc.gridx = 2; formCard.add(new JLabel("Height (m) / Coats:"), gbc);
        JPanel hcPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        hcPanel.setBackground(Color.WHITE);
        hcPanel.add(hgtField); hcPanel.add(new JLabel("Coats:")); hcPanel.add(coatsField);
        gbc.gridx = 3; formCard.add(hcPanel, gbc);

        gbc.gridx = 0; gbc.gridy = 3; formCard.add(new JLabel("Select Material:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2; formCard.add(materialSelectCombo, gbc);

        JButton openEstBtn = UiTheme.createSolidButton("Open Estimate");
        openEstBtn.addActionListener(e -> handleContractorCalculate());
        gbc.gridx = 3; gbc.gridwidth = 1; formCard.add(openEstBtn, gbc);

        panel.add(formCard, BorderLayout.CENTER);
        return panel;
    }

    private void loadCustomersAndMaterials() {
        try {
            customers = customerDAO.getCustomersByContractor(contractor.getUserId());
            customerCombo.removeAllItems();
            for (Customer c : customers) {
                customerCombo.addItem(c);
            }
            allMaterials = materialDAO.getAllMaterials();
            filterContractorMaterials();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading customers/materials: " + ex.getMessage());
        }
    }

    private void filterContractorMaterials() {
        if (allMaterials == null) return;
        boolean painting = "Wall Painting".equals(serviceTypeCombo.getSelectedItem());
        coatsField.setEnabled(painting);
        String cat = painting ? "WALL_PAINT" : "FLOOR_TILE";
        materialSelectCombo.removeAllItems();
        for (Material m : allMaterials) {
            if (m.getCategory().equalsIgnoreCase(cat)) {
                materialSelectCombo.addItem(m);
            }
        }
    }

    private void handleAddCustomer() {
        String name = custNameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Customer name is required.");
            return;
        }
        try {
            Customer created = customerDAO.addCustomer(new Customer(
                    0, contractor.getUserId(), name, custPhoneField.getText().trim(), "", custAddressField.getText().trim()
            ));
            custNameField.setText("");
            custPhoneField.setText("");
            custAddressField.setText("");
            loadCustomersAndMaterials();
            customerCombo.setSelectedItem(created);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding customer: " + ex.getMessage());
        }
    }

    private void handleContractorCalculate() {
        try {
            activeCustomer = (Customer) customerCombo.getSelectedItem();
            if (activeCustomer == null) {
                JOptionPane.showMessageDialog(this, "Please select or add a customer first.");
                return;
            }
            String pName = projNameField.getText().trim();
            double budget = Double.parseDouble(projBudgetField.getText().trim());
            double len = Double.parseDouble(lenField.getText().trim());
            double wid = Double.parseDouble(widField.getText().trim());
            double hgt = Double.parseDouble(hgtField.getText().trim());
            int coats = Integer.parseInt(coatsField.getText().trim());

            Material mat = (Material) materialSelectCombo.getSelectedItem();
            if (pName.isEmpty() || mat == null || budget <= 0 || len <= 0 || wid <= 0 || hgt <= 0) {
                JOptionPane.showMessageDialog(this, "Enter valid positive dimensions, budget, and material.");
                return;
            }

            activeProject = projectDAO.createProject(
                    new Project(0, contractor.getUserId(), activeCustomer.getCustomerId(), pName, budget, "Draft"));
            Room room = roomDAO.saveOrUpdateRoom(
                    new Room(0, activeProject.getProjectId(), pName, len, wid, hgt, 0.0, 0.0));

            boolean painting = "Wall Painting".equals(serviceTypeCombo.getSelectedItem());
            String type = painting ? "PAINTING" : "TILING";
            int serviceId = materialDAO.getServiceIdByType(type);
            double labourRate = materialDAO.getLabourRateByServiceType(type);

            activeService = painting
                    ? new PaintingService(serviceId, room, mat, labourRate, coats)
                    : new TilingService(serviceId, room, mat, labourRate);

            refreshReviewPanel();
            cardLayout.show(contentArea, "REVIEW");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric values.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error creating estimate: " + ex.getMessage());
        }
    }

    // --- SCREEN 4: MATERIAL & RATES ---
    private JPanel buildMaterialRatesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UiTheme.BG_LIGHT);

        JPanel tableCard = UiTheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 8));
        JLabel title = new JLabel("4. Material Catalog & Labour Rates");
        title.setFont(UiTheme.FONT_SUBHEADER);
        tableCard.add(title, BorderLayout.NORTH);

        materialTable.setRowHeight(25);
        materialTable.getSelectionModel().addListSelectionListener(e -> {
            int row = materialTable.getSelectedRow();
            if (row >= 0 && allMaterials != null) {
                Material m = allMaterials.get(row);
                editPriceField.setText(String.valueOf(m.getUnitPrice()));
                editCoverageField.setText(String.valueOf(m.getCoverageRate()));
            }
        });
        tableCard.add(new JScrollPane(materialTable), BorderLayout.CENTER);

        JPanel editBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        editBar.setBackground(Color.WHITE);
        editBar.add(new JLabel("Selected Unit Price (RM):"));
        editBar.add(editPriceField);
        editBar.add(new JLabel("Coverage (m2/L):"));
        editBar.add(editCoverageField);
        editBar.add(new JLabel("Painting Labour/m2:"));
        editBar.add(editPaintLabourField);
        editBar.add(new JLabel("Tiling Labour/m2:"));
        editBar.add(editTileLabourField);

        JButton saveRatesBtn = UiTheme.createSolidButton("Save Rates");
        saveRatesBtn.addActionListener(e -> handleSaveRates());
        editBar.add(saveRatesBtn);

        tableCard.add(editBar, BorderLayout.SOUTH);
        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private void loadMaterialsAndRates() {
        try {
            allMaterials = materialDAO.getAllMaterials();
            materialTableModel.setRowCount(0);
            for (Material m : allMaterials) {
                materialTableModel.addRow(new Object[]{
                        m.getMaterialId(), m.getCategory(), m.getMaterialName(),
                        String.format("%.2f", m.getUnitPrice()),
                        String.format("%.2f", m.getCoverageRate()),
                        String.format("%.4f", m.getTileAreaSqm()),
                        String.format("%.1f", m.getWastagePercent())
                });
            }
            editPaintLabourField.setText(String.format("%.2f", materialDAO.getLabourRateByServiceType("PAINTING")));
            editTileLabourField.setText(String.format("%.2f", materialDAO.getLabourRateByServiceType("TILING")));
            if (!allMaterials.isEmpty()) {
                materialTable.setRowSelectionInterval(0, 0);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading rates: " + ex.getMessage());
        }
    }

    private void handleSaveRates() {
        try {
            double paintLab = Double.parseDouble(editPaintLabourField.getText().trim());
            double tileLab = Double.parseDouble(editTileLabourField.getText().trim());
            if (paintLab <= 0 || tileLab <= 0) throw new NumberFormatException();

            materialDAO.updateLabourRate("PAINTING", paintLab);
            materialDAO.updateLabourRate("TILING", tileLab);

            int row = materialTable.getSelectedRow();
            if (row >= 0 && allMaterials != null) {
                Material m = allMaterials.get(row);
                double newPrice = Double.parseDouble(editPriceField.getText().trim());
                double newCov = Double.parseDouble(editCoverageField.getText().trim());
                if (newPrice <= 0 || newCov < 0) throw new NumberFormatException();
                materialDAO.updateMaterialRates(m.getMaterialId(), newPrice, newCov, m.getTileAreaSqm(), m.getWastagePercent());
            }

            loadMaterialsAndRates();
            JOptionPane.showMessageDialog(this, "Material and labour rates updated successfully!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid positive numbers for prices and rates.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving rates: " + ex.getMessage());
        }
    }

    // --- SCREEN 5: REVIEW ESTIMATE ---
    private JPanel buildReviewEstimatePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UiTheme.BG_LIGHT);

        JPanel card = UiTheme.createCardPanel();
        card.setLayout(new GridLayout(2, 2, 14, 8));
        revMaterialLabel.setFont(UiTheme.FONT_BODY);
        revLabourLabel.setFont(UiTheme.FONT_BODY);
        revTotalLabel.setFont(UiTheme.FONT_SUBHEADER);
        revBudgetLeftLabel.setFont(UiTheme.FONT_BOLD);

        card.add(revMaterialLabel);
        card.add(revLabourLabel);
        card.add(revTotalLabel);
        card.add(revBudgetLeftLabel);
        panel.add(card, BorderLayout.NORTH);

        revChartsPanel.setBackground(UiTheme.BG_LIGHT);
        panel.add(revChartsPanel, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(UiTheme.BG_LIGHT);

        JButton recBtn = UiTheme.createPrimaryButton("Apply Best Budget Alternative");
        recBtn.addActionListener(e -> handleApplyContractorRecommendation());

        JButton saveQuoteBtn = UiTheme.createSolidButton("Save Quotation");
        saveQuoteBtn.addActionListener(e -> handleSaveContractorQuotation());

        actions.add(recBtn);
        actions.add(saveQuoteBtn);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshReviewPanel() {
        double mat = activeService.calculateMaterialCost();
        double lab = activeService.calculateLabourCost();
        double total = activeService.calculateTotalCost();
        double left = activeProject.getBudget() - total;

        revMaterialLabel.setText(String.format("Material (%s): RM %.2f", activeService.getMaterial().getMaterialName(), mat));
        revLabourLabel.setText(String.format("Labour: RM %.2f", lab));
        revTotalLabel.setText(String.format("Total: RM %.2f", total));
        revBudgetLeftLabel.setForeground(left >= 0 ? UiTheme.SUCCESS_GREEN : UiTheme.DANGER_RED);
        revBudgetLeftLabel.setText(left >= 0
                ? String.format("Budget Left: RM %.2f", left)
                : String.format("Over Budget: RM %.2f", Math.abs(left)));

        revChartsPanel.removeAll();
        revChartsPanel.add(chartService.createCostBreakdownPiePanel(mat, lab));
        revChartsPanel.add(chartService.createBudgetComparisonBarPanel(total, activeProject.getBudget()));
        revChartsPanel.revalidate();
        revChartsPanel.repaint();
    }

    private void handleApplyContractorRecommendation() {
        try {
            List<RecommendationOption> opts = recommendationService.findAffordableAlternatives(
                    activeService, activeProject.getBudget(), materialDAO.getAllMaterials());
            if (opts.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No lower-cost alternative fits within the customer's budget.");
                return;
            }
            RecommendationOption best = opts.getFirst();
            activeService = activeService.withMaterial(best.material());
            refreshReviewPanel();
            JOptionPane.showMessageDialog(this,
                    "Applied " + best.material().getMaterialName() +
                            " (New Total: RM " + String.format("%.2f", best.estimatedTotal()) + ")");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Recommendation error: " + ex.getMessage());
        }
    }

    private void handleSaveContractorQuotation() {
        try {
            Quotation saved = quotationDAO.saveQuotation(activeProject.getProjectId(), activeService);
            JOptionPane.showMessageDialog(this, "Quotation " + saved.getQuoteCode() + " saved!");
            loadQuotationsTable();
            cardLayout.show(contentArea, "QUOTATIONS");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving quotation: " + ex.getMessage());
        }
    }

    // --- SCREEN 6: QUOTATIONS & EXPORT PDF ---
    private JPanel buildQuotationsPanel() {
        JPanel card = UiTheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JLabel title = new JLabel("6. Saved Quotations");
        title.setFont(UiTheme.FONT_SUBHEADER);
        card.add(title, BorderLayout.NORTH);

        quoteTable.setRowHeight(26);
        quoteTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        card.add(new JScrollPane(quoteTable), BorderLayout.CENTER);

        JButton exportBtn = UiTheme.createSolidButton("Export PDF");
        exportBtn.addActionListener(e -> handleExportSelectedQuotation());
        card.add(exportBtn, BorderLayout.SOUTH);

        return card;
    }

    private void loadQuotationsTable() {
        try {
            savedQuotations = quotationDAO.getQuotationsByUser(contractor.getUserId());
            quoteTableModel.setRowCount(0);
            for (Quotation q : savedQuotations) {
                quoteTableModel.addRow(new Object[]{
                        q.getQuoteCode(),
                        q.getCustomerName() != null ? q.getCustomerName() : "-",
                        q.getProjectName(),
                        String.format("%.2f", q.getTotalMaterialCost()),
                        String.format("%.2f", q.getTotalLabourCost()),
                        String.format("%.2f", q.getGrandTotal())
                });
            }
            if (!savedQuotations.isEmpty()) {
                quoteTable.setRowSelectionInterval(0, 0);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading quotations: " + ex.getMessage());
        }
    }

    private void handleExportSelectedQuotation() {
        int row = quoteTable.getSelectedRow();
        if (row < 0 || savedQuotations == null || savedQuotations.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a quotation from the table first.");
            return;
        }
        Quotation selected = savedQuotations.get(row);
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(selected.getQuoteCode() + "_Customer_Quotation.pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = chooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".pdf")) {
                    file = new File(file.getAbsolutePath() + ".pdf");
                }
                pdfExportService.exportSummaryQuotationToPdf(file, selected, contractor.getFullName());
                JOptionPane.showMessageDialog(this, "Quotation PDF exported to:\n" + file.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "PDF export failed: " + ex.getMessage());
            }
        }
    }
}