package ui;

import controller.ProcessReturnsController;

public class ProcessReturnsUI {

    private ProcessReturnsController controller;

    public ProcessReturnsUI(String warehouseId) {
        this.controller = new ProcessReturnsController(warehouseId);
    }

    public void run(){
        controller.processReturns();
    }
}
