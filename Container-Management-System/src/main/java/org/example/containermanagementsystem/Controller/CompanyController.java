package org.example.containermanagementsystem.Controller;

import lombok.RequiredArgsConstructor;
import org.example.containermanagementsystem.Api.ApiResponse;
import org.example.containermanagementsystem.Model.Company;
import org.example.containermanagementsystem.Service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/company")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping("/get")
    public ResponseEntity getAllCompanies() {
        return ResponseEntity.status(200).body(companyService.getAllCompanies());
    }

    @PostMapping("/add")
    public ResponseEntity addCompany(@Valid @RequestBody Company company, Errors errors) {
        if (errors.hasErrors()) {
            return ResponseEntity.status(400).body(errors.getFieldError().getDefaultMessage());
        }

        companyService.addCompany(company);
        return ResponseEntity.status(200).body(new ApiResponse("Company added successfully"));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity updateCompany(@PathVariable Integer id, @Valid @RequestBody Company company, Errors errors) {

        if (errors.hasErrors()) {
            return ResponseEntity.status(400)
                    .body(errors.getFieldError().getDefaultMessage());
        }

        boolean isUpdated = companyService.updateCompany(id, company);

        if (isUpdated) {
            return ResponseEntity.status(200).body(new ApiResponse("Company updated successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Company not found"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity deleteCompany(@PathVariable Integer id) {

        boolean isDeleted = companyService.deleteCompany(id);

        if (isDeleted) {
            return ResponseEntity.status(200).body(new ApiResponse("Company deleted successfully"));
        }

        return ResponseEntity.status(400).body(new ApiResponse("Company not found"));
    }

    @GetMapping("/get-id/{id}")
    public ResponseEntity getCompanyById(@PathVariable Integer id) {
        Company company = companyService.getCompanyById(id);
        return ResponseEntity.status(200).body(company);
    }


    @GetMapping("/top-performance")
    public ResponseEntity<?> getTopPerformance() {

        Company result = companyService.getTopPerformingCompany();

        if (result == null) {
            return ResponseEntity.status(400).body(new ApiResponse("No companies found"));
        }

        return ResponseEntity.status(200).body(result);
    }

}
