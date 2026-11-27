package com.hms.Appointment.service;

import com.hms.Appointment.dto.MedicineDTO;
import com.hms.Appointment.dto.PrescriptionDTO;
import com.hms.Appointment.dto.PrescriptionDetails;
import com.hms.Appointment.exception.HmsException;

import java.util.List;

public interface PrescriptionService {
    public Long savePrescription(PrescriptionDTO request);
    public PrescriptionDTO getPrescriptionByAppointmentId(Long appointmentId) throws HmsException;
    public PrescriptionDTO getPrescriptionById(Long prescriptionId) throws HmsException;
    public List<PrescriptionDetails> getPrescriptionsByPatientId(Long patientId) throws HmsException;
    public List<PrescriptionDetails> getPrescriptions() throws HmsException;
    List<MedicineDTO> getMedicineByPatientId(Long patientId) throws HmsException;
}
