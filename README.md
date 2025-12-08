# Project Setup

This project uses **Java 25** and **JavaFX 25**. Follow the steps below to run it in IntelliJ.

---

## Prerequisites

- **Java JDK 25** installed
- **JavaFX 25** downloaded

---

## Setup Instructions

1. **Download the project folder** and open it in IntelliJ.

2. **Add JavaFX libraries:**  
   - Go to `File > Project Structure > Libraries`.  
   - Click the **+** button and select the `lib` folder inside your JavaFX 25 download.  
   - Click **+** again and add the `src` zip from the JavaFX folder.

3. **Set VM options for running the project:**  
   - Click the **three dots** next to the Run/Debug icons (top-right).  
   - Choose **Run with Parameters > Modify Options > Add VM options**.

4. **Enter the VM options:**  

   - **Windows:**  
     ```
     --module-path "../YOUR_JAVAFX_FOLDER_PATH/javafx-sdk-25/lib" --add-modules javafx.controls,javafx.fxml
     ```  
   - **Mac:**  
     ```
     --module-path ../YOUR_JAVAFX_FOLDER_PATH/javafx-sdk-25/lib --add-modules javafx.controls,javafx.fxml
     ```

5. **Run the project.**  
