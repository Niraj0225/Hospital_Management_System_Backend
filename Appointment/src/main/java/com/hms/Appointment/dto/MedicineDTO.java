package com.hms.Appointment.dto;

import com.hms.Appointment.entity.Medicine;
import com.hms.Appointment.entity.Prescription;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MedicineDTO {
    private Long id;
    private String name;
    private Long medicineId;
    private String doses;
    private String frequency;
    private Integer duration;
    private String route;
    private String type;
    private String instructions;
    private Long prescriptionId;

    public Medicine toEntity(){
        return new Medicine(id, name, medicineId, doses, frequency, duration, route, type,instructions,new Prescription(prescriptionId));
    }
}
