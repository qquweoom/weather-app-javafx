package org.example.models;




public class Location {
    private String nazwaMiasta;
    private double szerokoscGeo;
    private double dlugoscGeo;


    public Location() {}

    // kontener na dane lokalizacji — wykorzystywany przez ServiceWeather
    public Location(String nazwaMiasta, double szerokoscGeo, double dlugoscGeo) {
        this.nazwaMiasta = nazwaMiasta;
        this.szerokoscGeo = szerokoscGeo;
        this.dlugoscGeo = dlugoscGeo;
    }


    public String getNazwaMiasta() { return nazwaMiasta; }


    public double getSzerokoscGeo() { return szerokoscGeo; }


    public double getDlugoscGeo() { return dlugoscGeo; }

}