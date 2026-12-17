package edu.upc.dsa.domain.models;

/** Insignia de usuario (min 2): nombre y imagen (URL). */
public class Insignia {

    private String name;
    private String avatar;

    public Insignia() {
    }

    public Insignia(String name, String avatar) {
        this.name = name;
        this.avatar = avatar;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }


    @Override
    public String toString() {
        return "Insignia [name=" + name + ", avatar=" + avatar + "]";
    }
}
