package org.example.containermanagementsystem.Repository;



import org.example.containermanagementsystem.Model.ContainerOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ContainerOrderRepository extends JpaRepository<ContainerOrder, Integer> {

    ContainerOrder findContainerOrderById(Integer id);



}
