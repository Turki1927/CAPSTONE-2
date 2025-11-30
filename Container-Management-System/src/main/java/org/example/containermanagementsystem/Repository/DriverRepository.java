package org.example.containermanagementsystem.Repository;


import org.example.containermanagementsystem.Model.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Integer> {

    Driver findDriverById(Integer id);
    Driver findFirstByIsAvailableTrue();

    @Query("select d from Driver d where d.companyId = ?1 and d.isAvailable = true")
    List<Driver> findAvailableDriversByCompanyId(Integer companyId);


}
