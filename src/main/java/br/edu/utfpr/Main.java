package br.edu.utfpr;

import java.rmi.RemoteException;

public class Main {

    private static final String RMI_PATH = "rmi://localhost/EduardoTeodoro";

    public static void main(String[] args) throws RemoteException {

        SqliteItemRepository itemRepository = new SqliteItemRepository();
        InputReader inputReader = new InputReader();
        RmiServer rmiServer = new RmiServer(RMI_PATH, itemRepository);
        RmiClient rmiClient = new RmiClient(RMI_PATH, inputReader);

        switch (inputReader.readLaunchType()) {
            case 'C' -> rmiClient.start();
            case 'S' -> rmiServer.start();
            default -> System.out.println("Invalid input, aborting...");
        }

    }
}
