package org.example.containermanagementsystem.Service;

import lombok.RequiredArgsConstructor;
import org.example.containermanagementsystem.Model.Company;
import org.example.containermanagementsystem.Repository.CompanyRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;

    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }

    public void addCompany(Company company) {
        companyRepository.save(company);
    }

    public boolean updateCompany(Integer id, Company company) {
        Company oldCompany = companyRepository.findCompanyById(id);

        if (oldCompany == null) {
            return false;
        }

        oldCompany.setName(company.getName());
        oldCompany.setLicenseNumber(company.getLicenseNumber());
        oldCompany.setCity(company.getCity());

        companyRepository.save(oldCompany);
        return true;
    }

    public boolean deleteCompany(Integer id) {
        Company company = companyRepository.findCompanyById(id);

        if (company == null) {
            return false;
        }

        companyRepository.delete(company);
        return true;
    }

    public Company getCompanyById(Integer id) {
        return companyRepository.findCompanyById(id);
    }





    public Company getTopPerformingCompany() {

        List<Company> companies = companyRepository.findAll();
        Company bestCompany = null;
        double bestScore = -1;

        for (Company c : companies) {

            Integer completed = companyRepository.countCompletedOrders(c.getId());
            Double revenue = companyRepository.totalRevenue(c.getId());
            Integer usage = companyRepository.totalUsageCount(c.getId());
            Integer availableDrivers = companyRepository.countAvailableDrivers(c.getId());

            if (completed == null) completed = 0;
            if (revenue == null) revenue = 0.0;
            if (usage == null) usage = 0;
            if (availableDrivers == null) availableDrivers = 0;

            double score =
                    (completed * 3) +
                            (revenue * 0.5) +
                            (usage ) +
                            (availableDrivers * 2);

            if (score > bestScore) {
                bestScore = score;
                bestCompany = c;
            }
        }

        return bestCompany;
    }

















}
