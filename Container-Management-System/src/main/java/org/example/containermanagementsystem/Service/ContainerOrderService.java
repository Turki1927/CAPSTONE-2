package org.example.containermanagementsystem.Service;

import lombok.RequiredArgsConstructor;
import org.example.containermanagementsystem.Model.Container;
import org.example.containermanagementsystem.Model.ContainerOrder;
import org.example.containermanagementsystem.Model.Driver;
import org.example.containermanagementsystem.Model.User;
import org.example.containermanagementsystem.Repository.ContainerOrderRepository;
import org.example.containermanagementsystem.Repository.ContainerRepository;
import org.example.containermanagementsystem.Repository.DriverRepository;
import org.example.containermanagementsystem.Repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
@Service
@RequiredArgsConstructor
public class ContainerOrderService {

    private final ContainerOrderRepository containerOrderRepository;
    private final UserRepository userRepository;
    private final ContainerRepository containerRepository;
    private final DriverRepository driverRepository;
    private  final  PaymentContainerService paymentContainerService;


    public int createOrder(ContainerOrder order) {

        // 1 User check
        User user = userRepository.findUserById(order.getUserId());
        if (user == null) return 1;

        // 2 Container check
        Container container = containerRepository.findContainerById(order.getContainerId());
        if (container == null) return 2;

        // 3 Container available?
        if (!container.getStatus().equals("Available")) return 3;

        // 4 Driver check (must belong to same company)
        List<Driver> drivers = driverRepository.findAvailableDriversByCompanyId(container.getCompanyId());
        if (drivers.isEmpty()) return 4;

        Driver selectedDriver = drivers.get(0);

        // 5 Date validation
        if (order.getStartDate() == null || order.getEndDate() == null ||
                !order.getEndDate().isAfter(order.getStartDate())) {
            return 5;
        }

        // 6 Calculate price
        long days = ChronoUnit.DAYS.between(order.getStartDate(), order.getEndDate());
        double totalPrice = days * container.getPricePerDay();

        if (user.getBalance() < totalPrice) return 6;

        // SUCCESS
        user.setBalance(user.getBalance() - totalPrice);
        selectedDriver.setIsAvailable(false);
        container.setStatus("Busy");

        order.setDriverId(selectedDriver.getId());
        order.setTotalPrice(totalPrice);
        order.setOrderDate(LocalDate.now());
        order.setStatus("Pending");

        // Save changes
        userRepository.save(user);
        driverRepository.save(selectedDriver);
        containerRepository.save(container);
        containerOrderRepository.save(order);
        //
        paymentContainerService.recordPayment(order.getUserId(), order.getId(), totalPrice);


        return 7;
    }

    // --------------------------------------
    // ACCEPT ORDER
    // --------------------------------------
    public int acceptOrder(Integer orderId) {
        ContainerOrder order = containerOrderRepository.findContainerOrderById(orderId);

        if (order == null) return 1;

        if(!order.getStatus().equalsIgnoreCase("Pending")) return 3;

        order.setStatus("Accepted");
        containerOrderRepository.save(order);

        return 2;
    }

    // --------------------------------------
    // REJECT ORDER
    // --------------------------------------
    public int rejectOrder(Integer orderId) {

        ContainerOrder order = containerOrderRepository.findContainerOrderById(orderId);

        if (order == null) return 1;


        if (!order.getStatus().equalsIgnoreCase("Pending")) return 3;


        User user = userRepository.findUserById(order.getUserId());
        if (user != null) {
            user.setBalance(user.getBalance() + order.getTotalPrice());
            userRepository.save(user);
        }


        order.setStatus("Rejected");
        containerOrderRepository.save(order);


        Driver driver = driverRepository.findDriverById(order.getDriverId());
        if (driver != null) {
            driver.setIsAvailable(true);
            driverRepository.save(driver);
        }


        Container container = containerRepository.findContainerById(order.getContainerId());
        if (container != null) {
            container.setStatus("Available");
            containerRepository.save(container);
        }

        return 2;
    }

    // --------------------------------------
    // COMPLETE ORDER
    // --------------------------------------
    public int completeOrder(Integer orderId) {

        ContainerOrder order = containerOrderRepository.findContainerOrderById(orderId);

        if (order == null) return 1;

        if(!order.getStatus().equalsIgnoreCase("Completed")) return 3;


        // Mark order as completed
        order.setStatus("Completed");
        containerOrderRepository.save(order);

        // Make driver available again
        Driver driver = driverRepository.findDriverById(order.getDriverId());
        if (driver != null) {
            driver.setIsAvailable(true);
            driverRepository.save(driver);
        }

        // Increase container usage count
        Container container = containerRepository.findContainerById(order.getContainerId());
        if (container != null) {

            // increment usage count
            int usage = (container.getUsageCount() == null) ? 0 : container.getUsageCount();
            container.setUsageCount(usage + 1);

            // keep container busy until user requests return
            containerRepository.save(container);
        }

        return 2; // success
    }


    // --------------------------------------
// Return request (user requests return)
// --------------------------------------
    public int requestReturn(Integer orderId) {

        ContainerOrder order = containerOrderRepository.findContainerOrderById(orderId);
        if (order == null) return 1;  // order not found

        if (!order.getStatus().equals("Completed")) return 2; // order must be completed first

        order.setStatus("ReturnRequested");
        containerOrderRepository.save(order);

        return 3; // success
    }

    // --------------------------------------
// Return confirmation (driver confirms return)
// --------------------------------------
    public int confirmReturn(Integer orderId) {

        ContainerOrder order = containerOrderRepository.findContainerOrderById(orderId);
        if (order == null) return 1;  // not found

        if (!order.getStatus().equals("ReturnRequested")) return 2; // must be return requested

        order.setStatus("Returned");
        containerOrderRepository.save(order);

        // driver becomes available again
        Driver driver = driverRepository.findDriverById(order.getDriverId());
        if (driver != null) {
            driver.setIsAvailable(true);
            driverRepository.save(driver);
        }

        // container becomes available again
        Container container = containerRepository.findContainerById(order.getContainerId());
        if (container != null) {
            container.setStatus("Available");
            containerRepository.save(container);
        }

        return 3; // success
    }



    public int checkContainerMaintenance(Integer containerId) {

        Container container = containerRepository.findContainerById(containerId);
        if (container == null) {
            return 1; // container not found
        }

        int usage = (container.getUsageCount() == null) ? 0 : container.getUsageCount();

        if (usage <=3) {
            return 2; // usage acceptable
        }

        container.setStatus("Maintenance");
        containerRepository.save(container);

        return 3; // moved to maintenance
    }






    public int extendOrder(Integer orderId, int days) {

        // Check days
        if (days <= 0) {
            return 0; // invalid days
        }

        ContainerOrder order = containerOrderRepository.findContainerOrderById(orderId);

        if (order == null) {
            return 1; // Order not found
        }

        // Only accepted or completed orders can be extended
        if (!(order.getStatus().equalsIgnoreCase("Accepted") || order.getStatus().equalsIgnoreCase("Completed"))) {
            return 2;
        }

        // Get container
        Container container = containerRepository.findContainerById(order.getContainerId());
        if (container == null) {
            return 3;
        }

        // Get user
        User user = userRepository.findUserById(order.getUserId());
        if (user == null) {
            return 4;
        }

        double pricePerDay = container.getPricePerDay();
        double extraPrice = days * pricePerDay;

        // Check balance
        if (user.getBalance() < extraPrice) {
            return 5; // insufficient balance
        }

        // Deduct balance
        user.setBalance(user.getBalance() - extraPrice);
        userRepository.save(user);

        // Extend
        order.setEndDate(order.getEndDate().plusDays(days));
        order.setTotalPrice(order.getTotalPrice() + extraPrice);
        containerOrderRepository.save(order);

        //--
        paymentContainerService.recordPayment(order.getUserId(), order.getId(), extraPrice);


        return 6; // success
    }






    public int getRemainingDays(Integer orderId) {

        ContainerOrder order = containerOrderRepository.findContainerOrderById(orderId);

        if (order == null) {
            return -1; // Order not found
        }

        LocalDate today = LocalDate.now();
        LocalDate end = order.getEndDate();

        if (today.isAfter(end)) {
            return 0; // rental expired
        }

        return (int) ChronoUnit.DAYS.between(today, end);
    }




    public String calculateLateFee(Integer orderId) {

        ContainerOrder order = containerOrderRepository.findContainerOrderById(orderId);

        if (order == null) {
            return "Order not found";
        }

        // must be completed
        if (!order.getStatus().equalsIgnoreCase("Completed")) {
            return "Late fee can only be calculated for completed orders";
        }

        Container container = containerRepository.findContainerById(order.getContainerId());
        if (container == null) {
            return "Container not found";
        }

        LocalDate today = LocalDate.now();
        LocalDate endDate = order.getEndDate();

        // Not late
        if (!today.isAfter(endDate)) {
            return "No late fee. Rental is still active.";
        }

        // Calculate late days
        long lateDays = ChronoUnit.DAYS.between(endDate, today);
        double lateFee = lateDays * container.getPricePerDay();

        return lateDays + " days late. Late fee: " + lateFee;
    }



    public List<ContainerOrder> getDriverOverdueOrders(Integer driverId) {

        // Check if driver exists
        Driver driver = driverRepository.findDriverById(driverId);
        if (driver == null) {
            return null; // driver not found
        }

        LocalDate today = LocalDate.now();
        List<ContainerOrder> allOrders = containerOrderRepository.findAll();
        List<ContainerOrder> overdue = new ArrayList<>();

        for (ContainerOrder order : allOrders) {

            // Must be completed
            if (!order.getStatus().equalsIgnoreCase("Completed")) {
                continue;
            }

            // Must belong to same driver
            if (!order.getDriverId().equals(driverId)) {
                continue;
            }

            // Must be overdue
            if (order.getEndDate().isBefore(today)) {
                overdue.add(order);
            }
        }

        return overdue;
    }







    public String getNextReturnDateForDriver(Integer driverId) {

        Driver driver = driverRepository.findDriverById(driverId);
        if (driver == null) {
            return "Driver not found";
        }

        LocalDate today = LocalDate.now();
        LocalDate nextReturnDate = null;

        List<ContainerOrder> orders = containerOrderRepository.findAll();

        for (ContainerOrder order : orders) {

            if (!order.getDriverId().equals(driverId)) {
                continue;
            }

            if (!order.getStatus().equalsIgnoreCase("Completed")) {
                continue;
            }

            if (order.getStatus().equalsIgnoreCase("Returned")) {
                continue;
            }

            if (order.getStatus().equalsIgnoreCase("ReturnRequested")) {
                continue;
            }

            LocalDate endDate = order.getEndDate();

            if (endDate.isAfter(today)) {
                if (nextReturnDate == null || endDate.isBefore(nextReturnDate)) {
                    nextReturnDate = endDate;
                }
            }
        }

        if (nextReturnDate == null) {
            return "No upcoming returns for this driver";
        }

        return "Next return date for driver " + driver.getName() + " is " + nextReturnDate;
    }



    public ContainerOrder getOrderById(Integer id) {
        return containerOrderRepository.findContainerOrderById(id);
    }

    public List<ContainerOrder> getAllOrders() {
        return containerOrderRepository.findAll();
    }
}
