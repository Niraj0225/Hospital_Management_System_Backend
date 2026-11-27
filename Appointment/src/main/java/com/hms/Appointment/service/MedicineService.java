package com.hms.Appointment.service;

import com.hms.Appointment.dto.MedicineDTO;

import java.util.List;

public interface MedicineService {

    public Long saveMedicine(MedicineDTO request);
    public List<MedicineDTO> saveAllMedicine(List<MedicineDTO> requestList);
    public List<MedicineDTO> getAllMedicinesByPrescriptionId(Long PrescriptionId);
    public List<MedicineDTO> getMedicinesByPrescriptionIds(List<Long> prescriptionIds);
}
