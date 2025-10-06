package br.edu.utfpr;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ItemRepository extends Remote {

    void insert(Item item) throws RemoteException;

    Item read(String id) throws RemoteException;

    int update(Item item) throws RemoteException;

    Item delete(String id) throws RemoteException;
}