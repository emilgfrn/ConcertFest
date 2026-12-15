package com.mycompany.concertfest.model;

public class TiketTidakDitemukanException extends Exception {
    public TiketTidakDitemukanException(String message) {
        super(message);
    }
}