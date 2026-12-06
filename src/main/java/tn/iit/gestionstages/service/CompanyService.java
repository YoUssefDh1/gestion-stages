package tn.iit.gestionstages.service;

import java.util.List;
import tn.iit.gestionstages.domain.Company;
import tn.iit.gestionstages.service.command.CompanyCommand;

public interface CompanyService {

    List<Company> findAll();

    /** @throws tn.iit.gestionstages.exception.ResourceNotFoundException if absent */
    Company findById(Long id);

    /** @throws tn.iit.gestionstages.exception.BusinessRuleException if the name is taken */
    Company create(CompanyCommand command);

    Company update(Long id, CompanyCommand command);

    /** @throws tn.iit.gestionstages.exception.BusinessRuleException if the company still hosts internships */
    void delete(Long id);
}
