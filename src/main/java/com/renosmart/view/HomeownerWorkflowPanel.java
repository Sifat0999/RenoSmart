package com.renosmart.view;

import com.renosmart.dao.MaterialDAO;
import com.renosmart.dao.ProjectDAO;
import com.renosmart.dao.QuotationDAO;
import com.renosmart.dao.RoomDAO;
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

public class HomeownerWorkflowPanel extends JPanel {
    private final Homeowner homeowner;
    private final Runnable onLogout;

    private final ProjectDAO projectDAO = new ProjectDAO();
    private final RoomDAO roomDAO = new RoomDAO();
    private final MaterialDAO materialDAO = new MaterialDAO();
    private final QuotationDAO quotationDAO = new QuotationDAO();
    private final RecommendationService recommendationService = new RecommendationService();
    private final ChartService chartService = new ChartService();
    private final PdfExportService pdfExportService = new PdfExportService();

    private final CardLayout stepCards = new CardLayout();
    private final JPanel bodyPanel = new JPanel(stepCards);

    // Active workflow state
    private List<Project> userProjects;
    private Project selectedProject;
    private Room currentRoom;
    private RenovationService currentService;
    private List<RecommendationOption> currentRecommendations;
    private Quotation savedQuotation;

    // Step 2: My Projects UI
    private final DefaultTableModel projectTableModel =
            new DefaultTableModel(new String[]{"ID", "Project Name", "Budget (RM)", "Status"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
    private final JTable projectTable = new JTable(projectTableModel);
    private final JTextField newProjectNameField = new JTextField(16);
    private final JTextField newProjectBudgetField = new JTextField(10);

    // Step 3: Room & Service UI
    private final JTextField lengthField = new JTextField("5.0", 8);
    private final JTextField widthField = new JTextField("4.0", 8);
    private final JTextField heightField = new JTextField("3.0", 8);
    private final JTextField doorAreaField = new JTextField("0.0", 8);
    private final JTextField windowAreaField = new JTextField("0.0", 8);
    private final JComboBox<String> serviceCombo = new JComboBox<>(new String[]{"Wall painting", "Floor tiling"});
    private final JComboBox<Material> materialCombo = new JComboBox<>();
    private final JTextField coatsField = new JTextField("2", 8);

    // Step 4: Cost Estimate UI
    private final JLabel estAreaLabel = new JLabel();
    private final JLabel estQtyLabel = new JLabel();
    private final JLabel estMatCostLabel = new JLabel();
    private final JLabel estLabourCostLabel = new JLabel();
    private final JLabel estTotalLabel = new JLabel();
    private final JLabel estBudgetBanner = new JLabel();
    private final JPanel chartsContainer = new JPanel(new GridLayout(1, 2, 12, 0));

    // Step 5: Recommendations UI
    private final DefaultTableModel recTableModel =
            new DefaultTableModel(new String[]{"Material Option", "Unit Price (RM)", "New Total (RM)", "Savings (RM)", "Budget Left (RM)"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
    private final JTable recTable = new JTable(recTableModel);

    // Step 6: Quotation UI
    private final JLabel quoteIdLabel = new JLabel("Pending Save");
    private final JLabel quoteProjectLabel = new JLabel();
    private final JLabel quoteMaterialLabel = new JLabel();
    private final JLabel quoteTotalLabel = new JLabel();
    private final JLabel quoteRemainingLabel = new JLabel();

    public HomeownerWorkflowPanel(Homeowner homeowner, Runnable onLogout) {
        this.homeowner = homeowner;
        this.onLogout = onLogout;

        setLayout(new BorderLayout());
        setBackground(UiTheme.BG_LIGHT);

        JButton logoutBtn = UiTheme.createPrimaryButton("Log Out");
        logoutBtn.addActionListener(e -> this.onLogout.run());
        add(UiTheme.createHeaderBar(homeowner.getDashboardTitle(), logoutBtn), BorderLayout.NORTH);

        bodyPanel.setBackground(UiTheme.BG_LIGHT);
        bodyPanel.setBorder(new EmptyBorder(18, 22, 18, 22));

        bodyPanel.add(buildMyProjectsStep(), "PROJECTS");
        bodyPanel.add(buildRoomAndServiceStep(), "ROOM_SERVICE");
        bodyPanel.add(buildCostEstimateStep(), "ESTIMATE");
        bodyPanel.add(buildRecommendationsStep(), "RECOMMENDATIONS");
        bodyPanel.add(buildQuotationStep(), "QUOTATION");

        add(bodyPanel, BorderLayout.CENTER);
        loadProjectsTable();
        stepCards.show(bodyPanel, "PROJECTS");
    }

    // --- SCREEN 2: MY PROJECTS ---
    private JPanel buildMyProjectsStep() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(UiTheme.BG_LIGHT);

        JPanel createCard = UiTheme.createCardPanel();
        createCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 4));
        createCard.add(new JLabel("New Project Name:"));
        createCard.add(newProjectNameField);
        createCard.add(new JLabel("Target Budget (RM):"));
        createCard.add(newProjectBudgetField);

        JButton addBtn = UiTheme.createPrimaryButton("+ Create Project");
        addBtn.addActionListener(e -> handleCreateProject());
        createCard.add(addBtn);

        panel.add(createCard, BorderLayout.NORTH);

        JPanel listCard = UiTheme.createCardPanel();
        listCard.setLayout(new BorderLayout(0, 10));
        JLabel title = new JLabel("2. My Projects (Select a project and click Open Project)");
        title.setFont(UiTheme.FONT_SUBHEADER);
        listCard.add(title, BorderLayout.NORTH);

        projectTable.setRowHeight(26);
        projectTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listCard.add(new JScrollPane(projectTable), BorderLayout.CENTER);

        JButton openBtn = UiTheme.createSolidButton("Open Project");
        openBtn.addActionListener(e -> handleOpenProject());
        listCard.add(openBtn, BorderLayout.SOUTH);

        panel.add(listCard, BorderLayout.CENTER);
        return panel;
    }

    private void loadProjectsTable() {
        try {
            userProjects = projectDAO.getProjectsByUser(homeowner.getUserId());
            projectTableModel.setRowCount(0);
            for (Project p : userProjects) {
                projectTableModel.addRow(new Object[]{
                        p.getProjectId(), p.getProjectName(), String.format("%.2f", p.getBudget()), p.getStatus()
                });
            }
            if (!userProjects.isEmpty()) {
                projectTable.setRowSelectionInterval(0, 0);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading projects: " + ex.getMessage());
        }
    }

    private void handleCreateProject() {
        String name = newProjectNameField.getText().trim();
        String budgetText = newProjectBudgetField.getText().trim();
        if (name.isEmpty() || budgetText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter both project name and budget.");
            return;
        }
        try {
            double budget = Double.parseDouble(budgetText);
            if (budget <= 0) throw new NumberFormatException();
            projectDAO.createProject(new Project(0, homeowner.getUserId(), null, name, budget, "Draft"));
            newProjectNameField.setText("");
            newProjectBudgetField.setText("");
            loadProjectsTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Budget must be a positive number.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void handleOpenProject() {
        int row = projectTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a project first.");
            return;
        }
        selectedProject = userProjects.get(row);
        try {
            currentRoom = roomDAO.getRoomByProject(selectedProject.getProjectId());
            if (currentRoom != null) {
                lengthField.setText(String.valueOf(currentRoom.getLengthM()));
                widthField.setText(String.valueOf(currentRoom.getWidthM()));
                heightField.setText(String.valueOf(currentRoom.getHeightM()));
                doorAreaField.setText(String.valueOf(currentRoom.getDoorAreaSqm()));
                windowAreaField.setText(String.valueOf(currentRoom.getWindowAreaSqm()));
            }
            reloadMaterialCombo();
            stepCards.show(bodyPanel, "ROOM_SERVICE");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading project room: " + ex.getMessage());
        }
    }

    // --- SCREEN 3: ROOM & SERVICE ---
    private JPanel buildRoomAndServiceStep() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setBackground(UiTheme.BG_LIGHT);

        JPanel card = UiTheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 14));

        JLabel title = new JLabel("3. Room & Service Specifications");
        title.setFont(UiTheme.FONT_SUBHEADER);
        card.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        serviceCombo.addActionListener(e -> {
            boolean isPainting = "Wall painting".equals(serviceCombo.getSelectedItem());
            coatsField.setEnabled(isPainting);
            reloadMaterialCombo();
        });

        addFormRow(form, gbc, 0, "Length (m):", lengthField, "Width (m):", widthField);
        addFormRow(form, gbc, 1, "Height (m):", heightField, "Number of Coats:", coatsField);
        addFormRow(form, gbc, 2, "Door Area (m2):", doorAreaField, "Window Area (m2):", windowAreaField);

        gbc.gridx = 0; gbc.gridy = 3;
        form.add(new JLabel("Service Type:"), gbc);
        gbc.gridx = 1;
        form.add(serviceCombo, gbc);

        gbc.gridx = 2;
        form.add(new JLabel("Material:"), gbc);
        gbc.gridx = 3;
        form.add(materialCombo, gbc);

        card.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Color.WHITE);
        JButton backBtn = UiTheme.createPrimaryButton("< Back to Projects");
        backBtn.addActionListener(e -> stepCards.show(bodyPanel, "PROJECTS"));

        JButton calcBtn = UiTheme.createSolidButton("Calculate");
        calcBtn.addActionListener(e -> handleCalculateEstimate());

        actions.add(backBtn);
        actions.add(calcBtn);
        card.add(actions, BorderLayout.SOUTH);

        wrapper.add(card, BorderLayout.NORTH);
        return wrapper;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row,
                            String l1, JComponent c1, String l2, JComponent c2) {
        gbc.gridy = row;
        gbc.gridx = 0; panel.add(new JLabel(l1), gbc);
        gbc.gridx = 1; panel.add(c1, gbc);
        gbc.gridx = 2; panel.add(new JLabel(l2), gbc);
        gbc.gridx = 3; panel.add(c2, gbc);
    }

    private void reloadMaterialCombo() {
        try {
            boolean isPainting = "Wall painting".equals(serviceCombo.getSelectedItem());
            String category = isPainting ? "WALL_PAINT" : "FLOOR_TILE";
            List<Material> list = materialDAO.getMaterialsByCategory(category);
            materialCombo.removeAllItems();
            for (Material m : list) {
                materialCombo.addItem(m);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading materials: " + ex.getMessage());
        }
    }

    private void handleCalculateEstimate() {
        try {
            double len = Double.parseDouble(lengthField.getText().trim());
            double wid = Double.parseDouble(widthField.getText().trim());
            double hgt = Double.parseDouble(heightField.getText().trim());
            double door = Double.parseDouble(doorAreaField.getText().trim());
            double win = Double.parseDouble(windowAreaField.getText().trim());
            int coats = Integer.parseInt(coatsField.getText().trim());

            if (len <= 0 || wid <= 0 || hgt <= 0 || door < 0 || win < 0 || coats <= 0) {
                JOptionPane.showMessageDialog(this, "Dimensions and coats must be positive values.");
                return;
            }

            Material selectedMat = (Material) materialCombo.getSelectedItem();
            if (selectedMat == null) {
                JOptionPane.showMessageDialog(this, "Please select a material.");
                return;
            }

            Room roomToSave = new Room(
                    currentRoom != null ? currentRoom.getRoomId() : 0,
                    selectedProject.getProjectId(),
                    selectedProject.getProjectName(),
                    len, wid, hgt, door, win
            );
            currentRoom = roomDAO.saveOrUpdateRoom(roomToSave);

            boolean isPainting = "Wall painting".equals(serviceCombo.getSelectedItem());
            String serviceType = isPainting ? "PAINTING" : "TILING";
            int serviceId = materialDAO.getServiceIdByType(serviceType);
            double labourRate = materialDAO.getLabourRateByServiceType(serviceType);

            currentService = isPainting
                    ? new PaintingService(serviceId, currentRoom, selectedMat, labourRate, coats)
                    : new TilingService(serviceId, currentRoom, selectedMat, labourRate);

            if (currentService.calculateNetArea() <= 0) {
                JOptionPane.showMessageDialog(this, "Door and window deductions exceed total wall area.");
                return;
            }

            refreshEstimateScreen();
            stepCards.show(bodyPanel, "ESTIMATE");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric dimensions.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Calculation error: " + ex.getMessage());
        }
    }

    // --- SCREEN 4: COST ESTIMATE + JFREECHART ---
    private JPanel buildCostEstimateStep() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UiTheme.BG_LIGHT);

        JPanel summaryCard = UiTheme.createCardPanel();
        summaryCard.setLayout(new BorderLayout(12, 10));

        JLabel title = new JLabel("4. Cost Estimate & Budget Monitoring");
        title.setFont(UiTheme.FONT_SUBHEADER);
        summaryCard.add(title, BorderLayout.NORTH);

        JPanel metrics = new JPanel(new GridLayout(3, 2, 16, 8));
        metrics.setBackground(Color.WHITE);
        estAreaLabel.setFont(UiTheme.FONT_BODY);
        estQtyLabel.setFont(UiTheme.FONT_BODY);
        estMatCostLabel.setFont(UiTheme.FONT_BODY);
        estLabourCostLabel.setFont(UiTheme.FONT_BODY);
        estTotalLabel.setFont(UiTheme.FONT_SUBHEADER);
        estBudgetBanner.setFont(UiTheme.FONT_BOLD);

        metrics.add(estAreaLabel);
        metrics.add(estQtyLabel);
        metrics.add(estMatCostLabel);
        metrics.add(estLabourCostLabel);
        metrics.add(estTotalLabel);
        metrics.add(estBudgetBanner);

        summaryCard.add(metrics, BorderLayout.CENTER);
        panel.add(summaryCard, BorderLayout.NORTH);

        chartsContainer.setBackground(UiTheme.BG_LIGHT);
        panel.add(chartsContainer, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(UiTheme.BG_LIGHT);

        JButton editRoomBtn = UiTheme.createPrimaryButton("< Edit Room & Service");
        editRoomBtn.addActionListener(e -> stepCards.show(bodyPanel, "ROOM_SERVICE"));

        JButton altBtn = UiTheme.createPrimaryButton("Find Alternatives");
        altBtn.addActionListener(e -> handleFindAlternatives());

        JButton proceedQuoteBtn = UiTheme.createSolidButton("Proceed to Quotation >");
        proceedQuoteBtn.addActionListener(e -> openQuotationScreen());

        actions.add(editRoomBtn);
        actions.add(altBtn);
        actions.add(proceedQuoteBtn);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshEstimateScreen() {
        double netArea = currentService.calculateNetArea();
        double qty = currentService.calculateMaterialQuantity();
        double matCost = currentService.calculateMaterialCost();
        double labCost = currentService.calculateLabourCost();
        double total = currentService.calculateTotalCost();
        double budget = selectedProject.getBudget();

        estAreaLabel.setText(String.format("Net Surface Area: %.2f m2", netArea));
        estQtyLabel.setText(String.format("Required Material: %.0f %s (%s)",
                qty, currentService.getQuantityUnit(), currentService.getMaterial().getMaterialName()));
        estMatCostLabel.setText(String.format("Material Cost: RM %.2f", matCost));
        estLabourCostLabel.setText(String.format("Labour Cost: RM %.2f", labCost));
        estTotalLabel.setText(String.format("Total Estimate: RM %.2f (Budget: RM %.2f)", total, budget));

        if (total > budget) {
            estBudgetBanner.setForeground(UiTheme.DANGER_RED);
            estBudgetBanner.setText(String.format("WARNING: Exceeds budget by RM %.2f!", total - budget));
        } else {
            estBudgetBanner.setForeground(UiTheme.SUCCESS_GREEN);
            estBudgetBanner.setText(String.format("WITHIN BUDGET: RM %.2f remaining", budget - total));
        }

        chartsContainer.removeAll();
        chartsContainer.add(chartService.createCostBreakdownPiePanel(matCost, labCost));
        chartsContainer.add(chartService.createBudgetComparisonBarPanel(total, budget));
        chartsContainer.revalidate();
        chartsContainer.repaint();
    }

    // --- SCREEN 5: RECOMMENDATIONS ---
    private JPanel buildRecommendationsStep() {
        JPanel card = UiTheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JLabel title = new JLabel("5. Budget-Based Material Recommendations");
        title.setFont(UiTheme.FONT_SUBHEADER);
        card.add(title, BorderLayout.NORTH);

        recTable.setRowHeight(26);
        recTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        card.add(new JScrollPane(recTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Color.WHITE);

        JButton keepBtn = UiTheme.createPrimaryButton("Keep Original Selection");
        keepBtn.addActionListener(e -> stepCards.show(bodyPanel, "ESTIMATE"));

        JButton applyBtn = UiTheme.createSolidButton("Apply Option");
        applyBtn.addActionListener(e -> handleApplyRecommendation());

        actions.add(keepBtn);
        actions.add(applyBtn);
        card.add(actions, BorderLayout.SOUTH);

        return card;
    }

    private void handleFindAlternatives() {
        try {
            List<Material> all = materialDAO.getAllMaterials();
            currentRecommendations = recommendationService.findAffordableAlternatives(
                    currentService, selectedProject.getBudget(), all);

            recTableModel.setRowCount(0);
            if (currentRecommendations.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No alternative materials in this category fit within RM " +
                                String.format("%.2f", selectedProject.getBudget()) + ".");
                return;
            }

            for (RecommendationOption opt : currentRecommendations) {
                recTableModel.addRow(new Object[]{
                        opt.material().getMaterialName(),
                        String.format("%.2f", opt.material().getUnitPrice()),
                        String.format("%.2f", opt.estimatedTotal()),
                        String.format("%.2f", opt.savings()),
                        String.format("%.2f", opt.remainingBudget())
                });
            }
            recTable.setRowSelectionInterval(0, 0);
            stepCards.show(bodyPanel, "RECOMMENDATIONS");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error finding alternatives: " + ex.getMessage());
        }
    }

    private void handleApplyRecommendation() {
        int row = recTable.getSelectedRow();
        if (row < 0 || currentRecommendations == null || currentRecommendations.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select an alternative option first.");
            return;
        }
        Material chosen = currentRecommendations.get(row).material();
        currentService = currentService.withMaterial(chosen);
        refreshEstimateScreen();
        openQuotationScreen();
    }

    // --- SCREEN 6: QUOTATION & PDF EXPORT ---
    private JPanel buildQuotationStep() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UiTheme.BG_LIGHT);

        JPanel card = UiTheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 14));

        JLabel title = new JLabel("6. Quotation Summary & PDF Export");
        title.setFont(UiTheme.FONT_SUBHEADER);
        card.add(title, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(5, 1, 0, 10));
        details.setBackground(Color.WHITE);
        quoteIdLabel.setFont(UiTheme.FONT_BOLD);
        quoteProjectLabel.setFont(UiTheme.FONT_BODY);
        quoteMaterialLabel.setFont(UiTheme.FONT_BODY);
        quoteTotalLabel.setFont(UiTheme.FONT_SUBHEADER);
        quoteRemainingLabel.setFont(UiTheme.FONT_BOLD);

        details.add(quoteIdLabel);
        details.add(quoteProjectLabel);
        details.add(quoteMaterialLabel);
        details.add(quoteTotalLabel);
        details.add(quoteRemainingLabel);
        card.add(details, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Color.WHITE);

        JButton backBtn = UiTheme.createPrimaryButton("< Back to Estimate");
        backBtn.addActionListener(e -> stepCards.show(bodyPanel, "ESTIMATE"));

        JButton saveBtn = UiTheme.createPrimaryButton("Save Quotation");
        saveBtn.addActionListener(e -> handleSaveQuotation());

        JButton exportBtn = UiTheme.createSolidButton("Export PDF");
        exportBtn.addActionListener(e -> handleExportPdf());

        actions.add(backBtn);
        actions.add(saveBtn);
        actions.add(exportBtn);
        card.add(actions, BorderLayout.SOUTH);

        wrapper.add(card, BorderLayout.NORTH);
        return wrapper;
    }

    private void openQuotationScreen() {
        savedQuotation = null;
        double total = currentService.calculateTotalCost();
        double left = selectedProject.getBudget() - total;

        quoteIdLabel.setText("Quote ID: (Click 'Save Quotation' to generate ID)");
        quoteProjectLabel.setText("Project: " + selectedProject.getProjectName() + " | Service: " + currentService.getServiceName());
        quoteMaterialLabel.setText(String.format("Material: %s (%.0f %s) | Material: RM %.2f | Labour: RM %.2f",
                currentService.getMaterial().getMaterialName(),
                currentService.calculateMaterialQuantity(),
                currentService.getQuantityUnit(),
                currentService.calculateMaterialCost(),
                currentService.calculateLabourCost()));
        quoteTotalLabel.setText(String.format("Total Cost: RM %.2f", total));
        quoteRemainingLabel.setForeground(left >= 0 ? UiTheme.SUCCESS_GREEN : UiTheme.DANGER_RED);
        quoteRemainingLabel.setText(String.format("Budget Left: RM %.2f", left));

        stepCards.show(bodyPanel, "QUOTATION");
    }

    private void handleSaveQuotation() {
        try {
            savedQuotation = quotationDAO.saveQuotation(selectedProject.getProjectId(), currentService);
            quoteIdLabel.setText("Quote ID: " + savedQuotation.getQuoteCode() + " (Saved to Database)");
            loadProjectsTable();
            JOptionPane.showMessageDialog(this, "Quotation " + savedQuotation.getQuoteCode() + " saved!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving quotation: " + ex.getMessage());
        }
    }

    private void handleExportPdf() {
        try {
            if (savedQuotation == null) {
                savedQuotation = quotationDAO.saveQuotation(selectedProject.getProjectId(), currentService);
                quoteIdLabel.setText("Quote ID: " + savedQuotation.getQuoteCode() + " (Saved to Database)");
                loadProjectsTable();
            }

            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File(savedQuotation.getQuoteCode() + "_Quotation.pdf"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".pdf")) {
                    file = new File(file.getAbsolutePath() + ".pdf");
                }
                pdfExportService.exportQuotationToPdf(file, savedQuotation, selectedProject, currentService, homeowner.getFullName());
                JOptionPane.showMessageDialog(this, "PDF exported successfully to:\n" + file.getAbsolutePath());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "PDF export failed: " + ex.getMessage());
        }
    }
}