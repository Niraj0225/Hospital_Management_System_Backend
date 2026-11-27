package com.hms.Appointment.service;

import com.hms.Appointment.clients.ProfileClient;
import com.hms.Appointment.dto.DoctorName;
import com.hms.Appointment.dto.MedicineDTO;
import com.hms.Appointment.dto.PrescriptionDTO;
import com.hms.Appointment.dto.PrescriptionDetails;
import com.hms.Appointment.entity.Prescription;
import com.hms.Appointment.exception.HmsException;
import com.hms.Appointment.repository.PrescriptionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PrescriptionServiceImpl implements PrescriptionService{

    private final PrescriptionRepository prescriptionRepository;
    private final MedicineService medicineService;
    private final ProfileClient profileClient;

    @Override
    public Long savePrescription(PrescriptionDTO request) {
        request.setPrescriptionDate(LocalDate.now());
        Long prescriptionId=prescriptionRepository.save(request.toEntity()).getId();
         request.getMedicines().forEach(medicine->{
             medicine.setPrescriptionId(prescriptionId);
         });
       medicineService.saveAllMedicine(request.getMedicines());

         return prescriptionId;
    }

    @Override
    public PrescriptionDTO getPrescriptionByAppointmentId(Long appointmentId) throws HmsException {

        PrescriptionDTO prescriptionDTO=prescriptionRepository.findByAppointment_Id(appointmentId)
                .orElseThrow(()->new HmsException("Prescription not found")).toDTO();
        prescriptionDTO.setMedicines(medicineService.getAllMedicinesByPrescriptionId(prescriptionDTO.getId()));

        return prescriptionDTO;
    }

    @Override
    public PrescriptionDTO getPrescriptionById(Long prescriptionId) throws HmsException {
        PrescriptionDTO prescriptionDTO=prescriptionRepository.findById(prescriptionId)
                .orElseThrow(()->new HmsException("Prescription not found")).toDTO();
        prescriptionDTO.setMedicines(medicineService.getAllMedicinesByPrescriptionId(prescriptionDTO.getId()));
        return prescriptionDTO;
    }

    @Override
    public List<PrescriptionDetails> getPrescriptionsByPatientId(Long patientId) throws HmsException {
        List<Prescription> prescriptions=prescriptionRepository.findAllByPatientId(patientId);
        List<PrescriptionDetails> prescriptionDetails=prescriptions.stream()
                .map(Prescription::toDetails)
                .toList();
        prescriptionDetails.forEach(details->{
            details.setMedicines(medicineService.getAllMedicinesByPrescriptionId(details.getId()));
        });
        List<Long> doctorIds=prescriptionDetails.stream()
                .map(PrescriptionDetails::getDoctorId)
                .toList();
        List<DoctorName> doctorNames=profileClient.getDoctorsById(doctorIds);
        Map<Long, String> doctorMap=doctorNames.stream()
                .collect(Collectors.toMap(DoctorName::getId, DoctorName::getName));
        prescriptionDetails.forEach(record->{
            String doctorName=doctorMap.get(record.getDoctorId());
            if (doctorName !=null){
                record.setDoctorName(doctorName);
            }else {
                record.setDoctorName("Unknown Doctor");
            }
        });
        return prescriptionDetails;
    }

    @Override
    public List<PrescriptionDetails> getPrescriptions() throws HmsException {
        List<Prescription> prescriptions=(List<Prescription>) prescriptionRepository.findAll();
        List<PrescriptionDetails> prescriptionDetails=prescriptions.stream()
                .map(Prescription::toDetails)
                .toList();
        List<Long> doctorIds=prescriptionDetails.stream()
                .map(PrescriptionDetails::getDoctorId)
                .toList();
        List<Long> patientIds=prescriptionDetails.stream()
                .map(PrescriptionDetails::getPatientId)
                .distinct()
                .toList();
        List<DoctorName> doctorNames=profileClient.getDoctorsById(doctorIds);
        List<DoctorName> patientNames=profileClient.getPatientsById(doctorIds);
        Map<Long, String> doctorMap=doctorNames.stream()
                .collect(Collectors.toMap(DoctorName::getId, DoctorName::getName));
        Map<Long, String> patientMap=patientNames.stream()
                .collect(Collectors.toMap(DoctorName::getId, DoctorName::getName));
        prescriptionDetails.forEach(record->{
            String doctorName=doctorMap.get(record.getDoctorId());
            String patientName=patientMap.get(record.getDoctorId());
            if (doctorName !=null){
                record.setDoctorName(doctorName);
            }else {
                record.setDoctorName("Unknown Doctor");
            }
            if (patientName !=null){
                record.setPatientName(doctorName);
            }else {
                record.setPatientName("Unknown Doctor");
            }
        });
        return prescriptionDetails;
    }

    @Override
    public List<MedicineDTO> getMedicineByPatientId(Long patientId) throws HmsException {
       List<Long> pIds=prescriptionRepository.findAllPreIdsByPatient(patientId);
       return medicineService.getMedicinesByPrescriptionIds(pIds);
    }
}
