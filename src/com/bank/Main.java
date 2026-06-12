package com.bank;

import com.bank.service.BankService;
import com.bank.service.BankServiceImpl;
import com.bank.ui.ConsoleUI;
import com.bank.ui.gui.BankingGUI;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Initialize services
        BankService bankService = new BankServiceImpl();

        // Check command-line options
        boolean useConsole = false;
        for (String arg : args) {
            if (arg.equalsIgnoreCase("--console") || arg.equalsIgnoreCase("-c")) {
                useConsole = true;
                break;
            }
        }

        if (useConsole) {
            ConsoleUI consoleUI = new ConsoleUI(bankService);
            consoleUI.start();
        } else {
            // Setup modern Flat Look and Feel if possible, else standard System Look and Feel
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Fallback silently to default Look and Feel
            }

            // Launch Desktop Application on the Event Dispatch Thread
            SwingUtilities.invokeLater(() -> {
                BankingGUI gui = new BankingGUI(bankService);
                gui.setVisible(true);
            });
        }
    }
}
