package ma.enset.beneficiary.query;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import ma.enset.common.BeneficiaryView;
import ma.enset.common.PersonType;

/** Modèle de lecture (H2), alimenté uniquement par les événements. */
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
