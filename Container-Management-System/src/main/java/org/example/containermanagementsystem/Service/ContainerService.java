package org.example.containermanagementsystem.Service;

import lombok.RequiredArgsConstructor;
import org.example.containermanagementsystem.Model.Container;
import org.example.containermanagementsystem.Model.Company;
import org.example.containermanagementsystem.Repository.CompanyRepository;
import org.example.containermanagementsystem.Repository.ContainerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ContainerService {

    private final ContainerRepository containerRepository;
    private final CompanyRepository companyRepository;

    public List<Container> getAllContainers() {
        return containerRepository.findAll();
    }

    public int addContainer(Container container) {
        Company company = companyRepository.findCompanyById(container.getCompanyId());

        if (company == null) {
            return 2; // company not found
        }

        containerRepository.save(container);
        return 3; // success
    }

    public int updateContainer(Integer id, Container container) {
        Container old = containerRepository.findContainerById(id);

        if (old == null) {
            return 1; // container not found
        }

        Company company = companyRepository.findCompanyById(container.getCompanyId());
        if (company == null) {
            return 2; // company not found
        }

        old.setSize(container.getSize());
        old.setStatus(container.getStatus());
        old.setPricePerDay(container.getPricePerDay());
        old.setCompanyId(container.getCompanyId());

        containerRepository.save(old);
        return 3; // success
    }

    public int deleteContainer(Integer id) {
        Container container = containerRepository.findContainerById(id);

        if (container == null) {
            return 1; // container not found
        }

        containerRepository.delete(container);
        return 3; // success
    }




    public String getCompanyContainerStats(Integer companyId) {

        Company company = companyRepository.findCompanyById(companyId);
        if (company == null) {
            return "Company not found";
        }

        int total = containerRepository.countAllContainers(companyId);
        int small = containerRepository.countSmall(companyId);
        int medium = containerRepository.countMedium(companyId);
        int large = containerRepository.countLarge(companyId);
        int maintenance = containerRepository.countMaintenance(companyId);

        return "Company #" + companyId + " has " + total + " containers: " +
                small + " Small, " +
                medium + " Medium, " +
                large + " Large, and " +
                maintenance + " in Maintenance.";
    }









    public Container getById(Integer id) {
        return containerRepository.findContainerById(id);
    }
}
