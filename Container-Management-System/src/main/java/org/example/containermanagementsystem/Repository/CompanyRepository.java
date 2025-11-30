package org.example.containermanagementsystem.Repository;


import org.example.containermanagementsystem.Model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Integer> {

    Company findCompanyById(Integer id);


    @Query("""
            SELECT COUNT(o) 
            FROM ContainerOrder o 
            WHERE o.status = 'Completed' 
            AND o.containerId IN (
                SELECT c.id FROM Container c WHERE c.companyId = ?1
            )
            """)
    Integer countCompletedOrders(Integer companyId);

    @Query("""
            SELECT SUM(o.totalPrice) 
            FROM ContainerOrder o 
            WHERE o.status = 'Completed' 
            AND o.containerId IN (
                SELECT c.id FROM Container c WHERE c.companyId = ?1
            )
            """)
    Double totalRevenue(Integer companyId);

    @Query("SELECT SUM(c.usageCount) FROM Container c WHERE c.companyId = ?1")
    Integer totalUsageCount(Integer companyId);

    @Query("SELECT COUNT(d) FROM Driver d WHERE d.companyId = ?1 AND d.isAvailable = true")
    Integer countAvailableDrivers(Integer companyId);





}
