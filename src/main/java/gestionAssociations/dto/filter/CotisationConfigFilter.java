package gestionAssociations.dto.filter;

import gestionAssociations.entity.CotisationConfigEntity.Periodicite;
import lombok.Data;

@Data
public class CotisationConfigFilter {

    private Periodicite periodicite;

    private Integer jourLimitePaiement;
}