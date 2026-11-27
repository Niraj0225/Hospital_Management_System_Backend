package com.hms.Appointment.service;

import com.hms.Appointment.dto.MedicineDTO;
import com.hms.Appointment.entity.Medicine;
import com.hms.Appointment.repository.MedicineRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MedicineServiceImpl implements MedicineService{

    private final MedicineRepository medicineRepository;

    @Override
    public Long saveMedicine(MedicineDTO request) {
        return medicineRepository.save(request.toEntity()).getId();
    }

    @Override
    public List<MedicineDTO> saveAllMedicine(List<MedicineDTO> requestList) {
        return ((List<Medicine>) medicineRepository.saveAll(
                requestList.stream().map(MedicineDTO::toEntity).toList())).stream()
                .map(Medicine::toDTO).toList();
    }

    @Override
    public List<MedicineDTO> getAllMedicinesByPrescriptionId(Long PrescriptionId) {
        return ((List<Medicine>) medicineRepository.findAllByPrescription_Id(PrescriptionId))
                .stream()
                .map(Medicine::toDTO).toList();

    }

    @Override
    public List<MedicineDTO> getMedicinesByPrescriptionIds(List<Long> prescriptionIds) {
        return medicineRepository.findAllByPrescription_IdIn(prescriptionIds)
                .stream()
                .map(Medicine::toDTO)
                .toList();
    }
}
