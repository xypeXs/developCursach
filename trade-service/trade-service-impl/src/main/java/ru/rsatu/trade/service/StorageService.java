package ru.rsatu.trade.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import ru.rsatu.trade.entity.Delivery;
import ru.rsatu.trade.entity.Good;
import ru.rsatu.trade.entity.Storage;
import ru.rsatu.trade.entity.StorageGood;
import ru.rsatu.trade.entity.StorageGoodPK;
import ru.rsatu.trade.mapper.StorageMapper;
import ru.rsatu.trade.repository.StorageGoodRepository;
import ru.rsatu.trade.repository.StorageRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

@ApplicationScoped
public class StorageService {

    @Inject
    GoodService goodService;

    @Inject
    StorageRepository storageRepository;

    @Inject
    StorageGoodRepository storageGoodRepository;

    @Inject
    StorageMapper storageMapper;

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void createStorage(Storage storage) {
        storageRepository.persist(storage);
    }

    @Transactional(Transactional.TxType.REQUIRED)
    public Storage getStorage(Long id) {
        return getStorageOrElseThrow(id);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public Storage updateStorage(Long id, Storage srcStorage) {
        Storage updStorage = getStorageOrElseThrow(id);

        storageMapper.updateStorage(srcStorage, updStorage);
        storageRepository.persist(updStorage);

        return updStorage;
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void deleteStorage(Long id) {
        Storage storage = getStorageOrElseThrow(id);
        storage.setIsActive(false);
        storageRepository.persist(storage);
    }

    protected Storage getStorageOrElseThrow(Long id) {
        return Optional.ofNullable(id)
                .map(entityId -> storageRepository.findById(entityId))
                .orElseThrow(() -> new EntityNotFoundException("Отсутствует информация о складе по указанному id"));
    }

    @Transactional(Transactional.TxType.REQUIRED)
    public void acceptDelivery(Delivery delivery) {
        StorageGood storageGood = getStorageGoodOtCreateEmpty(delivery.getStorage(), delivery.getSupplierOffer().getGood());
        Long quantity = storageGood.getQuantity();
        storageGood.setQuantity(quantity + delivery.getQuantity());
        storageGoodRepository.persist(storageGood);
    }

    private StorageGood getStorageGoodOtCreateEmpty(Storage storage, Good good) {
        StorageGoodPK storageGoodPK = new StorageGoodPK(storage, good);
        return Optional.ofNullable(storageGoodRepository.findById(storageGoodPK))
                .orElse(StorageGood.empty(storageGoodPK));
    }

    public BigDecimal computeVolumeUsed(Storage storage) {
        if (storage == null)
            return BigDecimal.ZERO;
        return Optional.ofNullable(storage.getStorageGoodList()).orElse(new ArrayList<>()).stream()
                .map(storageGood -> {
                    Good good = storageGood.getStorageGoodId().getGood();
                    return goodService.computeVolume(good).multiply(BigDecimal.valueOf(storageGood.getQuantity()));
                })
                .reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
    }

    public BigDecimal computeWeightUsed(Storage storage) {
        if (storage == null)
            return BigDecimal.ZERO;
        return Optional.ofNullable(storage.getStorageGoodList()).orElse(new ArrayList<>()).stream()
                .map(storageGood -> storageGood.getStorageGoodId().getGood().getWeight()
                        .multiply(BigDecimal.valueOf(storageGood.getQuantity())))
                .reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
    }
}
