package com.hms.dto;

import com.hms.entity.Patient;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientDTO {

    private Long id;
    private String name;
    private String email;
    private LocalDate dob;
    private Long profilePictureId;
    private String phone;
    private String address;
    private String aadhaarNo;
    private String bloodGroup;
    

    public Patient toEntity(){
        return new Patient(this.id ,
                this.name ,
                this.email ,
                this.dob,
                this.profilePictureId,
                this.phone ,
                this.address,
                this.aadhaarNo ,
                this.bloodGroup );
    }


}
