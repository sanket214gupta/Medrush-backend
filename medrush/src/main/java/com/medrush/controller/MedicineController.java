package com.medrush.controller;

import com.medrush.entity.Medicine;
import com.medrush.service.MedicineService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;
import java.util.List;

@RestController
@RequestMapping("/medicines")
@CrossOrigin(origins = "http://localhost:5173")
public class MedicineController {

    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    @PostMapping
    public Medicine createMedicine(@RequestBody Medicine medicine) {
        return medicineService.saveMedicine(medicine);
    }

    @GetMapping
    public List<Medicine> getMedicines() {
        return medicineService.getAllMedicines();
    }
    @GetMapping("/{id}")
    public Medicine getMedicineById(@PathVariable Long id) {

        return medicineService.getMedicineById(id);

    }
}