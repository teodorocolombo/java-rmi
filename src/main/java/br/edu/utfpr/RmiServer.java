package br.edu.utfpr;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class RmiServer {

    private final String rmiPath;
    private final ItemRepository repository;

    public RmiServer(String rmiPath, ItemRepository repository) {
        this.rmiPath = rmiPath;
        this.repository = repository;
    }

    public void start() {
        try {
            LocateRegistry.createRegistry(1099);

            Naming.rebind(rmiPath, repository);

            System.out.println("Server is ready.");
            while (true) {}
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
