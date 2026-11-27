package com.hms.pharmacy.controller;

import com.hms.pharmacy.dto.ResponseDTO;
import com.hms.pharmacy.dto.SaleDTO;
import com.hms.pharmacy.dto.SaleItemDTO;
import com.hms.pharmacy.dto.SaleRequest;
import com.hms.pharmacy.exception.HmsException;
import com.hms.pharmacy.service.SaleItemService;
import com.hms.pharmacy.service.SaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/pharmacy/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;
    private final SaleItemService saleItemService;

    @PostMapping("/create")
    public ResponseEntity<Long> createSale(@RequestBody SaleRequest dto) throws HmsException {
        return new ResponseEntity<>(saleService.createSale(dto), HttpStatus.CREATED);
    }

    @PutMapping("/update")
    public ResponseEntity<ResponseDTO> updateSale(@RequestBody SaleDTO dto) throws HmsException {
        saleService.updateSale(dto);
        return new ResponseEntity<>(new ResponseDTO("Sale updated successfully"), HttpStatus.OK);
    }

    @GetMapping("/getSaleItem/{saleId}")
    public ResponseEntity<List<SaleItemDTO>> createSale(@PathVariable Long saleId) throws HmsException {
        List<SaleItemDTO> saleItems=saleItemService.getSaleItemBySaleId(saleId);
        return new ResponseEntity<>(saleItems, HttpStatus.CREATED);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<SaleDTO> getSale(@PathVariable Long saleId) throws HmsException {
        SaleDTO sale=saleService.getSale(saleId);
        return new ResponseEntity<>(sale, HttpStatus.CREATED);
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<SaleDTO>> getAllSale() throws HmsException {
        List<SaleDTO> sale=saleService.getAllSales();
        return new ResponseEntity<>(sale, HttpStatus.OK);
    }

}
