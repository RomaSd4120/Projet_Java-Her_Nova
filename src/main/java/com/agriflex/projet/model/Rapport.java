package com.agriflex.projet.model;

public class Rapport {

    private String titre;
    private String description;
    private long valeur;
    private String categorie;

    public Rapport() {
    }

    public Rapport(String titre, String description,
                   long valeur, String categorie) {
        this.titre = titre;
        this.description = description;
        this.valeur = valeur;
        this.categorie = categorie;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getValeur() {
        return valeur;
    }

    public void setValeur(long valeur) {
        this.valeur = valeur;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }
}