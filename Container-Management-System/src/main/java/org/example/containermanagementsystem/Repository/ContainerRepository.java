package org.example.containermanagementsystem.Repository;


import org.example.containermanagementsystem.Model.Container;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ContainerRepository extends JpaRepository<Container, Integer> {

    Container findContainerById(Integer id);


    @Query("select count(c) from Container c where c.companyId = ?1")
    int countAllContainers(Integer companyId);

    @Query("select count(c) from Container c where c.companyId = ?1 and c.size = 'Small'")
    int countSmall(Integer companyId);

    @Query("select count(c) from Container c where c.companyId = ?1 and c.size = 'Medium'")
    int countMedium(Integer companyId);

    @Query("select count(c) from Container c where c.companyId = ?1 and c.size = 'Large'")
    int countLarge(Integer companyId);

    @Query("select count(c) from Container c where c.companyId = ?1 and c.status = 'Maintenance'")
    int countMaintenance(Integer companyId);


}
