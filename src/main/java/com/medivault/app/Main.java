package com.medivault.app;

import com.medivault.service.MediVaultService;

import javax.swing.SwingUtilities;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        MediVaultService service = new MediVaultService();

        if (args.length > 0 && "--cli".equalsIgnoreCase(args[0])) {
            ConsoleMain.start(service);
            return;
        }

        SwingUtilities.invokeLater(() -> new MediVaultDesktopApp(service).setVisible(true));
    }
}
