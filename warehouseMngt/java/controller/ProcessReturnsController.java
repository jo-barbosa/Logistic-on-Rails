package controller;

import repos.WMSRepository;
import domain.Returns;
import domain.Warehouse;
import usecases.AuditLogger;
import usecases.InventoryManager;
import usecases.ReturnProcessor;

public class ProcessReturnsController {

    private WMSRepository repository;
    private InventoryManager inventoryManager;
    private AuditLogger auditLogger;
    private Warehouse warehouse;
    private ReturnProcessor returnProcessor;
    private String auditPath = "test_audit.txt";

    public ProcessReturnsController(String warehouseId) {
        this.repository = WMSRepository.getInstance();
        this.warehouse = repository.getWarehouse(warehouseId);
        this.inventoryManager = new InventoryManager(warehouse);
        this.auditLogger = new AuditLogger(auditPath);
        this.returnProcessor = new ReturnProcessor(inventoryManager, auditLogger);

    }

    public void processReturns() {
        Returns returns = repository.getReturns();
        returnProcessor.processAllReturns(returns);
    }

}
