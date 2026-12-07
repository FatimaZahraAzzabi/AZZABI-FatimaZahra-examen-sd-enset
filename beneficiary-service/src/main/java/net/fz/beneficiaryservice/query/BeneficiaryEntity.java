package net.fz.beneficiaryservice.query;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import net.fz.commonapi.BeneficiaryView;
import net.fz.commonapi.PersonType;

@Entity
@Table(name = "beneficiaries")
public class BeneficiaryEntity {

    @Id
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    @Enumerated(EnumType.STRING)
    private PersonType typePersonne;

    protected BeneficiaryEntity() {}

    public BeneficiaryEntity(String id, String nom, String prenom, String rib, PersonType typePersonne) {
        this.id = id;
        update(nom, prenom, rib, typePersonne);
    }

    public void update(String nom, String prenom, String rib, PersonType typePersonne) {
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.typePersonne = typePersonne;
    }

    public BeneficiaryView toView() {
        return new BeneficiaryView(id, nom, prenom, rib, typePersonne);
    }
}
