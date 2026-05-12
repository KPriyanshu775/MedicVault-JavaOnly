package com.medivault.storage;

import com.medivault.exception.MedicVaultException;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class MediVaultStorage {
    private final Path filePath;

    public MediVaultStorage() {
        this(Path.of(System.getProperty("medivault.storage", "storage/medivault-desktop.dat")));
    }

    public MediVaultStorage(Path filePath) {
        this.filePath = filePath;
    }

    public MediVaultSnapshot load() {
        if (!Files.exists(filePath)) {
            return MediVaultSnapshot.empty();
        }

        try (ObjectInputStream inputStream = new ObjectInputStream(Files.newInputStream(filePath))) {
            Object snapshot = inputStream.readObject();
            if (snapshot instanceof MediVaultSnapshot medivaultSnapshot) {
                return medivaultSnapshot;
            }
            throw new MedicVaultException("Unsupported storage format in " + filePath);
        } catch (IOException | ClassNotFoundException ex) {
            throw new MedicVaultException("Failed to load Medic Vault data from " + filePath, ex);
        }
    }

    public void save(MediVaultSnapshot snapshot) {
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (ObjectOutputStream outputStream = new ObjectOutputStream(Files.newOutputStream(filePath))) {
                outputStream.writeObject(snapshot);
            }
        } catch (IOException ex) {
            throw new MedicVaultException("Failed to save Medic Vault data to " + filePath, ex);
        }
    }

    public Path getFilePath() {
        return filePath.toAbsolutePath();
    }
}
