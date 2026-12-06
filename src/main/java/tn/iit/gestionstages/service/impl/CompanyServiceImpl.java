package tn.iit.gestionstages.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.gestionstages.domain.Company;
import tn.iit.gestionstages.exception.BusinessRuleException;
import tn.iit.gestionstages.exception.ResourceNotFoundException;
import tn.iit.gestionstages.repository.CompanyRepository;
import tn.iit.gestionstages.repository.InternshipRepository;
import tn.iit.gestionstages.service.CompanyService;
import tn.iit.gestionstages.service.command.CompanyCommand;

@Service
@RequiredArgsConstructor
@Transactional
public class CompanyServiceImpl implements CompanyService {
    private final CompanyRepository companyRepository;
    private final InternshipRepository internshipRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Company> findAll() {
        return companyRepository.findAllByOrderByNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Company findById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", id));
    }

    @Override
    public Company create(CompanyCommand command) {
        validateNameUnique(command.name(), null);
        Company company = new Company();
        apply(company, command);
        return companyRepository.save(company);
    }

    @Override
    public Company update(Long id, CompanyCommand command) {
        Company company = findById(id);
        validateNameUnique(command.name(), id);
        apply(company, command);
        return companyRepository.save(company);
    }

    @Override
    public void delete(Long id) {
        Company company = findById(id);
        if (internshipRepository.existsByCompanyId(id)) {
            throw new BusinessRuleException("Cette entreprise accueille encore des stages.");
        }
        companyRepository.delete(company);
    }

    private void validateNameUnique(String name, Long id) {
        boolean taken = id == null
                ? companyRepository.existsByNameIgnoreCase(name)
                : companyRepository.existsByNameIgnoreCaseAndIdNot(name, id);
        if (taken) {
            throw new BusinessRuleException("Cette entreprise existe déjà.");
        }
    }

    private void apply(Company company, CompanyCommand command) {
        company.setName(command.name());
        company.setSector(command.sector());
        company.setAddress(command.address());
        company.setCity(command.city());
        company.setContactName(command.contactName());
        company.setContactEmail(command.contactEmail());
        company.setContactPhone(command.contactPhone());
    }
}
