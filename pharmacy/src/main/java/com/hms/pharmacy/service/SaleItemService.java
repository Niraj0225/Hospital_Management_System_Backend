package com.hms.pharmacy.service;

import com.hms.pharmacy.dto.SaleItemDTO;
import com.hms.pharmacy.exception.HmsException;

import java.util.List;

public interface SaleItemService {
    Long createSaleItem(SaleItemDTO saleItemDTO);
    void createSaleItems(Long saleId, List<SaleItemDTO> saleItemDTOS) throws HmsException;
    void createMultipleSaleItem(Long saleId, Long medicineId, List<SaleItemDTO> saleItemDTOS);
    void updateSaleItem(SaleItemDTO saleItemDTO) throws HmsException;
    List<SaleItemDTO> getSaleItemBySaleId(Long saleId);
    SaleItemDTO getSaleItem(Long id) throws HmsException;
}
