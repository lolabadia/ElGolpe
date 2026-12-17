package edu.upc.dsa.elgolpe.models;

/** Una insígnia de GET /user/{id}/badges (mínim 2): nom i URL de la imatge. */
public class Insignia {
    private String name;
    private String avatar;

    public String getName() {
        return name;
    }

    public String getAvatar() {
        return avatar;
    }
}
