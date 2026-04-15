@echo off
cd /d D:\JavaProject\exam-frontend\src\main\java
java -cp ".;D:\JavaProject\gson.jar" --module-path "C:\javafx-sdk-26\lib" --add-modules javafx.controls,javafx.fxml com.exam.Main
pause
