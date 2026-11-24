package com.exemple.historique_service.model;

public class Operation {
    private Integer id;
    private String operateur;
    private Integer a;
    private Integer b;
    private Double resultat;

    public Operation() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getOperateur() { return operateur; }
    public void setOperateur(String operateur) { this.operateur = operateur; }
    public Integer getA() { return a; }
    public void setA(Integer a) { this.a = a; }
    public Integer getB() { return b; }
    public void setB(Integer b) { this.b = b; }
    public Double getResultat() { return resultat; }
    public void setResultat(Double resultat) { this.resultat = resultat; }
}