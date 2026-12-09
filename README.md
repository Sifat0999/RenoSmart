# RenoSmart - Intelligent Home Renovation Cost Estimation and Recommendation System

**Course:** BAXU 3113 Object Oriented Programming (Universiti Teknikal Malaysia Melaka)  
**Group:** S2G1  
**Team Members:**
1. Sohanul Islam Sifat (Leader) - B152510354
2. Ratul Hasan Eleash - B152510372
3. Ogunkayode Prince Kayode - B152510398

## Tech Stack
* **Language & GUI:** Java 21, Java Swing (MVC Architecture)
* **Database:** MySQL 8 (`renosmart_db`) via MySQL Connector/J
* **Libraries:** JFreeChart (Cost & Budget Charts), Apache PDFBox (Quotation PDF Export)

## Setup Instructions
1. **Database Setup:** Open MySQL Workbench and execute the SQL script inside the `dbscript/` folder to create `renosmart_db` and seed sample records.
2. **Database Credentials:** Open `src/main/java/com/renosmart/util/DatabaseConnection.java` and set `PASSWORD` to your local MySQL `root` password.
3. **Run Application:** Open the project in IntelliJ IDEA, let Maven download dependencies from `pom.xml`, and run `src/main/java/com/renosmart/Main.java`.

## Demo Accounts
* **Homeowner:** `home@demo.test` / `123456`
* **Contractor:** `staff@demo.test` / `123456`
