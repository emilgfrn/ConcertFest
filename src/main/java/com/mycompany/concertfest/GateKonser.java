package com.mycompany.concertfest;

public class GateKonser {
    private String namaGate;
    private int kapasitasAntrean;

    public GateKonser(String namaGate, int kapasitasAntrean) {
        this.namaGate = namaGate;
        this.kapasitasAntrean = kapasitasAntrean;
    }

    public void bukaGate() {
        System.out.println("- " + namaGate + " dibuka. Kapasitas antrean: " + kapasitasAntrean + " orang.");
    }
}