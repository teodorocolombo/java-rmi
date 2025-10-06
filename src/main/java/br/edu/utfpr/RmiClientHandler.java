package br.edu.utfpr;

import java.rmi.RemoteException;

public class RmiClientHandler {

    private final ItemRepository repository;
    private final InputReader inputReader;

    public RmiClientHandler(ItemRepository repository,
            InputReader inputReader) {
        this.repository = repository;
        this.inputReader = inputReader;
    }

    public void handle() {
        while (true) {
            switch (inputReader.readOperation()) {
                case 'C' -> handleCreate();
                case 'R' -> handleRead();
                case 'U' -> handleUpdate();
                case 'D' -> handleDelete();
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void handleCreate() {
        try {
            System.out.println("\n--- Create New Item ---");
            System.out.print("Enter product name: ");

            Item newItem = readItemFromInput();
            repository.insert(newItem);
            System.out.println("SUCCESS: Item '" + newItem.name() + "' was created successfully.");

        } catch (RemoteException e) {
            System.err.println("CLIENT ERROR: Could not complete create operation. Server might be down.");
        }
    }

    private void handleRead() {
        try {
            System.out.println("\n--- Read Item by Name ---");
            System.out.print("Enter product name to find: ");
            String name = inputReader.readProductName();
            String id = IdGenerator.getIdMd5(name);

            Item item = repository.read(id);

            if (item == null) {
                System.out.println("INFO: Item with name '" + name + "' not found.");
                return;
            }

            System.out.println("SUCCESS: Item found!");
            printItem(item);

        } catch (RemoteException e) {
            System.err.println("CLIENT ERROR: Could not complete read operation. Server might be down.");
            System.err.println("CLIENT ERROR: " + e);
        }
    }

    private void handleUpdate() {
        try {
            System.out.println("\n--- Update Existing Item ---");
            Item updatedItem = readItemFromInput();

            int statusCode = repository.update(updatedItem);

            if (statusCode == 200) {
                System.out.println("SUCCESS: Item was updated successfully.");
            } else {
                System.out.println(
                        "ERROR: Update failed on the server (Item not found, status code: " + statusCode + ").");
            }

        } catch (RemoteException e) {
            System.err.println("CLIENT ERROR: Could not complete update operation. Server might be down.");
        }
    }

    private void handleDelete() {
        try {
            System.out.println("\n--- Delete Item by Name ---");
            System.out.print("Enter product name to delete: ");
            String name = inputReader.readProductName();
            String id = IdGenerator.getIdMd5(name);

            Item item = repository.delete(id);
            if (item == null) {
                System.out.println("INFO: Failed to delete Item with name '" + name + "'");
                return;
            }

            System.out.println("SUCCESS: Item deleted!");
            printItem(item);

        } catch (RemoteException e) {
            System.err.println("CLIENT ERROR: Could not complete delete operation. Server might be down.");
        }
    }

    private Item readItemFromInput() {
        String name = inputReader.readProductName();
        String id = IdGenerator.getIdMd5(name);

        float calories = inputReader.readFloat("Enter total calories: ");
        float carbs = inputReader.readFloat("Enter carbohydrates (g): ");
        float proteins = inputReader.readFloat("Enter proteins (g): ");
        float fats = inputReader.readFloat("Enter total fats (g): ");
        return new Item(id, name, calories, carbs, proteins, fats);
    }

    private void printItem(Item item) {
        System.out.println("  ID: " + item.id());
        System.out.println("  Name: " + item.name());
        System.out.println("  Calories: " + item.totalCalories());
        System.out.println("  Carbs: " + item.carbohydrates() + "g");
        System.out.println("  Proteins: " + item.proteins() + "g");
        System.out.println("  Fats: " + item.totalFats() + "g");
    }

}
