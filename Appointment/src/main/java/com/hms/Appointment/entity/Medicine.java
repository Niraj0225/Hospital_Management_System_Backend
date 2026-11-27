package com.hms.Appointment.entity;

import com.hms.Appointment.dto.MedicineDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Medicine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private Long medicineId;
    private String doses;
    private String frequency;
    private Integer duration;
    private String route;
    private String type;
    private String instructions;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prescription_id")
    private Prescription prescription;

    public MedicineDTO toDTO(){
        return new MedicineDTO(id, name, medicineId, doses, frequency, duration, route, type,instructions,prescription.getId());
    }
}
