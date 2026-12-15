package com.mycompany.concertfest.model;

import java.io.Serializable;

public class GateKonser implements Serializable {
    private static final long serialVersionUID = 1L;

    private String namaGate;
    private int kapasitasAntrean;

    public GateKonser(String namaGate, int kapasitasAntrean) {
        this.namaGate = namaGate;
        this.kapasitasAntrean = kapasitasAntrean;
    }

    public void bukaGate() {
        System.out.println("-> [" + namaGate + "] dibuka. Kapasitas antrean: " + kapasitasAntrean);
    }
}