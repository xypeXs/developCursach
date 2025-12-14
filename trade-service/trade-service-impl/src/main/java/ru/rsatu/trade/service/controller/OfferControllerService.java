package ru.rsatu.trade.service.controller;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import ru.rsatu.saga.data.SagaEvent;
import ru.rsatu.saga.exception.SagaTransactionException;
import ru.rsatu.trade.data.dto.offer.SupplierOfferCreateRequestDto;
import ru.rsatu.trade.data.dto.offer.SupplierOfferResponseDto;
import ru.rsatu.trade.entity.SupplierOffer;
import ru.rsatu.trade.mapper.OfferMapper;
import ru.rsatu.trade.service.OfferService;
import ru.rsatu.trade.service.saga.OfferSagaTransaction;

import java.util.List;

@ApplicationScoped
public class OfferControllerService {

    @Inject
    OfferService offerService;

    @Inject
    OfferMapper offerMapper;

    @Inject
    OfferSagaTransaction offerSagaTransaction;

    public SupplierOfferResponseDto createOffer(Long supplierId, Long goodId, SupplierOfferCreateRequestDto requestDto) {
        SupplierOffer supplierOffer = offerMapper.mapToSupplierOffer(supplierId, goodId, requestDto);
        try {
            offerSagaTransaction.processIncomingEventCommit(SagaEvent.from(supplierOffer));
        } catch (SagaTransactionException e) {
            if (e.getCause() != null) {
                throw (RuntimeException) e.getCause();
            }
        }
        return offerMapper.mapToOfferFullResponse(supplierOffer);
    }

    @Transactional
    public SupplierOfferResponseDto getOfferById(Long offerId) {
        SupplierOffer supplierOffer = offerService.getSupplierOffer(offerId);

        return offerMapper.mapToOfferFullResponse(supplierOffer);
    }

    @Transactional
    public void deleteOffer(Long offerId) {
        offerService.deleteSupplierGoodOffer(offerId);
    }

    @Transactional
    public List<SupplierOfferResponseDto> getSupplierOfferListBySupplier(Long supplierId) {
        List<SupplierOffer> offerList = offerService.getSupplierOfferListBySupplierId(supplierId);
        return offerMapper.mapToSupplierOfferResponse(offerList);
    }

    @Transactional
    public List<SupplierOfferResponseDto> getSupplierOfferListByGood(Long goodId) {
        List<SupplierOffer> offerList = offerService.getSupplierOfferListByGoodId(goodId);
        return offerMapper.mapToGoodOfferResponse(offerList);
    }
}
