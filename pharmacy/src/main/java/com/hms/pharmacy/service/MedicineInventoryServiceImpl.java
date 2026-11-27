package com.hms.pharmacy.service;

import com.hms.pharmacy.dto.MedicineInventoryDTO;
import com.hms.pharmacy.dto.StockStatus;
import com.hms.pharmacy.entity.MedicineInventory;
import com.hms.pharmacy.exception.HmsException;
import com.hms.pharmacy.repository.MedicineInventoryRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class MedicineInventoryServiceImpl implements MedicineInventoryService{

    private final MedicineInventoryRepository medicineInventoryRepository;
    private final MedicineService medicineService;

    @Override
    public List<MedicineInventoryDTO> getAllMedicines() {
        List<MedicineInventory> inventoryDTOS=(List<MedicineInventory>)
                medicineInventoryRepository.findAll();
        return inventoryDTOS.stream()
                .map(MedicineInventory::toDTO)
                .toList();
    }

    @Override
    public MedicineInventoryDTO getMedicineById(Long id) throws HmsException {
        return medicineInventoryRepository.findById(id).orElseThrow(()->new HmsException("Inventory not found")).toDTO();
    }

    @Override
    public MedicineInventoryDTO addMedicine(MedicineInventoryDTO medicine) throws HmsException {
        medicine.setAddedDate(LocalDate.now());
        medicineService.addStock(medicine.getMedicineId(), medicine.getQuantity());
        medicine.setInitialQuantity(medicine.getQuantity());
        medicine.setStatus(StockStatus.ACTIVE);
        return medicineInventoryRepository.save(medicine.toEntity()).toDTO();
    }

    @Override
    public MedicineInventoryDTO updateMedicine(MedicineInventoryDTO medicine) throws HmsException {
        MedicineInventory existingInventory=medicineInventoryRepository.findById(medicine.getMedicineId())
                .orElseThrow(()->new HmsException("Inventory not found"));
        existingInventory.setBatchNo(medicine.getBatchNo());

        if (existingInventory.getInitialQuantity() < medicine.getQuantity()){
            medicineService.addStock(medicine.getMedicineId(),
                    medicine.getQuantity() - existingInventory.getInitialQuantity());
        }
        else if(existingInventory.getInitialQuantity() > medicine.getQuantity()){
            medicineService.removeStock(medicine.getMedicineId(),
                    existingInventory.getInitialQuantity() -medicine.getQuantity());
        }

        existingInventory.setQuantity(medicine.getQuantity());
        existingInventory.setInitialQuantity(medicine.getQuantity());
        existingInventory.setExpireDate(medicine.getExpireDate());
        return medicineInventoryRepository.save(existingInventory).toDTO();
    }



    @Override
    public void deleteMedicine(Long id) {
        medicineInventoryRepository.deleteById(id);
    }

    private void markExpired(List<MedicineInventory> inventories) throws Exception{
        for (MedicineInventory inventory: inventories){
            inventory.setStatus(StockStatus.EXPIRED);
        }
        medicineInventoryRepository.saveAll(inventories);
    }

    @Override
    @Scheduled(cron= "0 31 14 * * ?")
    public void deleteExpiredMedicines() throws Exception {
        System.out.println("Delete Expired Medicine from stock/database");
        List<MedicineInventory> expireMedicines=medicineInventoryRepository.findByExpireDateBefore(LocalDate.now());
        for (MedicineInventory medicines : expireMedicines){
            medicineService.removeStock(medicines.getMedicine().getId(), medicines.getQuantity());
        }
        this.markExpired(expireMedicines);
    }

    @Override
    @Transactional
    public String sellStock(Long medicineId, Integer quantity) throws HmsException {
       List<MedicineInventory> inventories=medicineInventoryRepository
               .findByMedicineIdAndExpireDateAfterAndQuantityGreaterThanAndStatusOrderByExpireDateAsc(medicineId, LocalDate.now(), 0, StockStatus.ACTIVE);

       if (inventories.isEmpty()){
           throw new HmsException("Out of Stock");
       }
       StringBuilder batchDetails=new StringBuilder();
       int remainingQuantity=quantity;
       for (MedicineInventory inventory : inventories){
           if (remainingQuantity<=0){
               break;
           }
           int availableQuantity=inventory.getQuantity();
           if (availableQuantity <= remainingQuantity){
               batchDetails.append(String.format("Batch %s: %d units\n", inventory.getBatchNo(), availableQuantity));
               remainingQuantity -= availableQuantity;
               inventory.setQuantity(0);
               inventory.setStatus(StockStatus.EXPIRED);
           }else {
               batchDetails.append(String.format("Batch %s: %d units\n", inventory.getBatchNo(), remainingQuantity));
               inventory.setQuantity(availableQuantity - remainingQuantity);
               remainingQuantity=0;
           }

       }
       if (remainingQuantity > 0){
           throw new HmsException("Insufficient stock");
       }
        medicineService.removeStock(medicineId, quantity);
       medicineInventoryRepository.saveAll(inventories);

       return batchDetails.toString();

    }

}
