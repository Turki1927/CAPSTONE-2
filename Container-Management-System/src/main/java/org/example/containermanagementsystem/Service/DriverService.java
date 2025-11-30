package org.example.containermanagementsystem.Service;

import lombok.RequiredArgsConstructor;
import org.example.containermanagementsystem.Model.Company;
import org.example.containermanagementsystem.Model.Driver;
import org.example.containermanagementsystem.Repository.CompanyRepository;
import org.example.containermanagementsystem.Repository.DriverRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;
    private final CompanyRepository companyRepository;

    public List<Driver> getAllDrivers() {
        return driverRepository.findAll();
    }

    public int addDriver(Driver driver) {

        Company company = companyRepository.findCompanyById(driver.getCompanyId());
        if (company == null) {
            return 3;
        }

        driverRepository.save(driver);
        return 1;
    }

    public int updateDriver(Integer id, Driver driver) {

        Driver oldDriver = driverRepository.findDriverById(id);
        if (oldDriver == null) {
            return 2;
        }

        Company company = companyRepository.findCompanyById(driver.getCompanyId());
        if (company == null) {
            return 3;
        }

        oldDriver.setName(driver.getName());
        oldDriver.setPhone(driver.getPhone());
        oldDriver.setIsAvailable(driver.getIsAvailable());
        oldDriver.setCompanyId(driver.getCompanyId());

        driverRepository.save(oldDriver);
        return 1;
    }

    public int deleteDriver(Integer id) {
        Driver driver = driverRepository.findDriverById(id);

        if (driver == null) {
            return 2;
        }

        driverRepository.delete(driver);
        return 1;
    }

    public Driver getDriverById(Integer id) {
        return driverRepository.findDriverById(id);
    }
}
