package br.edu.utfpr;

import java.rmi.Naming;

public class RmiClient {

    private final String rmiPath;
    private final InputReader inputReader;

    public RmiClient(String rmiPath, InputReader inputReader) {
        this.rmiPath = rmiPath;
        this.inputReader = inputReader;
    }

    public void start() {
        try {
            ItemRepository repository = (ItemRepository) Naming.lookup(rmiPath);
            RmiClientHandler handler = new RmiClientHandler(repository, inputReader);
            handler.handle();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
